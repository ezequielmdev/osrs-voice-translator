#!/usr/bin/env python3
"""
OSRS Voice Translator — Neural Local Voice Bridge (Kokoro-82M)
Developer: CK8

100% free, unlimited, offline neural Text-to-Speech HTTP bridge on http://127.0.0.1:5055/tts.
Produces lively, human-like RPG character voices using Kokoro-82M (Apache 2.0) with
multi-voice character casting and voice blending per OSRS archetype (Male NPC, Female NPC,
Player, Narrator, Boss, Creature, Magical).

Setup once with: scripts/setup-neural-voices.bat
Launch with:     scripts/launch-neural-voice-bridge.bat
"""
import argparse
import io
import json
import os
import wave
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path

import numpy as np
from kokoro_onnx import Kokoro

try:
    from misaki import ja as misaki_ja
except Exception:
    misaki_ja = None

MODEL_DIR = Path(__file__).resolve().parent / "models"
MODEL_PATH = MODEL_DIR / "kokoro-v1.0.onnx"
VOICES_PATH = MODEL_DIR / "voices-v1.0.bin"

# Language codes supported directly by Kokoro-82M v1.0
KOKORO_LANG_MAP = {
    "pt-BR": "pt-br",
    "en-US": "en-us",
    "es-ES": "es",
    "fr-FR": "fr-fr",
    "ja-JP": "ja",
}

# Expressive RPG character voice casting (supports single voice ID or weighted blend "v1:0.6+v2:0.4")
ARCHETYPE_CAST = {
    "pt-br": {
        "NPC_MALE": ("pm_alex", 1.00),
        "NPC_FEMALE": ("pf_dora", 1.02),
        "PLAYER": ("pm_alex:0.75+pf_dora:0.25", 1.04),
        "NARRATOR": ("pm_santa:0.60+pm_alex:0.40", 0.94),
        "BOSS": ("pm_santa", 0.86),
        "CREATURE": ("pm_alex:0.50+pf_dora:0.50", 1.12),
        "MAGICAL": ("pf_dora:0.70+pm_santa:0.30", 0.92),
    },
    "en-us": {
        "NPC_MALE": ("bm_george", 0.98),
        "NPC_FEMALE": ("bf_emma", 1.02),
        "PLAYER": ("am_michael", 1.02),
        "NARRATOR": ("bm_lewis", 0.94),
        "BOSS": ("am_onyx", 0.86),
        "CREATURE": ("am_puck", 1.08),
        "MAGICAL": ("bf_isabella", 0.92),
    },
    "es": {
        "NPC_MALE": ("em_alex", 1.00),
        "NPC_FEMALE": ("ef_dora", 1.02),
        "PLAYER": ("em_alex", 1.04),
        "NARRATOR": ("em_santa", 0.94),
        "BOSS": ("em_santa", 0.86),
        "CREATURE": ("em_alex:0.50+ef_dora:0.50", 1.10),
        "MAGICAL": ("ef_dora:0.70+em_santa:0.30", 0.92),
    },
    "fr-fr": {
        "NPC_MALE": ("ff_siwis", 0.96),
        "NPC_FEMALE": ("ff_siwis", 1.02),
        "PLAYER": ("ff_siwis", 1.02),
        "NARRATOR": ("ff_siwis", 0.93),
        "BOSS": ("ff_siwis", 0.86),
        "CREATURE": ("ff_siwis", 1.10),
        "MAGICAL": ("ff_siwis", 0.91),
    },
    "ja": {
        "NPC_MALE": ("jm_kumo", 1.00),
        "NPC_FEMALE": ("jf_alpha", 1.02),
        "PLAYER": ("jm_kumo", 1.04),
        "NARRATOR": ("jf_nezumi", 0.94),
        "BOSS": ("jm_kumo", 0.86),
        "CREATURE": ("jf_tebukuro", 1.10),
        "MAGICAL": ("jf_gongitsune", 0.93),
    },
}

kokoro_engine = None
ja_g2p_engine = None


def to_japanese_phonemes(text: str):
    global ja_g2p_engine
    if misaki_ja is None:
        return None
    if ja_g2p_engine is None:
        ja_g2p_engine = misaki_ja.JAG2P()
    result = ja_g2p_engine(text)
    if isinstance(result, tuple):
        return result[0]
    return str(result)


