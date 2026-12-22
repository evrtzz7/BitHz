# BitHz — Termos, Licença e Aviso de Direitos Autorais

Projeto: BitHz (reprodutor de música open source para Android)
Identificador do pacote: `com.bithz`
Arquitetura principal: `arm64-v8a`
Mantenedor: `evrtzz7` (`evertonalbuquerque2023@gmail.com`)
Repositório oficial: https://github.com/evrtzz7/BitHz
Ano de referência: 2026

## 1. Licença principal do projeto (GPL-3.0)

O **BitHz** é um software livre distribuído sob os termos da **GNU General Public License v3.0 (GPL-3.0)** (ou, à escolha de quem recebe o código, qualquer versão posterior publicada pela Free Software Foundation).

O texto jurídico oficial e integral em inglês permanece no arquivo `LICENSE` na raiz do repositório e deve ser sempre consultado em caso de dúvida formal. Em resumo, essa licença garante quatro liberdades fundamentais:

1. **Liberdade de usar:** você pode instalar, executar e usar o BitHz para qualquer finalidade pessoal, educacional ou comercial, sem pagamento de royalties.
2. **Liberdade de estudar:** você tem acesso completo ao código-fonte para entender como o player, os downloads, a interface e o motor nativo de áudio funcionam.
3. **Liberdade de modificar:** você pode alterar o código, corrigir erros, adaptar o visual, remover recursos ou criar funcionalidades novas.
4. **Liberdade de redistribuir:** você pode compartilhar cópias originais ou modificadas do código e do APK, desde que cumpra as obrigações da GPL-3.0 descritas abaixo.

## 2. Regras para forks, modificações e redistribuição

Se você redistribuir o BitHz (original ou modificado), em forma de código-fonte ou arquivo compilado (APK), deverá:

- **Manter a mesma licença:** qualquer obra derivada ou fork distribuído publicamente também precisa ser disponibilizado sob a **GPL-3.0**, sem restrições adicionais.
- **Fornecer o código-fonte:** quem recebe o APK deve ter acesso gratuito ao código-fonte correspondente usado para compilá-lo, incluindo scripts de build e modificações realizadas.
- **Preservar os avisos de direitos autorais:** não remova nem altere os créditos de copyright originais, os avisos de licença existentes nos arquivos ou o texto integral da GPL-3.0.
- **Indicar alterações feitas:** ao publicar uma versão modificada, deixe claro o que foi alterado em relação à versão original e a data aproximada das mudanças.
- **Identidade própria para forks:** recomenda-se usar nome, ícone e identificador de pacote distintos caso publique uma versão modificada, evitando confusão com os builds oficiais do BitHz.

## 3. Componentes e contribuições sob licença MIT

Eventuais arquivos, utilitários ou trechos originais marcados explicitamente sob a **Licença MIT** (conforme `LICENSE-MIT`) permitem uso, cópia, modificação e redistribuição com preservação do aviso de copyright e isenção de garantias.

Quando combinados com o restante do código GPL-3.0 do **BitHz**, o aplicativo como obra completa continua regido pelos termos da **GPL-3.0**.

## 4. Integrações, marcas e conteúdo de terceiros

- O BitHz pode se integrar a serviços externos (como **Spotify** e fontes de áudio/letras) e utilizar bibliotecas open source de terceiros (incluindo componentes em Kotlin, Java e C/C++).
- Nomes, logotipos, marcas registradas, capas de álbuns, letras e catálogos de música pertencem exclusivamente aos seus respectivos proprietários.
- Este projeto não é afiliado, patrocinado ou endossado pelo Spotify, Google, YouTube ou fabricantes de hardware de áudio.
- O usuário é o único responsável por respeitar os termos de uso dos serviços conectados e as leis de direitos autorais aplicáveis na sua região ao reproduzir ou baixar conteúdo.

## 5. Áudio em alta qualidade, DAC USB e hardware

- Recursos como saída **bit-perfect USB/DAC**, precisão PCM, decodificação **DSD/DST** e **Dolby Atmos** dependem diretamente da compatibilidade do aparelho, da versão do Android e do equipamento de áudio conectado.
- O usuário deve controlar o volume com cuidado ao usar fones ou DACs externos com saída de linha ou modo de volume fixo, para evitar danos auditivos ou ao equipamento.

## 6. Dados locais e privacidade

- Configurações, fila de reprodução, cache e arquivos baixados são armazenados localmente no dispositivo do usuário.
- Tokens de autenticação e preferências vinculadas a integrações só são usados para operar as funções que o próprio usuário ativou no aplicativo.
- Ao compilar ou distribuir um fork, quem publica a versão modificada assume total responsabilidade por qualquer alteração no tratamento de dados.

## 7. Isenção de garantias

O **BitHz** é fornecido no estado em que se encontra ("as is"), sem qualquer garantia expressa ou implícita de funcionamento contínuo, ausência de bugs, compatibilidade com todos os aparelhos Android, desempenho específico ou adequação a uma finalidade particular.

## 8. Limitação de responsabilidade

Em nenhuma hipótese os autores, mantenedores ou colaboradores do BitHz serão responsáveis por danos diretos, indiretos, incidentais ou consequenciais resultantes do uso ou da incapacidade de usar o aplicativo, incluindo perda de arquivos, falhas em downloads, incompatibilidades de firmware/áudio, bloqueios de conta em serviços de terceiros ou problemas de hardware.

## 9. Contribuições e contato

Contribuições são bem-vindas por pull request ou issue no repositório oficial:
- Issues e sugestões: https://github.com/evrtzz7/BitHz/issues/new
- Contato do mantenedor: `evertonalbuquerque2023@gmail.com`

Ao enviar um pull request para o BitHz, você concorda em licenciar sua contribuição sob os mesmos termos **GPL-3.0** adotados pelo projeto.

## 10. Texto oficial da licença

O texto jurídico completo e vinculativo da **GNU General Public License v3.0** está disponível em:
- Arquivo `LICENSE` na raiz deste repositório.
- Página oficial da Free Software Foundation: https://www.gnu.org/licenses/gpl-3.0.html
