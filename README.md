<div align="center">

# BitHz

### Reprodutor de música open source para Android com visual limpo, áudio em alta qualidade e foco em fluidez.

<a href="https://github.com/evrtzz7/BitHz/releases/latest">
  <img src="https://img.shields.io/github/v/release/evrtzz7/BitHz?style=for-the-badge&color=9D6BFF&label=Release" alt="Última release">
</a>
<a href="https://github.com/evrtzz7/BitHz/releases">
  <img src="https://img.shields.io/github/downloads/evrtzz7/BitHz/total?style=for-the-badge&color=6B3FD6&label=Downloads" alt="Downloads">
</a>
<a href="LICENSE">
  <img src="https://img.shields.io/github/license/evrtzz7/BitHz?style=for-the-badge&color=1DB954&label=Licen%C3%A7a" alt="Licença">
</a>
<a href="https://github.com/evrtzz7/BitHz/releases/latest">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
</a>
<a href="https://github.com/evrtzz7/BitHz/releases/latest">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-191924?style=for-the-badge" alt="arm64-v8a">
</a>(https://github.com/evrtzz7/BitHz/releases/latest)

<br>

<a href="https://github.com/evrtzz7/BitHz/releases/latest">
  <img src="https://img.shields.io/badge/Baixar_APK_mais_recente-9D6BFF?style=for-the-badge&logo=github&logoColor=white" alt="Baixar APK mais recente">
</a>

<br><br>

[Destaques](#destaques) · [Capturas](#capturas-de-tela) · [Download](#download) · [Recursos](#recursos) · [Aviso legal](#aviso-legal) · [Licença](#licen%C3%A7a)

</div>

> [!IMPORTANT]
> O **BitHz** é um projeto independente e não é afiliado, patrocinado ou endossado pelo Google, YouTube ou Spotify. Use por sua conta e risco e respeite as leis de direitos autorais da sua região.

> [!NOTE]
> O BitHz é desenvolvido e mantido diretamente pelo celular (Termux + GitHub Actions), focado em rodar liso em aparelhos Android intermediários (`arm64-v8a`, inclusive 4 GB de RAM). Encontrou algum bug ou tem sugestão? [Abra uma issue](https://github.com/evrtzz7/BitHz/issues/new).

## Capturas de tela

| Início | Biblioteca | Player | Configurações |
| :---: | :---: | :---: | :---: |
| *(adicione `docs/screenshots/home.jpg`)* | *(adicione `docs/screenshots/library.jpg`)* | *(adicione `docs/screenshots/player.jpg`)* | *(adicione `docs/screenshots/settings.jpg`)* |

## Destaques

| Área | O que o BitHz oferece |
| :--- | :--- |
| **Visual próprio** | Identidade **Obsidian Violet** no modo escuro e tema claro de alto contraste, sem blur pesado para manter o app fluido. |
| **Biblioteca organizada** | Acesso rápido no topo em 5 linhas (**Músicas curtidas**, **Downloads**, **Música local**, **Músicas em cache** e **Spotify**). |
| **Transições e crossfade** | Reprodução gapless, crossfade ajustável, Automix e mixagem suave ao avançar manualmente para a próxima música. |
| **Áudio em alta qualidade** | Saída **bit-perfect USB/DAC**, motor nativo de áudio, equalizador e suporte a formatos locais de alta resolução. |
| **Letras sincronizadas** | Letras sincronizadas com suporte a múltiplos provedores e tradução. |
| **Offline de verdade** | Downloads gerenciáveis, cache de áudio acessível na Biblioteca e suporte a músicas locais do dispositivo. |
| **Spotify integrado** | Importação e acesso às suas playlists e músicas curtidas conectando sua conta. |
| **Desempenho** | Otimizado para `arm64-v8a`, animações leves em `graphicsLayer` e baixo uso de memória. |

## Download

1. Abra a página de [Releases](https://github.com/evrtzz7/BitHz/releases/latest).
2. Baixe o arquivo `.apk` mais recente.
3. Abra o arquivo e permita a instalação de fontes desconhecidas se o Android solicitar.

| Requisito | Detalhe |
| :--- | :--- |
| **Sistema** | Android 8.0 (Oreo) ou superior |
| **Arquitetura** | `arm64-v8a` |
| **Pacote** | `com.bithz` |
| **Atualizações** | Disponíveis na aba [Releases](https://github.com/evrtzz7/BitHz/releases) |

## Recursos

### Reprodução e áudio
- Busca, navegação e reprodução com qualidade configurável separadamente para Wi-Fi e dados móveis.
- Reprodução sem pausas (gapless) e crossfade configurável entre faixas.
- Mixagem suave ao pular manualmente para a próxima música (quando Automix ou Crossfade estiver ativo).
- Downloads offline com gerenciamento e opção de cancelar/limpar sem travar o player.
- Pasta de músicas locais e pasta de músicas em cache direto na Biblioteca.
- Saída **bit-perfect USB/DAC**, controle de velocidade, pular silêncio, temporizador de sono e equalizador.

### Visual e experiência
- Tema **Escuro** (Obsidian Violet) e tema **Claro** com contraste revisado em todas as telas e barras.
- Menu rápido de perfil com troca de conta, alternância Claro/Escuro, Equalizador e Configurações.
- Configurações agrupadas por **Conta**, **Áudio**, **Reprodução**, **Aparência**, **Biblioteca e armazenamento** e **Geral**.
- Transições e respostas de toque rápidas, projetadas para rodar sem engasgos mesmo em chips intermediários.

### Integrações e conexões
- Login com conta Google para biblioteca, curtidas e recomendações.
- Integração com **Spotify** para acessar suas playlists.
- Suporte a fontes externas (WebDAV e SMB quando configurados) e **Ouvir junto**.

## Star History

<a href="https://star-history.com/#evrtzz7/BitHz&Date">
  <img src="https://api.star-history.com/svg?repos=evrtzz7/BitHz&type=Date" alt="Star History Chart" width="100%">
</a>

## Aviso legal

- O BitHz **não hospeda nem distribui músicas protegidas por direitos autorais**. Ele atua apenas como interface para arquivos locais e APIs públicas ou autenticadas pelo próprio usuário.
- Recursos de áudio avançado (USB/DAC, PCM, DSD/DST) dependem da compatibilidade do aparelho e do hardware externo. Controle o volume com cuidado ao usar fones ou DACs em modo de volume fixo.
- Configurações, cache, fila e downloads ficam armazenados localmente no dispositivo.

## Licença

Distribuído sob a **GNU General Public License v3.0** (`GPL-3.0-or-later`).

- Texto jurídico oficial (inglês): [LICENSE](LICENSE)
- Resumo e termos em português: [TERMOS_E_LICENCA.md](TERMOS_E_LICENCA.md)
- Componentes marcados sob MIT: [LICENSE-MIT](LICENSE-MIT)

<div align="center">

Feito por **evrtzz7** · Contato: `evertonalbuquerque2023@gmail.com`

Se o BitHz te ajudou, considere deixar uma estrela no repositório.

</div>