def resolve_voice_style(kokoro: Kokoro, voice_spec: str):
    if "+" in voice_spec:
        blended = None
        total_w = 0.0
        for part in voice_spec.split("+"):
            name, weight_str = part.split(":")
            w = float(weight_str)
            vec = kokoro.get_voice_style(name.strip())
            blended = vec * w if blended is None else blended + (vec * w)
            total_w += w
        return blended / max(total_w, 1e-6)
    return kokoro.get_voice_style(voice_spec)


def floats_to_wav_bytes(samples: np.ndarray, sample_rate: int) -> bytes:
    clipped = np.clip(samples, -1.0, 1.0)
    pcm16 = (clipped * 32767.0).astype(np.int16)
    buf = io.BytesIO()
    with wave.open(buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm16.tobytes())
    return buf.getvalue()


class NeuralBridgeHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        path = self.path.rstrip("/")
        if path == "/health":
            payload = json.dumps({"status": "ok", "engine": "kokoro-82m-neural"}).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(payload)))
            self.end_headers()
            self.wfile.write(payload)
            return
        if path == "/voices":
            voices = sorted(list(kokoro_engine.get_voices()))
            payload = json.dumps(voices).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(payload)))
            self.end_headers()
            self.wfile.write(payload)
            return
        self.send_response(404)
        self.end_headers()

    def do_POST(self):
        if self.path.rstrip("/") != "/tts":
            self.send_response(404)
            self.end_headers()
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            body = json.loads(self.rfile.read(length).decode("utf-8"))
            text = (body.get("text") or "").strip()
            if not text:
                self.send_response(400)
                self.end_headers()
                return

            lang_tag = body.get("language") or "pt-BR"
            kokoro_lang = KOKORO_LANG_MAP.get(lang_tag, "en-us")
            archetype = body.get("archetype") or "NPC_MALE"
            req_voice = (body.get("voice") or "").strip()
            req_speed = float(body.get("speed") or 1.0)

            cast = ARCHETYPE_CAST.get(kokoro_lang, ARCHETYPE_CAST["en-us"])
            default_spec, arch_speed = cast.get(archetype, ("pm_alex", 1.0))

            voice_spec = req_voice if (req_voice and not req_voice.startswith("auto-")) else default_spec
            final_speed = max(0.65, min(1.65, req_speed * arch_speed))

            try:
                style_vec = resolve_voice_style(kokoro_engine, voice_spec)
            except Exception:
                style_vec = resolve_voice_style(kokoro_engine, default_spec)

            if kokoro_lang == "ja":
                ja_phonemes = to_japanese_phonemes(text)
                if ja_phonemes:
                    samples, sr = kokoro_engine.create(ja_phonemes, voice=style_vec, speed=final_speed, lang="ja", is_phonemes=True)
                else:
                    samples, sr = kokoro_engine.create(text, voice=style_vec, speed=final_speed, lang="ja")
            else:
                samples, sr = kokoro_engine.create(text, voice=style_vec, speed=final_speed, lang=kokoro_lang)
            wav_bytes = floats_to_wav_bytes(samples, sr)

            self.send_response(200)
            self.send_header("Content-Type", "audio/wav")
            self.send_header("Content-Length", str(len(wav_bytes)))
            self.end_headers()
            self.wfile.write(wav_bytes)
        except Exception as exc:
            err = json.dumps({"error": str(exc)}).encode("utf-8")
            self.send_response(500)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(err)))
            self.end_headers()
            self.wfile.write(err)

    def log_message(self, format, *args):
        return


def main():
    global kokoro_engine
    parser = argparse.ArgumentParser(description="OSRS Voice Translator Neural Bridge (Kokoro-82M)")
    parser.add_argument("--port", type=int, default=5055)
    args = parser.parse_args()

    if not MODEL_PATH.exists() or not VOICES_PATH.exists():
        raise SystemExit(
            f"Kokoro neural models not found in {MODEL_DIR}.\n"
            "Run scripts/setup-neural-voices.bat once to download the open-source Kokoro-82M weights."
        )

    print("Loading Kokoro-82M Neural TTS model (100% local & free)...")
    kokoro_engine = Kokoro(str(MODEL_PATH), str(VOICES_PATH))
    print(f"OSRS Neural Voice Bridge (CK8) ready at http://127.0.0.1:{args.port}/")
    server = HTTPServer(("127.0.0.1", args.port), NeuralBridgeHandler)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
