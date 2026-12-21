#!/usr/bin/env python3
"""
OSRS Voice Translator — Cross-Platform Local Voice Bridge (macOS / Linux)
Developer: CK8

Zero-dependency Python 3 loopback HTTP server (127.0.0.1:5055) that bridges
macOS built-in `say` + `afconvert` or Linux `espeak-ng` / `espeak` / `piper`
into standard WAV responses for the RuneLite plugin (keeping the plugin itself
100% free of ProcessBuilder / JNI for RuneLite Plugin Hub compliance).
"""
import argparse
import json
import os
import platform
import shutil
import subprocess
import tempfile
from http.server import BaseHTTPRequestHandler, HTTPServer

LANG_TO_ESPEAK = {
    "en-US": "en-us",
    "es-ES": "es",
    "pt-BR": "pt-br",
    "de-DE": "de",
    "fr-FR": "fr",
    "nl-NL": "nl",
    "ja-JP": "ja",
}

LANG_TO_MACOS_VOICE = {
    "en-US": ("Alex", "Samantha"),
    "es-ES": ("Jorge", "Monica"),
    "pt-BR": ("Luciana", "Luciana"),
    "de-DE": ("Anna", "Anna"),
    "fr-FR": ("Thomas", "Amelie"),
    "nl-NL": ("Xander", "Ellen"),
    "ja-JP": ("Kyoko", "Kyoko"),
}


def detect_engine():
    system = platform.system()
    if system == "Darwin" and shutil.which("say") and shutil.which("afconvert"):
        return "macos-say"
    if shutil.which("espeak-ng"):
        return "espeak-ng"
    if shutil.which("espeak"):
        return "espeak"
    return "none"


def synthesize_wav(text: str, language: str, gender: str, speed: float, pitch: float) -> bytes:
    engine = detect_engine()
    if engine == "none":
        raise RuntimeError("No local TTS binary found. Install espeak-ng on Linux or use macOS say / Piper HTTP.")

    with tempfile.TemporaryDirectory() as tmpdir:
        wav_path = os.path.join(tmpdir, "out.wav")
        if engine == "macos-say":
            aiff_path = os.path.join(tmpdir, "out.aiff")
            male_v, female_v = LANG_TO_MACOS_VOICE.get(language, ("Alex", "Samantha"))
            voice = female_v if gender == "female" else male_v
            rate_wpm = str(max(110, min(320, int(185 * speed))))
            subprocess.run(["say", "-v", voice, "-r", rate_wpm, "-o", aiff_path, text], check=True)
            subprocess.run(["afconvert", "-f", "WAVE", "-d", "LEI16@22050", aiff_path, wav_path], check=True)
        else:
            base_lang = LANG_TO_ESPEAK.get(language, "en-us")
            voice_variant = f"{base_lang}+f3" if gender == "female" else f"{base_lang}+m3"
            wpm = str(max(90, min(320, int(165 * speed))))
            espeak_pitch = str(max(15, min(95, int(50 * pitch))))
            subprocess.run(
                [engine, "-v", voice_variant, "-s", wpm, "-p", espeak_pitch, "-w", wav_path, text],
                check=True,
            )
        with open(wav_path, "rb") as f:
            return f.read()


class VoiceBridgeHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path.rstrip("/") == "/health":
            payload = json.dumps({"status": "ok", "engine": detect_engine()}).encode("utf-8")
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
            raw = self.rfile.read(length)
            body = json.loads(raw.decode("utf-8"))
            text = (body.get("text") or "").strip()
            if not text:
                self.send_response(400)
                self.end_headers()
                return
            language = body.get("language") or "en-US"
            gender = body.get("gender") or "neutral"
            speed = float(body.get("speed") or 1.0)
            pitch = float(body.get("pitch") or 1.0)
            wav = synthesize_wav(text, language, gender, speed, pitch)
            self.send_response(200)
            self.send_header("Content-Type", "audio/wav")
            self.send_header("Content-Length", str(len(wav)))
            self.end_headers()
            self.wfile.write(wav)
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
    parser = argparse.ArgumentParser(description="OSRS Voice Translator Local Voice Bridge (CK8)")
    parser.add_argument("--port", type=int, default=5055)
    args = parser.parse_args()
    engine = detect_engine()
    print(f"OSRS Voice Translator Local Bridge (CK8) | http://127.0.0.1:{args.port}/ | engine={engine}")
    server = HTTPServer(("127.0.0.1", args.port), VoiceBridgeHandler)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
