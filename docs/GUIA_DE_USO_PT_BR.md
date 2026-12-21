<p align="center">
  <img src="images/logo.png" alt="Voice Helper Logo" width="180" />
</p>

# Guia Completo de Uso — Voice Helper (PT-BR)

**Desenvolvedor:** CK8  
**Slogan:** *Sua aventura. Seu idioma. Sua voz.*  
**Discord de Suporte:** https://discord.gg/j4MP3QSa8v

O **Voice Helper** transforma o Old School RuneScape em um RPG totalmente traduzido e dublado em tempo real em **7 idiomas** (`PT-BR`, `EN`, `ES`, `DE`, `FR`, `NL`, `JA`), traduzindo as falas **diretamente dentro do pergaminho original do jogo** — sem precisar copiar texto nenhum e funcionando automaticamente inclusive em **quests novas que a Jagex lançar no futuro**.

---

## 1. Primeiros Passos (em 2 minutos)

1. **Ative o plugin no RuneLite:**
   - Instale **Voice Helper** pelo **RuneLite Plugin Hub** *(ou rode localmente com `.\scripts\launch-ck8.bat`)*.
   - Abra a chave inglesa (**Configuration**) → procure **`Voice Helper`** → ligue (**ON**).
2. **Escolha seu idioma:**
   - Clique no ícone do **Voice Helper** na barra lateral direita do RuneLite.
   - Clique na bandeira do **Brasil 🇧🇷** (ou qualquer um dos 7 idiomas) no topo do painel. A troca acontece **na hora, sem reiniciar o RuneLite**.
3. **Converse com qualquer NPC:**
   - A **tradução já funciona imediatamente** sem nenhuma configuração extra (usa a API gratuita **MyMemory** + cache local em disco).
   - As falas do NPC, do seu personagem e até as **opções de resposta (`Selecione uma opção`)** aparecem traduzidas **dentro do próprio pergaminho do jogo**.

---

## 2. Como ativar a Dublagem (Vozes)

Por regras oficiais de segurança do RuneLite Plugin Hub, plugins não podem executar programas externos diretamente. Por isso, o **Voice Helper** se conecta via HTTP local (`127.0.0.1:5055`) ou API oficial. Escolha o modo que preferir:

### Opção 1 — Vozes Neurais 100% Grátis e Offline (**Kokoro-82M**) — *Recomendado!*
Vozes humanas de IA rodando direto no seu PC, sem limite mensal, sem cartão e com pronúncia corrigida dos nomes de Gielinor (*Guilenor*, *Várroque*, *Lâmbridji*, *Ardóin*, etc.):

1. Rode a instalação **uma única vez** no PowerShell dentro da pasta do projeto:
   ```powershell
   .\scripts\setup-neural-voices.bat
   ```
2. Sempre que for jogar, inicie o servidor de voz neural:
   ```powershell
   .\scripts\launch-neural-voice-bridge.bat
   ```
   *(Ou use `.\scripts\launch-ck8.bat` no modo dev, que já inicia o Voice Bridge + RuneLite juntos.)*
3. No painel do plugin → aba **Config**, deixe o **Motor de Voz** em **`Local Voice Bridge (Kokoro-82M / OS Voices)`**.
4. Na aba **Voz**, clique em **Testar Voz**!

### Opção 2 — Vozes Nativas do Sistema (Sem instalar nada)
Usa as vozes que já vêm instaladas no seu Windows 10/11 (**Microsoft Daniel** e **Microsoft Maria**), macOS (`say`) ou Linux (`espeak-ng`):
- **Windows:** execute `.\scripts\launch-voice-bridge.bat`
- **macOS / Linux:** execute `./scripts/launch-voice-bridge.sh`

### Opção 3 — Vozes de Videogame AAA (**ElevenLabs**)
Já vem com um elenco RPG de **7 vozes diferentes** em `eleven_multilingual_v2` (fala português BR natural!). Você também pode colar qualquer Voice ID da [Voice Library de Video Games da ElevenLabs](https://elevenlabs.io/pt/voice-library/voices-for-video-games):
1. Crie uma conta grátis na ElevenLabs (10.000 caracteres/mês grátis, sem cartão) e gere sua API Key.
2. No RuneLite → Configurações do **Voice Helper** → **Text-to-Speech Provider** → cole sua chave em **ElevenLabs API key**.
3. Mude o **Motor de Voz** para **`ElevenLabs API (Video Game AI Voices)`**.
4. O **cache local** salva cada áudio gerado para nunca gastar créditos duas vezes na mesma fala.

### Opção 4 — Outros Motores Neurais Locais Suportados
O plugin já inclui presets prontos na aba **Config** para:
- **Piper TTS HTTP** (`127.0.0.1:5002`)
- **GPT-SoVITS (`api_v2.py`)** (`127.0.0.1:9880`)
- **OmniVoice**, **CosyVoice 3**, **IndexTTS 2.5**, **Supertonic 3**, **MOSS-TTS** e **KittenTTS** (`/v1/audio/speech` em WAV)

---

## 3. Conhecendo as 5 Abas do Painel

| Aba | O que você encontra lá |
|---|---|
| **Voz** | Ligar/desligar dublagem, idioma, perfil de voz, modo de reprodução (`Instant`, `Natural`, `Manual`), sliders de **Volume**, **Velocidade** e **Tom**, botões **Testar Voz**, **Repetir Última**, **Pausar** e **Parar**. |
| **Diálog.** | Mostra o último diálogo detectado (personagem, original em inglês e traduzido) + **Histórico da Sessão** com botão **Ouvir** em cada fala. |
| **Pers.** | Configura vozes padrão (NPC Masculino, NPC Feminino, Jogador, Narrador) e permite cadastrar **Vozes Personalizadas por NPC** (ex.: `Hans`, `Wise Old Man`, `Vorkath`). |
| **Config** | Escolher Tradutor, Motor de Voz, Modo de Legendas, filtros de conteúdo (ignorar NPCs gritando na rua, não misturar durante diálogo, traduzir no pergaminho original, livros/pergaminhos) e botão **Limpar Cache Local**. |
| **Sobre** | Versão, créditos (**CK8**), licença BSD-2-Clause, link do GitHub e **Discord de Suporte**. |

---

## 4. Dicas para Melhor Experiência

- **Modo Quest (`Quest Mode` no topo do painel):** ative durante quests para focar apenas em diálogos de história e ignorar mensagens repetitivas do sistema.
- **Evitar spam de NPCs na rua (ex.: Benny em Varrock):** as opções **Ignorar NPCs conversando na rua** e **Não misturar durante diálogo** já vêm ativadas por padrão.
- **Modo de Reprodução recomendado:** **`Instant Mode`** — interrompe a fala anterior assim que você clica para avançar o diálogo. Se preferir ouvir cada frase até o fim mesmo clicando rápido, mude para **`Natural Mode`**.
- **Privacidade garantida:** chats privados, de clã, de amigos e chat público de outros jogadores são **bloqueados por padrão** e nunca são traduzidos nem enviados para nenhum servidor.

---

## 5. Dúvidas ou Problemas?

- **O texto traduz, mas não sai áudio:** verifique se a janela do Voice Bridge (`launch-neural-voice-bridge.bat` ou `launch-voice-bridge.bat`) está aberta e se o **Volume** não está em `0%`.
- **Precisa de ajuda ou quer sugerir algo?** Entre no nosso Discord oficial: https://discord.gg/j4MP3QSa8v
