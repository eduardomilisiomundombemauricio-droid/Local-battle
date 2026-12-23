# Pixel Battle Local — versão de desenvolvimento jogável

Jogo Android 2D de luta em Kotlin, com orientação horizontal e renderização por Canvas.

## Implementado nesta versão
- Menu principal e escolha de modo.
- Seleção paginada de 28 lutadores nomeados, com atributos, habilidades e paletas de cor próprias. Os desenhos continuam a ser formas procedurais originais, não spritesheets artísticos.
- Seleção entre três arenas.
- Combate em tempo real contra CPU com aproximação, ataques e dano.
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
- O modo local 1 contra 1 ainda não tem um segundo conjunto de controlos independente.
- O torneio apresenta o quadro, mas ainda não gere partidas reais e progressão dos oito jogadores.
- A campanha tem seleção de capítulos, mas não tem cenas narrativas, missões e progressão persistente.
- Os lutadores são desenhados proceduralmente com formas pixeladas; ainda não existem spritesheets artísticos finais exportados com 30 desenhos únicos para cada ação, nem animações cinematográficas completas.
- As habilidades têm efeitos e dano funcionais básicos; precisam de efeitos visuais, áudio, equilíbrio e testes adicionais.
- O pedido de alta taxa de atualização não garante 120 FPS: o ecrã, o Android, a temperatura e o desempenho do dispositivo determinam a taxa efetiva.

## Compilação
O GitHub Actions executa `gradle assembleDebug` e publica o APK de depuração como artefacto quando a compilação termina com sucesso. Uma compilação bem-sucedida confirma apenas que o APK foi gerado; não substitui testes reais no telemóvel.
