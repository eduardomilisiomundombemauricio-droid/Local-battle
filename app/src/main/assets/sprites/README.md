# Pipeline de sprites artísticos

O jogo já tem um carregador Android integrado para folhas PNG com transparência.

## Formato obrigatório

- Formato: PNG RGBA (fundo transparente).
- Grelha: 10 colunas x 6 linhas.
- Total: 60 frames distintos por folha.
- Tamanho recomendado por frame: 256 x 256 px.
- Tamanho total recomendado: 2560 x 1536 px.
- Todos os frames da folha devem manter a mesma caixa, escala, âncora dos pés e proporções.
- Não repetir frames para preencher a grelha.

## Clips principais por personagem

Cada diretório de personagem deve conter estas folhas:

- `run.png` — corrida/movimentação.
- `jump.png` — salto.
- `punch.png` — ataque básico.
- `block.png` — defesa.
- `special_1.png` — habilidade especial 1.
- `special_2.png` — habilidade especial 2.
- `special_3.png` — habilidade especial 3.
- `ultimate.png` — Ultimate.

Clips adicionais opcionais: `idle.png`, `kick.png`, `hit.png` e `ko.png`.

## Identificadores de personagem

Os IDs são gerados a partir do nome no elenco, em minúsculas, substituindo espaços e pontuação por underscore:

`thor`, `steve_rogers`, `sam_wilson`, `scott_lang`, `loki`, `shang_chi`, `mr_fantastic`, `invisible_woman`, `human_torch`, `the_thing`, `magneto`, `cyclops`, `beast`, `nightcrawler`, `mystique`, `gambit`, `yelena`, `bucky_barnes`, `u_s_agent`, `red_guardian`, `ghost`, `sentry`, `shuri`, `m_baku`, `namor`, `namora`, `attuma`, `doctor_doom`.

## Caminho e integração

Guardar as folhas em:

`app/src/main/assets/sprites/<fighter_id>/<clip>.png`

O `SpriteSheetRepository` extrai o frame solicitado, desenha-o no Canvas e espelha o personagem conforme a direção. Se a folha ainda não existir, o jogo usa temporariamente o desenho de reserva existente.

## Estado real dos recursos

O carregador e o ponto de integração estão no código. **As 28 x 8 folhas artísticas finais ainda não foram adicionadas**; não se deve confundir o carregador com os ficheiros PNG finais. A integração só fica visualmente completa depois de colocar e validar as folhas individuais neste caminho.
