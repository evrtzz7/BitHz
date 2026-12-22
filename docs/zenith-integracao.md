# Animações e lyrics do Zenith (sem vidro), para o BitHz

Copie a pasta `sharedUi/` para dentro do projeto BitHz, aceitando a mesclagem.
Nada existente é sobrescrito: os nomes de arquivo não existem no BitHz hoje.

## O que tem

Motor de letras palavra por palavra (`sharedUi/src/jvmSharedMain/kotlin/com/motion/lyrics/`):
- `MotionLyricLine.kt`: composable `MotionLyricLine(text, words, positionProvider, style, inactiveColor, ...)`.
- `MotionLayout.kt`, `MotionHead.kt`, `MotionMath.kt`, `MotionModels.kt`: a geometria, a cabeça do cursor e o modelo `MotionWord`.

Animações (`.../com/music/bitchord/ui/components/`):
- `DampedDragAnimation.kt`: física de toque e arraste com mola, para thumb de switch e slider.
- `ContinuousCornerShape.kt`: cantos contínuos estilo iOS, com `smoothing` (padrão `CORNER_SMOOTHING`).
- `JellyPopIn.kt`: `Modifier.jellyPopIn(animateIn, startAt, reduceMotion)`, a entrada elástica de cards.
- `RubberStretch.kt`: `rubberStretch(liftPx, stretch)` e `neighbourPull(pull, sign)`, usados por barras.

## O que NÃO tem

- `MotionAdapter` do Zenith: ele liga o motor ao `LyricLine` do Zenith. Você precisa escrever o seu adaptador, que converte as suas letras em `List<MotionWord>`. Veja os campos em `MotionModels.kt`.
- Nada de vidro: backdrop, haze e liquid glass (Kyant0) ficaram fora.
- Nada do `AppleMotionEngine`: a implementação dele é privada no Zenith.
- O layout do player (`NowPlayingScreen`). A integração com as telas do BitHz ainda precisa ser feita.

## Licença e créditos

Origem: Zenith (https://github.com/rezapranata089-bit/Zenith), GPL-3.0.
O aviso de origem foi mantido no topo de cada arquivo. O motor de letras e o LiquidFlow
citam, no Zenith, os projetos binimum/am-lyrics e realidkroo/Mochy-Music. Não verifiquei
a licença deles, então confirme antes de distribuir.

## Não compilado

Este pacote não foi compilado aqui (não há SDK Android nem Gradle neste ambiente).
Ele assume Compose compatível com o do BitHz (Compose Multiplatform 1.10.3).
