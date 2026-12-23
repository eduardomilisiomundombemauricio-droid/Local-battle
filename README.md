# Pixel Battle Local — versão de desenvolvimento jogável

Jogo Android 2D de luta em Kotlin, com orientação horizontal e renderização por Canvas.

## Implementado nesta versão
- Menu principal e escolha de modo.
- Seleção paginada de 28 lutadores nomeados, com atributos, habilidades e paletas de cor próprias. Os desenhos continuam a ser formas procedurais originais, não spritesheets artísticos.
- Seleção entre três arenas.
- Combate em tempo real contra CPU com aproximação, ataques e dano.
- Controlos locais separados para dois jogadores no mesmo ecrã, incluindo movimento, salto, defesa, ataques e habilidades do segundo jogador.
- Modo de treino sem ataques da CPU e com reinício do alvo quando a vida chega a zero.
- Controlos tácteis: deslocação, salto, defesa, soco, pontapé, três habilidades e Ultimate.
- Barras de vida e energia, pausa, reinício e condição de vitória.
- Campanha com seleção de capítulos e torneio com quadro visual.
- Personagens desenhados em estilo pixelado por partes corporais animadas; ciclo de animação de 30 etapas para os movimentos base.
- A aplicação pede ao Android o modo de ecrã com maior taxa de atualização disponível.

## Controlos
- ◀ / ▶: mover o personagem.
- SALTO: saltar.
- DEFESA: bloquear.
- SOCO / PONTAPÉ: ataques básicos.
- ESPECIAL 1, 2 e 3: consomem energia.
- ULTIMATE: requer energia completa.
- MENU e PAUSA: navegação e pausa.

## Limitações conhecidas — não é ainda a versão final completa
- O modo Wi-Fi ainda é informativo: não existe descoberta de salas nem sincronização real entre dispositivos.
- O elenco expandido está representado por dados e paletas; ainda não existem retratos nem spritesheets artísticos individuais para os 28 lutadores.
- O modo local 1 contra 1 já possui controlos tácteis independentes para o segundo jogador; ainda precisa de testes de usabilidade e equilíbrio no telemóvel.
- O torneio apresenta o quadro, mas ainda não gere partidas reais e progressão dos oito jogadores.
- A campanha ainda precisa de cenas narrativas, objectivos de missão, progressão persistente e recompensas.
- Os lutadores são desenhados proceduralmente com formas pixeladas; ainda não existem spritesheets artísticos finais exportados com 30 desenhos únicos para cada ação, nem animações cinematográficas completas.
- As habilidades têm efeitos e dano funcionais básicos; precisam de efeitos visuais, áudio, equilíbrio e testes adicionais.
- O pedido de alta taxa de atualização não garante 120 FPS: o ecrã, o Android, a temperatura e o desempenho do dispositivo determinam a taxa efetiva.

## Compilação
O GitHub Actions executa `gradle assembleDebug` e publica o APK de depuração como artefacto quando a compilação termina com sucesso. Uma compilação bem-sucedida confirma apenas que o APK foi gerado; não substitui testes reais no telemóvel.

## Novos módulos adicionados (ainda não integrados ao ecrã principal)

Foram adicionadas bases de implementação separadas:
- `TournamentManager.kt`: chaveamento real para oito nomes, validação de vencedores e avanço automático de quartos para semifinais e final.
- `CampaignProgress.kt`: cinco missões com briefing, objetivo, dificuldade, recompensa e persistência local do progresso.
- `SpriteAnimation.kt`: clips de 30 poses temporais diferentes para idle, corrida, salto, ataques, defesa, especiais, Ultimate, impacto e KO. É uma base procedural para um rig; não são 30 desenhos artísticos individuais por personagem.
- `CombatRules.kt`: perfis de ataques com startup/active/recovery, alcance, defesa, stun e contador de combos.
- `LanRoomManager.kt`: descoberta DNS-SD e transporte TCP na rede Wi-Fi local, com anfitrião para até sete clientes.

## Trabalho ainda obrigatório antes de chamar esta versão de final
- Ligar os novos gestores ao menu, ao loop de combate e ao ecrã de resultados.
- Implementar o protocolo autoritativo de sincronização da partida (estado, inputs, relógio, validação, reconexão e encerramento), permissões Android em tempo de execução e testes em aparelhos diferentes. A camada TCP/descoberta já existe como base, mas o multiplayer completo ainda não está integrado.
- Criar e integrar arte original desenhada para cada personagem. O timeline de 30 poses é procedural e não cumpre, por si só, o pedido de sprites artísticos exclusivos.
- Ligar cada habilidade a animação/VFX próprios renderizados no jogo e equilibrar todos os personagens.
- Implementar as condições e recompensas reais das missões na conclusão de cada combate; o armazenamento e os dados das missões estão preparados, mas ainda não ligados ao fluxo da campanha.
- Criar o ecrã de inscrição e gestão de oito participantes e ligar cada partida do quadro às batalhas reais.
- Executar compilação, testes automatizados e testes reais de rede/latência e desempenho. Nenhuma destas alterações deve ser considerada validada por compilação ainda.
