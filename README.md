<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="150" alt="Ícone BitHz">
</p>

<h1 align="center">BitHz</h1>

<p align="center">
  Reprodutor de música open source para Android com áudio em alta qualidade, saída bit-perfect USB/DAC, equalizador de 7 bandas, integração com Spotify, letras sincronizadas e downloads offline. Interface limpa em português, pensada para rodar leve mesmo em aparelhos com 4 GB de RAM.
</p>

<p align="center">
  <a href="https://github.com/evrtzz7/BitHz/releases/latest"><strong>Baixar a versão mais recente (APK)</strong></a>
  ·
  <a href="https://github.com/evrtzz7/BitHz/issues/new">Reportar um problema</a>
</p>

## Instalação rápida

1. Baixe o APK `arm64-v8a` pela página de [Releases](https://github.com/evrtzz7/BitHz/releases/latest).
2. Autorize a instalação de apps desconhecidos no Android e instale o **BitHz**.
3. Na primeira abertura, conecte sua conta (e opcionalmente o Spotify nas configurações) e conceda as permissões de notificação/armazenamento caso queira baixar músicas para ouvir offline.
4. Ajuste a qualidade de áudio, o equalizador e o tema claro ou escuro diretamente pelo menu de perfil ou em **Configurações**.

## Funcionalidades

- **Áudio e saída bit-perfect**: reprodução com controle de qualidade separado para Wi-Fi e dados móveis, suporte a DAC USB / saída bit-perfect, precisão PCM, decodificação DSD/DST e FFmpeg.
- **Som e efeitos**: equalizador de 7 bandas com controle de tom e balanço, normalização de volume, áudio espacial e Dolby Atmos (quando suportado pelo aparelho).
- **Transições de música**: crossfade ajustável e Automix com transições suaves entre faixas.
- **Integração com Spotify**: acesso à biblioteca, músicas curtidas, playlists e suporte a Spotify Canvas.
- **Letras sincronizadas**: exibição de letras sincronizadas com opções de fonte, tradução e visual no player.
- **Downloads offline**: downloads em lote com gerenciamento de fila, cancelamento imediato e controle de armazenamento e cache.
- **Biblioteca organizada**: atalhos diretos para Downloads, Música local, Músicas em cache, Spotify, playlists e artistas.
- **Ouvir juntos e conexão com PC**: sincronização de reprodução em grupo por código e controle de reprodução entre dispositivos na mesma rede.
- **Visual e desempenho**: interface 100% em português, tema claro e escuro com alternância rápida pelo menu de perfil, configurações organizadas por seção com busca global e padrão visual plano (sem blur pesado).

## Compatibilidade e requisitos

- Android 8.0 ou superior (`minSdk 26`).
- Arquitetura principal: **`arm64-v8a`** (padrão da maioria dos aparelhos Android atuais).
- Permissões usadas apenas para os recursos ativados: armazenamento/mídia (música local e downloads) e notificações (controles do player e progresso de downloads).

| Recurso | Android mínimo | Observações |
| --- | --- | --- |
| Reprodução, equalizador, letras e biblioteca | Android 8.0 (API 26) | Funciona sem root e sem Shizuku. |
| Downloads offline e cache | Android 8.0 (API 26) | Salva as faixas no dispositivo com metadados embutidos. |
| Saída USB DAC / bit-perfect | Android 8.0 (API 26) | Requer DAC compatível e suporte do aparelho. |
| Dolby Atmos | Depende do aparelho | Habilitado apenas quando o dispositivo possui decodificador compatível. |

## Segurança e limitações

- A disponibilidade de fontes de áudio, Spotify Canvas, Dolby Atmos e saída bit-perfect depende da rede, da conta conectada e do hardware do aparelho.
- Downloads em lote podem ser cancelados a qualquer momento pelo gerenciador de downloads; em conexões instáveis, algumas faixas podem exigir nova tentativa.
- O APK oficial é gerado para **`arm64-v8a`**; aparelhos antigos apenas 32 bits (`armeabi-v7a`) não são o alvo principal desta release.

## Problemas, sugestões e contribuições

Abra uma [issue](https://github.com/evrtzz7/BitHz/issues/new) para reportar um problema ou sugerir um recurso. Inclua, se possível, o modelo do aparelho, a versão do Android, a versão do BitHz, os passos para reproduzir e o resultado observado.

Contribuições são bem-vindas por pull request.

## Compilação

### Via Android Studio / Gradle

Abra a pasta raiz do projeto no Android Studio (JDK 17) e execute:

```bash
./gradlew :app:assembleProdRelease -Pbitchord.bundleWear=false
