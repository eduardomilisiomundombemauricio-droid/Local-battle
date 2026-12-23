# Pixel Battle Local — protótipo 0.2

Projeto Android em Kotlin com interface inicial para criação de sala e seleção do modo.

## Incluído
- Criação de sala pelo anfitrião e escolha entre batalha normal e torneio.
- Limite conceptual de 8 participantes, contando o anfitrião.
- Ecrã de batalha normal 1 contra 1.
- Sorteio dos quatro confrontos das quartas de final quando existem 8 participantes.
- Workflow GitHub Actions para tentar compilar e disponibilizar um APK de depuração.

## Limitações desta versão
Esta versão ainda NÃO implementa a ligação real entre telemóveis, descoberta/entrada de convidados, sincronização de combate, personagens, animações, áudio, nem avanço automático dos vencedores até à final. A lista de participantes ainda é apenas local ao anfitrião. O código da sala é demonstrativo, não autentica nem liga dispositivos.

O APK, se a compilação passar, será apenas desta interface/protótipo e não do jogo multiplayer completo.
