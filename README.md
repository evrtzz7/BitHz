<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="140" alt="BitHz">
</p>

<h1 align="center">BitHz</h1>

<p align="center">
  Reprodutor de música open source para Android.
</p>

<p align="center">
  <a href="https://github.com/evrtzz7/BitHz/releases/latest"><strong>Baixar APK (arm64-v8a)</strong></a>
  ·
  <a href="https://github.com/evrtzz7/BitHz/issues/new">Issues</a>
</p>

## Funcionalidades

- **Áudio**: qualidade configurável para Wi-Fi e dados móveis, saída bit-perfect USB/DAC, precisão PCM, decodificação DSD/DST e FFmpeg.
- **Som e efeitos**: equalizador de 7 bandas, tom e balanço, normalização de volume, áudio espacial e Dolby Atmos (quando suportado pelo dispositivo).
- **Transições de música**: crossfade e Automix.
- **Spotify**: biblioteca, músicas curtidas, playlists e Spotify Canvas.
- **Letras sincronizadas**: exibição sincronizada com seleção de fonte e tradução.
- **Downloads offline**: fila em lote com cancelamento imediato, metadados embutidos e controle de armazenamento e cache.
- **Biblioteca**: acesso a Downloads, Música local, Músicas em cache, Spotify, playlists e artistas.
- **Sincronização**: reprodução em grupo (Ouvir juntos) e conexão com PC na rede local.
- **Interface**: tema claro e escuro, configurações agrupadas com busca global e visual plano sem blur pesado.

## Instalação

1. Baixe o APK `arm64-v8a` em [Releases](https://github.com/evrtzz7/BitHz/releases/latest).
2. Instale o arquivo no Android.
3. Conecte sua conta (e opcionalmente o Spotify) em **Configurações**.

## Especificações técnicas

| Item | Valor |
| --- | --- |
| Plataforma | Android 8.0+ (`minSdk 26` / `targetSdk 36` / `compileSdk 37`) |
| Arquitetura | `arm64-v8a` |
| Linguagens | Kotlin (94,2%), C++ (5,0%), Java (0,4%), C (0,2%) |
| UI | Jetpack Compose (Compose Multiplatform 1.10.3) |
| Toolchain | Kotlin 2.4.21, AGP 8.10.1, JDK 17, R8 8.13.23 |
| Motor de áudio | Media3 + FFmpeg + saída nativa C++ (USB bit-perfect, DSD/DST) |
| Idioma | Português (BR) |
| Licença | GPL-3.0 |

## Compilação

```bash
./gradlew :app:assembleProdRelease -Pbitchord.bundleWear=false
