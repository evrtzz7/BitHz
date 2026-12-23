<p align="center">
  <img src="bithz_banner.svg" alt="BitHz Banner" width="100%" />
</p>

<div align="center">

# BitHz

### Reprodutor de música open source para Android com visual limpo, áudio em alta qualidade e foco em fluidez.

<p>
  <a href="https://github.com/evrtzz7/BitHz/releases/latest">
    <img src="https://img.shields.io/github/v/release/evrtzz7/BitHz?label=RELEASE&style=for-the-badge&color=8b5cf6" alt="Release" />
  </a>
  <a href="https://github.com/evrtzz7/BitHz/releases">
    <img src="https://img.shields.io/github/downloads/evrtzz7/BitHz/total?label=DOWNLOADS&style=for-the-badge&color=8b5cf6" alt="Downloads" />
  </a>
</p>

<p>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/LICEN%C3%87A-GPL--3.0-22c55e?style=for-the-badge" alt="Licença GPL-3.0" />
  </a>
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-22c55e?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/ABI-ARM64--V8A-374151?style=for-the-badge" alt="ARM64-v8a" />
</p>

<p>
  <a href="https://github.com/evrtzz7/BitHz/releases/latest">
    <img src="https://img.shields.io/badge/BAIXAR_APK_MAIS_RECENTE-8b5cf6?style=for-the-badge&logo=github&logoColor=white" alt="Baixar APK mais recente" />
  </a>
</p>

<p>
  <a href="#destaques">Destaques</a> ·
  <a href="#capturas-de-tela">Capturas</a> ·
  <a href="#fontes-integradas">Fontes</a> ·
  <a href="#download-e-instalação">Download</a> ·
  <a href="#recursos">Recursos</a> ·
  <a href="#aviso-legal">Aviso legal</a> ·
  <a href="#licença">Licença</a>
</p>

</div>

> [!IMPORTANT]
> O **BitHz** é um projeto independente e não é afiliado, patrocinado ou endossado pelo Google, YouTube ou Spotify. Use por sua conta e risco e respeite os termos de serviço e direitos autorais aplicáveis na sua região.

## Destaques

- **9 fontes gratuitas embutidas**, sem necessidade de login ou chave de API.
- **Playlists do Spotify com fallback automático**: quando uma faixa não é encontrada no YouTube Music, o app busca em paralelo nas outras fontes para manter a música tocável e baixável.
- **Downloads offline** com cache persistente de matches para abrir playlists rapidamente.
- **Saída de áudio e DAC**: suporte a `16-bit PCM`, `32-bit float`, prioridade para DAC USB e modo **bit-perfect** opcional.
- **Leve e responsivo**: interface em português (PT-BR), sem blur pesado por padrão, pensada para rodar lisa em qualquer Android 8.0+ (`arm64-v8a`).

## Capturas de tela

| Início | Player | Biblioteca | Fontes |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/home.png" width="210" alt="Início" /> | <img src="screenshots/player.png" width="210" alt="Player" /> | <img src="screenshots/library.png" width="210" alt="Biblioteca" /> | <img src="screenshots/sources.png" width="210" alt="Fontes" /> |

## Fontes integradas

Todas as 9 fontes abaixo já vêm ativas por padrão e funcionam sem conta paga:

| Fonte | Formato / Qualidade | Observação |
| :--- | :--- | :--- |
| **YouTube Music** | Opus / AAC | Fonte principal e rádio |
| **JioSaavn** | AAC / MP4 até 320 kbps | Resposta rápida |
| **SoundCloud** | MP3 / Opus 128 kbps ou HLS | Faixas gratuitas (sem Go+) |
| **Bandcamp** | MP3 128 kbps ou HLS | Catálogo aberto |
| **Audius** | MP3 até 320 kbps | API pública direta |
| **YouTube (NewPipe)** | M4A / Opus | Busca ampla (clipes, lyric videos, ao vivo e remixes) |
| **Piped** | M4A / Opus | Espelhos públicos com failover |
| **Invidious** | M4A / Opus | Descoberta automática de instâncias ativas |
| **Internet Archive** | FLAC / MP3 / OGG | Catálogo público do `archive.org` |

## Recursos

- Biblioteca unificada com **Músicas curtidas**, **Downloads**, **Música local**, **Músicas em cache** e **Spotify** (sem duplicar o card automático de curtidas na grade de Playlists).
- Suporte a addons externos HTTP para catálogos próprios.
- Reprodução em segundo plano, fila persistente, letras sincronizadas e equalizador integrado.
- Modo claro e escuro com alto contraste.

## Download e instalação

1. Acesse a página de [Releases](https://github.com/evrtzz7/BitHz/releases/latest).
2. Baixe o arquivo `.apk` (`arm64-v8a`).
3. Instale normalmente (é possível atualizar por cima da versão anterior sem perder seus dados).

**Requisitos mínimos:** Android 8.0 (API 26) ou superior, arquitetura `arm64-v8a`.

## Aviso legal

O BitHz não hospeda, distribui nem armazena arquivos de áudio protegidos por direitos autorais em servidores próprios. O aplicativo atua apenas como cliente para reproduzir fluxos públicos e locais acessados diretamente pelo dispositivo do usuário.

## Licença

Distribuído sob a licença **GNU General Public License v3.0 (GPL-3.0)**. Consulte o arquivo [`LICENSE`](LICENSE) para mais detalhes.
