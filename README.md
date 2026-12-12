# Clone do repo

git clone https://github.com/FelipeBarboz/miguel-o-vigia.git

git switch (Seu nome exatamente como ta na branch)

# Fluxo de commit

git add .

git commit -m "(nome do seu commit)"

git push origin (Seu Nome exatamente como ta na branch)

# MIGUEL.EXE

Mod de terror para **Minecraft Java 1.21.1**, **Fabric** e **Java 21**. A imagem PNG enviada pelo usuário é exibida como uma figura plana vertical de 2,7 blocos de altura, sempre voltada para a câmera, mantendo proporção e transparência. Ela observa seus caminhos, aparece ao longe e desaparece quando você a encara. Depois de três avisos, ela inicia uma caçada real.

## Instalar

1. Instale Java 21 e crie um perfil Fabric para Minecraft **1.21.1**, usando Fabric Loader **0.16.5 ou posterior**.
2. Instale [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.1) para **1.21.1** (a compilação usa **0.102.1+1.21.1**).
3. Copie `miguel-exe-1.14.0.jar` e o JAR do Fabric API para a pasta `mods` da instalação.
4. Inicie pelo perfil Fabric. Em multiplayer, instale o mod e o Fabric API **no servidor e em todos os clientes**.

Não use o arquivo `-sources.jar` como mod. Não é compatível com Forge, NeoForge, Bedrock ou outras versões do Minecraft.

## Voz sem aparição — versão 1.14.0

No Overworld e no Mundo Miguel, a fala **“Eu vou te matar, mano”** pode tocar sozinha, sem invocar criatura nem mostrar imagem. Cada evento tira **8 pontos de sanidade permanentemente** e soma **45 de tensão**. A perda segue a cura exclusiva pelo Pedaço de Merda. Não aumenta o nível de poder nem conta como aviso para o sequestro; as caçadas naturais continuam exigindo três aparições prévias.

O intervalo sorteado é de **60–120 segundos elegíveis**, inclusive para a primeira fala. O relógio pausa durante encontros ativos, música calmante próxima, sono, morte, Criativo/Espectador e fora das duas dimensões mencionadas. O evento aguarda se há um Miguel vivo a até 48 blocos ou um susto/alucinação prestes a ocorrer. Pode acontecer de dia e no Pacífico. A fala é ouvida apenas pelo jogador afetado, a 75% do volume de Criaturas hostis, sem loop e sem depender da distância de uma entidade.

Esse evento é independente das três falas de caçada: **não avança a sequência 1 → 2 → 3**, nem altera a regra de uma fala de início por caçada. O aumento de tensão pode preparar manifestações posteriores, mas a fala não gera nenhuma imediatamente. Os relógios são reiniciados ao desconectar.

Teste com `/vigia voz`, seguido de `/vigia sanidade` e `/vigia status`, em Sobrevivência. O comando força o evento sem esperar o intervalo; confira o áudio, a perda de oito pontos, o aumento de 45 e a ausência de uma nova criatura. Para testar a ocorrência automática, aguarde em uma área aberta e iluminada, sem toca-discos tocando. **Compilação e verificações de lógica foram executadas; o áudio e a frequência percebida ainda precisam de teste numa partida.**

## Falas alternadas nas caçadas — versão 1.13.0

Cada caçada real iniciada com sucesso toca **apenas um dos três áudios enviados**, uma única vez no início, nesta ordem:

1. `EU VOU CAGAR NA SUA CARA.mp3` → `ovigia:cacada_1` (3,98 segundos).
2. `eu vou cagar na cara.mp3` → `ovigia:cacada_2` (3,18 segundos).
3. `eu-vou-te-matar-mano_0rLUCcdK.mp3` → `ovigia:cacada_3` (1,75 segundo).

A quarta caçada volta ao primeiro áudio. A sequência é individual por jogador, continua entre mortes, trocas de dimensão e `/vigia parar`, mas reinicia após desconexão ou encerramento do servidor. Aparições, totens, observadores, alucinações, visitas musicais e tentativas de caçada que não conseguiram gerar a criatura não tocam nem avançam essa sequência.

As falas substituem o grito de Enderman que anunciava a caçada e são ouvidas somente pela vítima, sem atenuação por distância, a 85% do volume da categoria **Criaturas hostis**. Não há loop nem repetição ao longo da perseguição. Forçar outra caçada rapidamente interrompe a fala da caçada anterior antes de tocar a próxima. A fala de pouca vida **“Eu só quero viver”** permanece como evento separado quando o Miguel está quase morrendo.

Os três arquivos foram convertidos integralmente para OGG Vorbis mono 44,1 kHz, sem cortes, com carregamento antecipado e legendas opcionais. Para testar, execute `/vigia cacada` em Sobrevivência num campo aberto; espere o áudio terminar, use `/vigia parar` e repita quatro vezes para ouvir 1 → 2 → 3 → 1 sem acumular o poder de sequestro. Teste também dois jogadores e tentativas sem espaço livre. As 51 verificações de lógica incluem ordem, repetição do ciclo e independência por jogador. **A reprodução dentro de uma partida ainda precisa ser conferida.**

## Fala com pouca vida — versão 1.12.0

Quando um golpe de jogador deixa o Miguel de combate vivo com **25% da vida máxima ou menos** (até **9 dos 36 pontos** normais), ele toca o áudio enviado **“Eu só quero viver”**. Funciona com golpes diretos e projéteis cujo atacante é um jogador. O golpe deve realmente reduzir a vida; dano bloqueado não dispara. Um golpe que mata diretamente não toca essa fala.

O áudio toca **uma única vez por criatura**, mesmo que receba outros golpes ou seja curada. Uma nova caçada com uma nova criatura pode tocar novamente. Aparições, observadores, alucinações e Miguel pacífico ouvindo o disco não disparam. A fala não muda dano, velocidade, drops ou comportamento de combate.

O som sai da posição do Miguel e é audível aos jogadores próximos, com atenuação normal e volume da categoria **Criaturas hostis**. Não há loop. O arquivo foi convertido para OGG Vorbis mono 44,1 kHz; foram removidos apenas os 0,32 segundo de silêncio inicial, ficando com cerca de 2,46 segundos. Usa carregamento antecipado. Há legenda quando as legendas do Minecraft estão ativadas.

Teste em Sobrevivência, num lugar aberto, com `/vigia cacada`: acerte golpes até deixar a criatura com pouca vida e confira a fala, depois mais um golpe não letal para verificar que não repete. Teste também uma morte direta, uma nova caçada, arco e outro jogador próximo. Para ouvir o arquivo isoladamente com cheats: `/playsound ovigia:eu_so_quero_viver hostile @s ~ ~ ~ 1 1`. As 47 verificações de lógica incluem o limiar, repetição, golpes letais e independência entre criaturas. **A reprodução e o combate ainda precisam ser conferidos numa partida; não houve teste interativo.**

## Textura do microfone — versão 1.11.3

O microfone agora usa o PNG enviado, com transparência preservada e sem alterações na imagem. O modelo `item/handheld` mostra essa textura no inventário, na mão e quando o item está no chão, com espessura gerada pelo Minecraft. Substitui a aparência de cubos da versão anterior; dano, durabilidade e receita continuam iguais. A textura fica em `textures/item/microfone.png`, incluída automaticamente no atlas de blocos/itens.

Teste `/give @s ovigia:microfone` e confira inventário, primeira/terceira pessoa e item no chão. A compilação, a correspondência exata do PNG e o registro da textura no atlas foram verificados. **A aparência dentro do jogo ainda não foi conferida nesta entrega.**

## Correção das texturas — versão 1.11.2

Corrigido o quadriculado roxo e preto do Bloco de Miguel, dos dois minérios e dos ícones da barra e da armadura. Os modelos já apontavam para a imagem correta, mas a textura `ovigia:entity/miguel` não estava incluída no atlas de blocos/itens: o Minecraft não inclui automaticamente a pasta de entidades nesse atlas.

O arquivo `assets/minecraft/atlases/blocks.json` agora adiciona explicitamente essa textura como sprite, sem remover as entradas vanilla. O Bloco de Miguel continua com o rosto nos seis lados; os minérios mantêm o rosto cercado por pedra/ardósia. O PNG e o recorte do rosto nos modelos não foram alterados.

Substitua o JAR anterior e reinicie o jogo. A correção vale para blocos já colocados e itens existentes. Confira o bloco, os dois minérios, a barra e os quatro ícones da armadura no inventário, na mão e no chão. `python3 scripts/validate_model_textures.py build/libs/miguel-exe-1.14.0.jar` confere tanto a presença dos PNGs quanto o registro das texturas próprias no atlas. **A compilação e a checagem dos recursos não substituem a conferência visual no Minecraft, ainda pendente nesta entrega.**

## Flores com rosto — versão 1.11.1

Dentro do **Mundo Miguel**, as flores recebem uma pequena estampa do rosto dele sobre a parte florida. Inclui flores pequenas, a metade superior das flores altas, pétalas rosas (uma face por grupo de pétalas) e flores em vasos. Também acompanha os demais blocos florais da tag vanilla `flowers`, como azaleia florida e flor de esporos. Folhas de árvores permanecem como folhagem.

É um efeito visual local da dimensão: as plantas originais, suas colisões, drops e receitas permanecem. Funciona em flores já existentes e recém-colocadas, sem precisar gerar chunks novos. Ao retornar ao Overworld, Nether ou End, as flores aparecem normalmente. O rosto usa a região da face do mesmo PNG, orientada para a câmera, com a iluminação do ambiente e ocultação por paredes.

As estampas aparecem a até **48 blocos da câmera**, somente em chunks já carregados. A busca é distribuída entre ticks e ignora seções sem flores; novas plantas próximas são reconhecidas em até cerca de 0,65 segundo a 20 TPS. Quebrar/substituir uma flor interrompe sua estampa imediatamente no próximo frame. O cache é descartado ao trocar de mundo ou desconectar.

Para testar com cheats: entre usando `/vigia dimensao`, plante papoula, girassol, pétalas rosas e uma papoula em vaso. Observe de perto, caminhe em volta, quebre/replante e compare a mesma flor após `/miguel voltar`. Confira também iluminação, morte/reconexão, uma área com muitas flores e recarregamento de recursos. **A compilação e as verificações de lógica foram executadas; a aparência e o desempenho precisam ser conferidos dentro de uma partida.**

## Barras, minérios, bloco e armadura — versão 1.11.0

**Barra de Miguel** (`ovigia:barra_de_miguel`) pode ser obtida minerando ou derrotando o Miguel real de combate:

- **Minério de Miguel** e sua variante de **ardósia**: oito tentativas de veio por chunk, com tamanho de até seis blocos, entre **Y −48 e 48**, nos biomas do Overworld. Só aparece em chunks novos; a geração depende do terreno e pode colocar menos blocos. Biomas do Overworld usados no Mundo Miguel também recebem a geração.
- Precisa de **picareta de ferro ou melhor**. Cada minério solta uma barra diretamente, sem fundição. Fortuna aumenta o rendimento; Toque Suave entrega o próprio minério. Ferramentas inadequadas não entregam o recurso.
- Derrotar o Miguel de combate com participação do jogador entrega **2–4 barras**, com bônus vanilla de Saque. Desaparecimentos por tempo, aparições, observadores pacíficos e alucinações não entregam barras. A regra `doMobLoot` continua valendo.
- **Nove barras → um Bloco de Miguel** na bancada; um bloco volta a nove barras. O bloco também requer picareta de ferro para ser recuperado.

A armadura usa os formatos vanilla de capacete, peitoral, calças e botas, substituindo o material por barras de Miguel: **5 + 8 + 7 + 4 = 24 barras** para o conjunto. As receitas são liberadas ao obter uma barra; a descompactação é liberada ao obter o bloco. Os itens aparecem nas abas de ingredientes, combate, blocos de construção e blocos naturais do Criativo.

| Peça | Proteção | Durabilidade |
|---|---|---|
| Capacete de Miguel | 3 | 363 |
| Peitoral de Miguel | 8 | 528 |
| Calças de Miguel | 6 | 495 |
| Botas de Miguel | 3 | 429 |

A proteção, tenacidade (2 por peça) e durabilidade equivalem às da armadura de diamante. Encantabilidade: 15. Pode ser encantada e reparada na bigorna com **Barra de Miguel**, e tem desgaste normal. Não concede imunidade ao Miguel nem cura sanidade. A aparência personalizada usa peças cúbicas animadas com o corpo, braços, pernas e cabeça; todas as superfícies mostram o rosto dele. Os ícones têm silhuetas distintas de barra e das peças. Os minérios têm moldura de pedra/ardósia e o bloco de armazenamento tem o rosto em toda a superfície. Os modelos usam coordenadas UV do PNG original, sem alterar a imagem. A aparência da armadura é renderizada pelo cliente; enfeites de ferraria não são desenhados pelo renderizador personalizado.

Com cheats, teste:

```mcfunction
/give @s ovigia:barra_de_miguel 64
/give @s ovigia:minerio_de_miguel 8
/give @s ovigia:minerio_de_miguel_de_ardosia 8
/give @s ovigia:bloco_de_miguel
/give @s ovigia:capacete_de_miguel
/give @s ovigia:peitoral_de_miguel
/give @s ovigia:calcas_de_miguel
/give @s ovigia:botas_de_miguel
```

Confira os formatos vanilla na bancada, a conversão de ida/volta do bloco, mineração com ferramentas corretas/incorretas, Fortuna, Toque Suave, encantamentos e reparo. Use F5 para conferir todas as peças equipadas enquanto caminha e agacha. Em Sobrevivência, force `/vigia cacada` num lugar aberto e derrote a criatura antes de ela desaparecer para testar o drop. Explore **chunks novos** nas alturas indicadas para verificar a geração natural. Teste também multiplayer, visão de outro jogador, armaduras parciais e escalas de interface.

Validação automatizada adicional: `./gradlew runServer -PvalidateEquipmentData` lê as seis receitas, seis avanços, quatro tabelas de loot e a configuração de geração com os codecs reais de 1.21.1. O servidor de desenvolvimento encerra na EULA, sem abrir uma partida. **A aparência equipada, a mineração, a distribuição no terreno e os drops reais ainda precisam de teste dentro do jogo.**

## Órbita e sincronização do susto — versão 1.10.1

As cinco alucinações agora aparecem distribuídas em círculo, a cinco blocos do jogador. Fazem uma volta completa em **três segundos**, acompanhando o jogador caso ele se mova. Depois, todas avançam simultaneamente a partir dos seus lados do círculo. Continuam sem dano nem colisão e desaparecem ao alcançar o jogador. A sequência completa tem limite de dez segundos e funciona em qualquer dimensão.

O áudio do susto tinha aproximadamente **0,86 segundo de silêncio inicial**, maior que os 0,6 segundo da imagem. Esse trecho foi removido, preservando o restante do grito (agora com cerca de 3,18 segundos). O som curto usa carregamento antecipado em vez de streaming, para evitar a espera de carregar/decodificar o arquivo no primeiro susto. Imagem e som continuam sendo acionados no mesmo evento do cliente. A música do disco e os demais áudios não foram alterados.

Teste `/vigia alucinacao`: confira a órbita parado e caminhando, seguida do avanço simultâneo e desaparecimento sem dano. Teste `/vigia susto`, inclusive a primeira vez após iniciar e após F3+T: a imagem deve coincidir com o início do grito. A compilação e as 42 verificações de lógica passaram; o arquivo de som foi analisado para confirmar a remoção do silêncio inicial. **A sincronia percebida e o movimento ainda precisam ser conferidos em uma partida; não houve teste interativo.**

## Eventos de terror — versão 1.10.0 (com ajustes da 1.10.1)

Em Sobrevivência/Aventura, MIGUEL.EXE envia mensagens privadas no chat a cada **45–75 segundos**, alternando nesta ordem e voltando ao início:

- Oh mother god
- Fuck me!!
- Cala boca e não reclama que eu vou cagar na cara
- eu vou cagar na sua cara
- vai peida peida peida que eu to ouvindo

No Overworld e no Mundo Miguel, acontece um susto de tela: o PNG ocupa a tela por **0,6 segundo**, com o áudio enviado `grito-da-fugi.mp3`, convertido em OGG Vorbis mono (cerca de 3,18 segundos após remover o silêncio inicial na versão 1.10.1). O som toca uma vez, com volume de reprodução de 65%, respeitando o volume geral. É uma aparição breve única, sem sequência de flashes rápidos. Cada susto soma **45 de tensão** e tira **12 de sanidade permanentemente**. O primeiro pode ocorrer após 100 segundos elegíveis; os próximos têm intervalo de 90–150 segundos. Ele não conta como manifestação para o sequestro e não elimina a necessidade dos três avisos para uma caçada natural. F1 e menus escondem a imagem.

Com **sanidade zero**, o Miguel real de combate recebe **18% de velocidade extra e +2 de dano**, respeitando os limites de velocidade base 0,74 e dano base 22. O intervalo mínimo entre golpes cai de 20 para 12 ticks. A perseguição continua sujeita ao alcance, navegação, dificuldade, armadura e demais regras do Minecraft. Observadores do Mundo Miguel e visitantes musicais continuam pacíficos.

Também com sanidade zero, surgem **cinco alucinações** em círculo ao redor do jogador a cada **25–40 segundos**, em **qualquer dimensão**, inclusive Nether, End e dimensões de outros mods. Orbitam por três segundos e depois avançam juntas a até 0,55 bloco por tick e desaparecem ao chegar a menos de 0,85 bloco do jogador, ou após dez segundos. São imagens locais: só a vítima vê, não têm colisão nem causam dano, não aumentam o poder de sequestro e podem atravessar terreno. Paredes podem escondê-las pelo teste normal de profundidade. Comer o Pedaço de Merda e sair do zero impede novos grupos; um grupo já iniciado termina normalmente.

Os eventos automáticos pausam enquanto o jogador está morto, dormindo, no Criativo ou no Espectador. A música do disco em um toca-discos próximo pausa novos sustos e alucinações; as mensagens continuam. As alucinações também funcionam no Pacífico. Trocar de dimensão, morrer ou desconectar limpa os efeitos visuais em andamento. A sanidade continua persistente e só é curada pelo alimento.

Com cheats/operador, teste individualmente:

```mcfunction
/vigia mensagem
/vigia susto
/vigia alucinacao
/vigia sanidade
/vigia status
```

`mensagem` avança uma frase; `susto` força a imagem e o áudio; `alucinacao` cria as cinco cópias mesmo sem sanidade zero. Use Sobrevivência para conferir perda de sanidade. Esses comandos ignoram os intervalos automáticos. Para chegar de 100 a zero num teste, execute `/vigia susto` nove vezes, espaçando para conferir o efeito. Depois aguarde o grupo automático, teste Nether/End e confira a cura com alimento. Compare a caçada real antes/depois do zero, teste dois jogadores e retire/recoloque o disco. **A apresentação visual, a reprodução do grito e o combate ainda precisam ser conferidos dentro do Minecraft.**

## Receita simplificada — versão 1.9.1

O disco que acalma MIGUEL.EXE agora custa apenas **1 papel + 1 pó de redstone → 1 disco**. A receita não tem formato e cabe na grade 2×2 do inventário. O desbloqueio continua sendo ao obter redstone.

## Sanidade permanente e áudio — versão 1.9.0

A sanidade agora é salva **por UUID do jogador, no arquivo `data/ovigia_sanity.dat` do mundo**, usando o sistema PersistentState do Minecraft. A perda permanece após morrer/renascer, trocar de dimensão, mudar de modo de jogo, desconectar e reiniciar normalmente o servidor. Música, espera, saída da dimensão e `/vigia parar` **não recuperam sanidade**. O salvamento segue o autosave e o encerramento normal do Minecraft.

A única cura implementada é **terminar de comer Pedaço de Merda / Piece of Poop**: cada unidade recupera **25 pontos**, até o máximo de 100. Quatro unidades curam de zero até 100. Interromper a animação de comer não cura. O item continua aplicando Veneno I por dez segundos, como nas versões anteriores, e pode ser comido mesmo com a fome cheia. Outros alimentos e leite não curam sanidade. Criativo/Espectador continuam sem novas perdas por aparições, mas entrar nesses modos não apaga perdas existentes; consumir o item no Criativo ainda segue a regra vanilla de não gastar a pilha.

Com **sanidade exatamente zero**, o áudio fornecido `1796964135792-gffr28.mp3` toca em loop, em OGG Vorbis mono e com ganho de reprodução **0,12 (12%)**, respeitando o volume **Ambiente** e o volume geral. Só o jogador afetado o escuta. O loop para assim que a sanidade sobe acima de zero, ao morrer ou sair da partida. Após renascer/reconectar, volta caso a sanidade salva ainda esteja em zero. Não são criadas cópias sobrepostas do áudio a cada sincronização. Recarregar recursos recria o som se necessário.

**Atualização de mundos antigos:** a versão 1.8.0 guardava sanidade somente em memória. Valores perdidos ao fechar aquela versão não podem ser recuperados; a persistência começa com os dados registrados pela 1.9.0. Jogadores sem registro começam com 100.

Teste manual: chegue a zero através das aparições, confira o som baixo e a repetição após o fim do áudio; coma uma unidade e confira 25 pontos e interrupção imediata do loop. Repita com animação interrompida, morte, reconexão, troca de dimensão, modo Criativo e fechamento/reabertura do mundo. Confira que outro jogador mantém seu próprio valor. O teste automatizado `./gradlew runServer -PvalidateSanityPersistence` grava e relê NBT comprimido, confere cura e isolamento por UUID antes da exigência de EULA em uma instalação nova. **O ciclo completo dentro de uma partida e a audição do loop ainda precisam de teste no Minecraft.**

## Observadores e sanidade — versão 1.8.0

Enquanto o jogador está no Mundo Miguel, aparecem **grupos de dois ou três observadores** a **18–30 blocos de distância**. A primeira tentativa acontece cerca de 12 segundos após a entrada, depois da sequência de órbita. Um grupo fica por até 15 segundos, com novas tentativas de grupo a cada 30 segundos. Os observadores ficam parados olhando para a vítima, sem atacar, perseguir ou reagir com violência a golpes. Desaparecem se ela chegar a menos de 8 blocos, afastar-se mais de 80, morrer, sair da dimensão ou desconectar. Não desaparecem simplesmente por serem encarados.

São entidades reais, visíveis também para outros jogadores próximos, com até três por jogador. A geração procura posições separadas entre si, com chão, volume livre, sem fluidos e linha de visão, apenas em chunks carregados. Se não houver espaço para pelo menos dois, o grupo não é colocado e uma nova tentativa ocorre após cinco segundos. Não há carregamento forçado ou alteração de terreno. Os observadores funcionam no Pacífico e no Criativo; jogadores em Espectador não atraem grupos. Eles não elevam o poder do sequestro nem causam manchas de ataque.

**Sanidade:** começa em 100 e tem mínimo 0. A barra fica no canto superior esquerdo da interface. Cada manifestação natural, de totem ou de caçada bem-sucedida reduz **8 pontos**; cada observador dimensional colocado para aquele jogador reduz **6 pontos**. Portanto, um grupo de três custa 18 pontos. A perda ocorre uma vez no surgimento, não a cada frame ou segundo olhando. Tentativas de geração que falharam, cópias visuais da órbita e visitas pacíficas atraídas pelo disco não reduzem sanidade. Outros jogadores não perdem pontos por entidades geradas exclusivamente para outra vítima.

Quanto menor a sanidade, maior o tremor visual e a dessaturação. O tremor desloca apenas a imagem da cena, com intensidade limitada; não altera comandos de movimento, direção de mira ou posição no servidor. A dessaturação chega no máximo a **75%**, preservando 25% das cores originais. O HUD mantém sua legibilidade e o VHS continua funcionando na dimensão. O pós-processamento não é aplicado sobre menus.

Desde a versão 1.9.0, a sanidade é persistente e não tem recuperação automática: só o Pedaço de Merda recupera pontos, conforme descrito acima. Criativo e Espectador não sofrem novas reduções.

Teste com cheats:

```mcfunction
/gamemode survival
/vigia dimensao
/vigia sanidade
```

Espere pelo primeiro grupo em um lugar aberto. Confira pelo menos dois Miguels distantes, ausência de ataques, queda da barra e aumento gradual dos efeitos. Aproxime-se para fazê-los sumir, espere outro grupo, coma Pedaço de Merda e observe a recuperação. Retorne com `/miguel voltar` e confira que não existe recuperação automática. Teste também dois jogadores, Pacífico, Creativo/Espectador, morte, janela redimensionada e recarregamento de recursos (F3+T).

O shader foi validado com `glslangValidator` junto ao vertex shader vanilla de 1.21.1. O efeito usa um processador próprio e não substitui o slot de pós-processamento do GameRenderer. Os recursos de programa usam o prefixo exclusivo `ovigia_sanity` no namespace `minecraft`, exigido pelo carregador de programas de pós-processamento dessa versão; nenhum shader vanilla é sobrescrito. Falhas de carregamento são registradas no log e desativam apenas esse efeito até recarregar os recursos. **Compatibilidade com shaders de terceiros, a aparência dos efeitos e o comportamento dos grupos ainda precisam de teste dentro do jogo.**

## Entrada e filtro VHS — versão 1.7.0

Ao entrar no **Mundo Miguel**, seis cópias visuais de MIGUEL.EXE orbitam o jogador durante **200 ticks (10 segundos a 20 TPS)**, num raio de 4,2 blocos, acompanhando seu deslocamento. Elas são renderizadas localmente, não são entidades de combate, não têm colisão, não causam dano e não aumentam poder ou tensão. Cada jogador vê sua própria sequência; as cópias desaparecem ao fim dela. Paredes/terreno podem ocultar as cópias pelo teste de profundidade normal.

Durante esses dez segundos, toca um trecho inicial da mesma música do disco em versão distorcida: tom mais grave, áudio filtrado, tremolo e eco, com entrada e saída graduais. O arquivo é OGG Vorbis mono, com dez segundos exatos. Usa a categoria de volume **Discos**, sem distância sonora e sem loop. Não dispara a mecânica de acalmar criaturas do toca-discos, pois é uma trilha de entrada local.

A tela pulsa suavemente em um ciclo de dois segundos durante a órbita, com variação de luminosidade de baixa intensidade. O filtro **VHS** continua enquanto o jogador estiver vivo na dimensão: linhas horizontais semitransparentes, ruído pontual, uma faixa móvel de tracking e bordas coloridas discretas. É uma sobreposição de interface, não um shader que distorce a cena inteira. Os detalhes do mundo permanecem visíveis.

Áudio, órbita e filtro são cancelados ao sair da dimensão, morrer ou desconectar. Ao entrar novamente (inclusive ao carregar um personagem salvo nessa dimensão), a sequência recomeça. A pausa local pausa o contador. F1 oculta o filtro da interface, mas não as cópias no mundo nem o áudio. O filtro também não cobre menus abertos.

Para testar, use `/vigia dimensao` e espere dez segundos: confira seis cópias orbitando sem atacar, música distorcida, pulsação e fim da sequência; o VHS deve continuar. Saia com `/miguel voltar` e confirme a interrupção dos efeitos. Repita saindo antes dos dez segundos, com pausa, morte, reconexão, diferentes escalas de interface e dois jogadores. **Compilação e testes de duração não substituem essa verificação audiovisual, ainda pendente dentro do jogo.**

## Manchas na tela — versão 1.6.0

Quando MIGUEL.EXE acerta um ataque no jogador, o servidor envia o efeito **apenas para a vítima**. Se o ataque não causar acerto válido (por exemplo, um bloqueio total), não há sujeira. Aparições e encontros musicais continuam sem atacar.

São seis manchas marrons irregulares, com pequenas gotas, restritas aos **22% externos de cada lateral**. A faixa central de pelo menos **56% da largura da tela fica completamente limpa**, incluindo a mira. A opacidade máxima é **42%**, permitindo enxergar através das manchas. As formas são desenhadas em código e se adaptam à resolução e à escala da interface.

O efeito dura **oito segundos de jogo**; nos três últimos, desaparece gradualmente. Golpes repetidos renovam o tempo e variam o desenho, mas não somam opacidade nem aumentam a quantidade de manchas. O efeito é limpo ao morrer, trocar de dimensão, sair da partida ou entrar no Espectador. Não aparece sobre menus abertos nem com a interface escondida por F1.

Com operador/cheats, teste sem levar dano:

```mcfunction
/vigia sujeira
```

Para testar o disparo real, use `/vigia cacada` em Sobrevivência e deixe MIGUEL.EXE acertar um golpe (use armadura para sobreviver). Verifique transparência, centro livre, expiração, novos golpes, escudo, escalas de interface, morte e troca de dimensão. Em multiplayer, confirme que somente a vítima recebe as manchas. **O efeito foi compilado e sua duração/transparência limitada foram verificadas por lógica, mas ainda precisa de avaliação visual dentro do jogo.**

## Escalada e Mundo Miguel — versão 1.5.0

Cada manifestação hostil bem-sucedida aumenta o poder em um nível, até **6**. Contam aparições naturais, aparições de totens, início de caçadas e aparições/caçadas forçadas por comando. Visitas pacíficas atraídas pela música não aumentam o poder. Uma tentativa sem lugar para surgir também não conta.

| Poder | Velocidade base | Dano base |
|---|---|---|
| 1 | 0,54 | 12 |
| 2 | 0,58 | 14 |
| 3 | 0,62 | 16 |
| 4 | 0,66 | 18 |
| 5 | 0,70 | 20 |
| 6 — limite | 0,74 | 22 |

A perseguição mantém o multiplicador de movimento 1,15. Os valores de dano ainda são modificados por dificuldade e armadura. Aparições continuam inofensivas; o poder define a força das manifestações de combate. O descanso após uma caçada não apaga o poder. Ele é individual, fica em memória e reinicia ao encerrar a sessão (saída, morte, mudança de dimensão, modo inelegível ou `/vigia parar`).

Na sexta manifestação aparece um aviso, seguido de **teleporte após cinco segundos** ao **Mundo Miguel**, mesmo se a aparição sumir antes. A música pausa a contagem enquanto o jogador está em sua área. As manifestações posteriores não podem aumentar atributos acima do limite. `/vigia status` agora informa também **Poder: N/6**.

A dimensão `ovigia:mundo_miguel` usa o gerador de ruído, os biomas e o tipo dimensional do Overworld, com seu próprio terreno e salvamento. **Não copia construções nem alterações de blocos do mundo original.** O céu é uma caixa panorâmica com o PNG gigante do Miguel nos seis lados, sem nuvens vanilla. Animais e monstros visíveis recebem máscaras fotográficas na altura dos olhos, usando o recorte do rosto da mesma imagem. Os corpos e as IAs vanilla permanecem; as máscaras são planos voltados para a câmera, não novas malhas anatômicas específicas para cada espécie. Jogadores e MIGUEL.EXE não recebem máscaras extras. Os efeitos são exclusivos dessa dimensão.

A chegada procura chão sólido e dois blocos de espaço livre perto das coordenadas equivalentes. Quando necessário, cria uma pequena plataforma de obsidiana acima da superfície (por exemplo, sobre oceanos). Se não houver altura segura, o teleporte é recusado e tentado novamente. Há cinco segundos de resistência e a queda/velocidade são zeradas ao chegar. A geração inicial de chunks pode levar alguns instantes.

**Saída disponível sem cheats:** `/miguel voltar`. Retorna para uma posição segura próxima ao ponto inicial do Overworld, não necessariamente ao local do sequestro. O comando continua disponível depois de sair e entrar no servidor. A dimensão usa as regras vanilla de morte, camas, portais e inventário; os encontros automáticos do diretor ficam restritos ao Overworld original.

Com operador/cheats, use `/vigia dimensao` para testar a dimensão diretamente. Para testar a escalada, use `/vigia parar`, depois force seis aparições com `/vigia aparicao`, acompanhando `/vigia status`; espere cinco segundos após a sexta. Ao contrário das versões antigas, forçar uma aparição substitui a criatura ativa sem apagar o poder acumulado.

Instale o mod no servidor e em todos os clientes e reinicie o mundo/servidor para carregar a nova dimensão. Testes manuais pendentes: seis manifestações, ida/volta, chegada sobre oceanos e montanhas, céu ao olhar em todas as direções, máscaras em animais/monstros/bebês, saída após reconectar, morte e compatibilidade com shaders/mods de renderização. Não houve teste de jogo interativo nesta entrega.

## Microfone e disco — versão 1.4.0

**Microfone** (`ovigia:microfone`): arma com textura própria e modelo de item na mão, dano total base **7**, velocidade de ataque **1,4** e durabilidade **250**, com comportamento de espada de ferro (incluindo encantamento, reparo e desgaste). Está no Criativo em **Combate**. Receita na bancada, onde `I` = barra de ferro, `R` = redstone e `S` = graveto:

```text
 I
IRI
 S
```

**SP(Pais solteiros)** (`ovigia:disco_sp`): disco reproduzível no toca-discos vanilla. Usa o áudio fornecido pelo usuário, convertido de MP3 para OGG Vorbis mono, duração de **216,317 segundos** (aproximadamente 3min36s), sem cortes. A imagem do disco reutiliza a textura vanilla do disco Wait; o nome e a faixa são próprios. O som é transmitido em streaming, usa a categoria de volume de discos e atenuação do Minecraft. Está no Criativo em **Ferramentas e utilidades**. Receita sem formato: **1 papel + 1 pó de redstone**, em qualquer posição da grade do inventário ou da bancada. As duas receitas são desbloqueadas ao obter redstone.

Ao tocar esse disco no Mundo Superior, com um jogador elegível num raio de **24 blocos**, MIGUEL.EXE surge a 8–12 blocos do toca-discos e tenta se aproximar pela navegação normal até ficar a cerca de 3,5 blocos. Notas musicais aparecem sobre ele. Não desaparece ao ser encarado, não ataca e não reage aos golpes enquanto está ouvindo. Criaturas que já estavam perseguindo alguém nessa área também são acalmadas. Espaço livre e chão seguro continuam sendo necessários para surgir; terrenos sem rota podem impedir a aproximação completa.

O sistema acompanha o estado real de reprodução do toca-discos, inclusive discos inseridos por outros mecanismos e caixas recarregadas em chunks. Não depende apenas do clique do jogador. Enquanto outra faixa é tocada, o comportamento normal continua; somente este disco acalma a entidade. O volume local estar no zero ou usar `/stopsound` não encerra a reprodução no servidor e, portanto, não encerra o efeito.

Quando a faixa termina, o disco é removido, o toca-discos é quebrado ou seu chunk descarrega, as criaturas vinculadas desaparecem. Quem esteve no raio durante a música, ainda está conectado, elegível e na mesma dimensão recebe **+200 de tensão** e os três avisos são considerados completos. Há **10 segundos de tolerância** antes de uma possível caçada, que ainda exige escuridão e um local seguro para surgir. A tensão não necessariamente fica limitada a 150: esse número é o limiar da caçada. A mensagem de fim da música aparece acima da barra de itens.

Cada toca-discos tem seu próprio encontro e pode somar tensão ao parar. Se outro disco ainda tocar perto do jogador, a preparação continua pausada pela outra música. No Pacífico, Criativo ou Espectador não é invocada uma nova criatura para o jogador. O encontro funciona por sessão, sem carregar chunks à força ou preservar tensão depois de reiniciar o servidor. `/vigia cacada` e `/vigia aparicao` recusam forçar encontros enquanto o jogador estiver na área da música. `/vigia parar` ainda encerra a sessão, mas a música pode atrair outra criatura enquanto continuar tocando.

Teste num campo aberto, com dificuldade Normal e modo Sobrevivência:

```mcfunction
/give @s ovigia:microfone
/give @s ovigia:disco_sp
/give @s minecraft:jukebox
```

Coloque o toca-discos e insira o disco. Confirme som, aproximação sem ataques, reação ao olhar/golpes e ausência de caçadas durante a música. Retire o disco e confira desaparecimento e `/vigia status`. Repita quebrando o aparelho, deixando a faixa terminar, usando dois toca-discos, com dois jogadores e com uma caçada já em andamento. Teste o dano/desgaste do microfone, receitas e renderização na mão. **A reprodução, a navegação e esses comportamentos ainda não foram testados numa partida interativa.**

## Totens — versão 1.3.0

Totens em forma de **cruz invertida** surgem na superfície de chunks novos do Mundo Superior. São estruturas pequenas geradas pelo sistema de features: uma tentativa a cada 32 chunks em média, antes das restrições de terreno. Precisam de chão sólido e espaço livre, não aparecem sobre água, folhas ou troncos e não substituem blocos existentes. Áreas já geradas não recebem totens retroativamente. Por serem features, não são localizáveis com `/locate structure`.

São 6 blocos de **pedra-negra polida** e 1 **Bloco de Merda**, com cinco blocos de altura. Frente da cruz, de cima para baixo (`P` = pedra-negra polida; `M` = Bloco de Merda):

```text
 P
 P
 P
PMP
 P
```

O Bloco de Merda fica no cruzamento, no segundo nível acima do chão. A cruz pode estar alinhada ao eixo X ou Z. Totens montados manualmente com esse mesmo formato também funcionam; quebrar qualquer bloco obrigatório desativa o padrão. Um Bloco de Merda isolado não provoca eventos.

Ao chegar a até **4 blocos do centro do bloco M**, em Sobrevivência/Aventura e fora do Pacífico, MIGUEL.EXE aparece a 8–12 blocos do jogador por até 5 segundos, com o aviso na tela. Encará-lo ou chegar muito perto ainda o faz desaparecer antes. Uma ativação bem-sucedida soma **60 pontos de tensão**, conta como um dos três avisos e encerra a tolerância/descanso da preparação. Funciona mesmo de dia ou com iluminação. As caçadas naturais ainda exigem escuridão e os três avisos; o totem não inicia um ataque imediatamente.

A verificação ocorre uma vez por segundo, somente em chunks carregados. Para reativar, o jogador precisa esperar **60 segundos** e se afastar mais de **7 blocos** do totem anterior. Ficar parado junto dele não gera aparições sem parar. O controle é individual por jogador e reinicia com a sessão. Se já houver uma criatura ativa, ela não é substituída; a ativação fica para depois. Se não houver um local seguro e visível para a aparição, a tentativa é repetida após 5 segundos, sem somar tensão até que a entidade possa surgir.

O novo bloco fica no Criativo em **Blocos de construção**. Receita: **9 Pedaços de Merda → 1 Bloco de Merda**, preenchendo a bancada. Um bloco pode ser convertido de volta em 9 pedaços. O bloco não é comestível; os pedaços continuam sendo. Ao quebrar o bloco, ele solta a si próprio, e uma pá acelera a mineração.

Teste rápido, em terreno plano e aberto, com comandos habilitados:

```mcfunction
/give @s ovigia:bloco_de_merda 8
/place feature ovigia:totem ~6 ~ ~
/difficulty normal
/gamemode survival
/vigia status
```

Aproxime-se do cruzamento e confira a aparição e o aumento da tensão com `/vigia status`. Se `/place feature` falhar, escolha chão na mesma altura dos seus pés e um espaço vazio de 3 blocos de largura por 5 de altura. Teste também ficar parado, afastar-se e retornar após um minuto, quebrar um braço da cruz e explorar chunks novos para verificar a geração natural. Ainda é necessário validar isso numa partida, inclusive o carregamento do datapack, frequência no terreno, aparência do bloco e multiplayer.

## Novo item — versão 1.2.0

**Pedaço de Merda** (`ovigia:pedaco_de_merda`): item comestível com a imagem fornecida, disponível na aba **Comidas e bebidas** do Criativo. Pode ser consumido mesmo com a fome cheia, recupera 1 ponto de fome (meio ícone) e aplica **Veneno I por 10 segundos, com 100% de chance** ao terminar de comer. A pilha comporta 64 unidades. O consumo segue as regras vanilla: no Sobrevivência gasta uma unidade; no Criativo a pilha é preservada. O veneno vanilla não mata sozinho.

Receita sem formato: **1 terra + 1 carne podre → 1 Pedaço de Merda**, na grade do inventário ou bancada. Coletar carne podre desbloqueia a receita no livro.

Para testar:

```mcfunction
/give @s ovigia:pedaco_de_merda 8
/gamemode survival
```

Segure o item e mantenha o botão de usar pressionado até terminar de comer. Confirme o consumo de uma unidade, o efeito de veneno por 10 segundos, a textura no inventário/na mão e a receita. Esses comportamentos ainda precisam ser conferidos em uma partida; não houve teste interativo nesta atualização.

Remova a versão anterior do mod antes de instalar `miguel-exe-1.14.0.jar`.

## Alterações da versão 1.1.0

Nome exibido: **MIGUEL.EXE**. Tanto as aparições quanto as caçadas mostram **MIGUEL ESTA AQUI** em vermelho e negrito no centro da tela da vítima por 3 segundos (incluindo entrada/saída). O PNG original é usado sem alteração, como um sprite estilo nextbot, não como uma malha humana 3D animada.

**Remova o JAR antigo de O Vigia da pasta `mods` antes de instalar esta versão.** O identificador interno `ovigia` e os comandos `/vigia` foram mantidos para compatibilidade; as duas versões não devem ser instaladas juntas.

## Como funciona

- Funciona em Sobrevivência e Aventura, no Mundo Superior, fora da dificuldade Pacífico.
- Há 60 segundos de tolerância após o jogador entrar ou uma sessão ser reiniciada.
- A tensão cresce à noite ou em locais sem visão do céu, desde que a iluminação de blocos nos pés do jogador seja no máximo 7. Tochas e outros abrigos iluminados reduzem a tensão em 4 pontos por segundo. Luz solar também interrompe a preparação quando há visão do céu.
- A cada segundo, o diretor registra o deslocamento e suaviza a direção recente. A tensão sobe 1 ponto parado, 2 em movimento e 3 ao correr em movimento. As aparições são posicionadas à frente da rota observada; as caçadas começam pelos lados ou por trás. Isso é uma heurística de movimento, não aprendizado de máquina.
- A primeira aparição exige 25 pontos; as seguintes exigem mais 35 pontos cada. São necessárias **três aparições e 150 pontos** para a caçada. O relógio da tensão pausa enquanto a criatura está presente.
- Aparições surgem a 14–22 blocos, ficam até 5 segundos e desaparecem após cerca de 0,4 segundo sob um olhar direto com linha de visão, quando o jogador chega a menos de 6 blocos ou quando recebem um golpe. Elas não atacam.
- Na caçada, MIGUEL.EXE surge a 10–16 blocos, tem 36 pontos de vida e dano base entre 12 e 22 conforme o nível de poder, sujeito às regras de dificuldade e armadura do Minecraft. Persegue usando a navegação normal, pode ser morto e desaparece após 30 segundos. Um som e 3 segundos de escuridão anunciam o ataque. A velocidade base atual varia de 0,54 a 0,74 conforme o nível de poder, mantendo o multiplicador de perseguição de 1,15.
- Após uma caçada encerrada ou a criatura ser derrotada, há 180 segundos de descanso. Iluminar o lugar impede a preparação de novas caçadas, mas **não cancela uma caçada já iniciada**.
- Cada jogador tem sua própria sessão e no máximo uma criatura ativa. Outros jogadores próximos também podem vê-la e ajudar no combate; as aparições não são privadas por cliente.
- A criatura desaparece se a vítima morrer, dormir, desconectar, trocar de dimensão, mudar para Criativo/Espectador, afastar-se mais de 96 blocos ou se a dificuldade mudar para Pacífico.
- Só são usados locais carregados, dentro da borda, com chão sólido, volume livre, sem fluidos e com linha de visão. Se não houver local apropriado, uma nova tentativa ocorre após 5 segundos. Não há carregamento forçado de chunks, teleporte através de paredes, destruição de blocos. Desde a versão 1.11.0, a morte em combate com participação do jogador pode entregar barras de Miguel.

As sessões ficam em memória e reiniciam ao sair/reiniciar o servidor. As criaturas são temporárias e não são salvas nos chunks, evitando caçadas órfãs. Use os comandos `/vigia` para criá-las; `/summon` está desabilitado para essa entidade, pois ela precisa de uma vítima vinculada. Não há arquivo de configuração nesta versão; os parâmetros estão explícitos em `EncounterProgress`, `EncounterDirector` e `WatcherEntity`.

## Compilar

É necessário um **JDK 21**, com `JAVA_HOME` apontando para ele, e internet na primeira compilação. O wrapper baixa o Gradle 8.8 automaticamente; não é necessário instalar Gradle separadamente.

Linux/macOS:

```sh
chmod +x gradlew
./gradlew clean build
```

Windows (PowerShell):

```powershell
.\gradlew.bat clean build
```

Resultado instalável: `build/libs/miguel-exe-1.14.0.jar`.

Versões fixadas: Minecraft 1.21.1, Yarn 1.21.1+build.3, Loader 0.16.5, Fabric API 0.102.1+1.21.1, Loom 1.7.4 e Gradle 8.8. A única dependência funcional além do Loader é Fabric API. O projeto não usa bibliotecas de animação, mixins ou APIs de outras versões.

## Testar

`./gradlew build` compila as fontes comuns e do cliente, executa as verificações de progressão e produz o JAR remapeado. `./gradlew logicTest` executa apenas as verificações automatizadas da máquina de progressão. `./gradlew runServer -PvalidateRealmData` valida o JSON da dimensão com o codec do Minecraft 1.21.1 durante a inicialização pelo Fabric. Em uma instalação nova, encerra na exigência da EULA sem abrir uma partida.

Para abrir uma instância de desenvolvimento: `./gradlew runClient`. Para servidor dedicado: `./gradlew runServer`; a configuração inicial e a aceitação da EULA do Minecraft ficam a cargo do responsável pelo servidor.

Em um mundo de teste com comandos habilitados:

```mcfunction
/difficulty normal
/gamemode survival
/time set midnight
/vigia aparicao
/vigia status
/vigia cacada
/vigia parar
```

Os comandos `/vigia` exigem permissão de operador nível 2 e um jogador como executor. `aparicao` e `cacada` ignoram o relógio e a iluminação para facilitar testes, mas ainda exigem modo elegível, dimensão correta e espaço livre. `parar` remove a criatura e reinicia a preparação; não desativa permanentemente o mod. `status` mostra tensão, aparições, descanso e fase atual. Cada comando forçado substitui o encontro anterior daquele jogador.

Roteiro de validação dentro do jogo:

1. Use um campo aberto à noite. Force uma aparição, verifique o PNG com transparência, o título MIGUEL ESTA AQUI, som e desaparecimento ao encarar e ao se aproximar.
2. Force uma caçada. Verifique perseguição, colisões, ataque, escudo/armadura, morte da criatura e limite de 30 segundos. Repita em terreno com árvores e construções para avaliar a navegação.
3. Reinicie com `/vigia parar`, espere a tolerância e caminhe no escuro. Acompanhe `/vigia status` até as três aparições e a caçada natural. Compare parado, andando e correndo.
4. Durante a preparação, ilumine o local e confira a queda da tensão. Confira ausência de caçadas no Pacífico e de novos eventos automáticos no Criativo/Espectador. Sustos e alucinações podem ocorrer no Pacífico.
5. Teste morte, sono, troca de dimensão, saída e retorno, reinício do servidor e descarga de chunks durante encontros.
6. Em servidor dedicado com dois clientes, confirme encontros independentes, visibilidade compartilhada e encerramento correto quando a vítima sair.

Verificações realizadas nesta entrega: compilação com JDK 21, geração do JAR remapeado, 42 verificações de lógica (progressão, sujeira, sequência de entrada, sanidade, frases e limites de agressividade) aprovadas, inspeção dos metadados/JSONs/textura e do bytecode Java 21 no JAR. Na versão 1.10.0, o servidor dedicado de desenvolvimento carregou Minecraft 1.21.1, Loader 0.16.5, Fabric API e MIGUEL.EXE, incluindo os registros de itens, som, bloco e geração de totens, e encerrou na exigência de aceitação da EULA, sem iniciar um mundo. Os arquivos de modelo, textura, receita, avanço, som e jukebox_song foram conferidos dentro do JAR. Os áudios OGG foram verificados como Vorbis mono 44,1 kHz; o áudio de sanidade zero preserva a duração do arquivo fornecido. A persistência foi validada por gravação/leitura de NBT comprimido, incluindo a cura e isolamento por jogador. O JSON da dimensão foi validado com os registros vanilla e o codec real de DimensionOptions do Minecraft 1.21.1. O teleporte, a geração dentro de uma partida, a reprodução e os efeitos visuais ainda não foram testados no jogo. Essa checagem não valida uma partida ou conexões multiplayer.

A compilação e os testes de lógica não substituem essas verificações visuais, sonoras, de navegação e multiplayer. Não foi realizada uma sessão de jogo interativa nesta entrega. O Loom/Gradle emite aviso de recursos depreciados para o Gradle 9; use o Gradle 8.8 fixado no wrapper.

## Organização e recursos

- `src/main/java`: registro da entidade, diretor de encontros, progressão e IA.
- `src/client/java`: renderizador exclusivo do cliente; desenha o PNG sobre um plano vertical que acompanha a direção da câmera.
- `src/main/resources`: metadados, nome MIGUEL.EXE, mensagem de chegada e PNG fornecido de 1332×750 pixels. A textura antiga foi preservada como recurso legado não utilizado.
- `scripts/create_texture.py`: gerador da textura antiga de O Vigia, preservado como histórico; não gera nem modifica o PNG atual e não é necessário para compilar.
- `src/test/java`: verificações de tolerância, avisos obrigatórios, luz, movimento e descanso.

O item adicionado tem modelo JSON `item/generated`, textura própria, receita sem formato e avanço de desbloqueio do livro de receitas. Os diretórios de dados usam `recipe` e `advancement` no singular, como exigido pelo Minecraft 1.21.1. A versão 1.3.0 também inclui um bloco, receitas de compactação/descompactação, loot table, tag de mineração com pá e geração de totens. A entidade usa um plano em código e sons já presentes no Minecraft. O código e a textura procedural antiga estão sob a licença MIT incluída. As imagens e o áudio enviados pelo usuário e os recursos vanilla não estão abrangidos por essa licença e continuam pertencendo aos seus respectivos titulares.

## Documentação oficial consultada

- [Ambiente de desenvolvimento para 1.21.1 — Java 21](https://github.com/FabricMC/fabric-docs/blob/main/versions/1.21.1/develop/getting-started/setting-up-a-development-environment.md)
- [Yarn 1.21.1+build.3 — HostileEntity](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/entity/mob/HostileEntity.html)
- [Yarn 1.21.1+build.3 — MobEntityRenderer](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/render/entity/MobEntityRenderer.html)
- [Fabric API 0.102.1+1.21.1 — ServerTickEvents](https://maven.fabricmc.net/docs/fabric-api-0.102.1+1.21.1/net/fabricmc/fabric/api/event/lifecycle/v1/ServerTickEvents.html)
- [Artefatos oficiais do Loom 1.7.4](https://maven.fabricmc.net/net/fabricmc/fabric-loom/1.7.4/)

APIs adicionais consultadas para esta atualização: [VertexConsumer 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/render/VertexConsumer.html) e [TitleS2CPacket 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/network/packet/s2c/play/TitleS2CPacket.html).

API do alimento: [FoodComponent.Builder — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/component/type/FoodComponent.Builder.html).

Geração: [BiomeModifications do Fabric API 0.102.1](https://maven.fabricmc.net/docs/fabric-api-0.102.1+1.21.1/net/fabricmc/fabric/api/biome/v1/BiomeModifications.html) e [Feature do Yarn 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/world/gen/feature/Feature.html).

APIs da música: [Item.Settings.jukeboxPlayable — 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/item/Item.Settings.html) e [JukeboxBlockEntity — 1.21.1](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/block/entity/JukeboxBlockEntity.html).

API dos visuais dimensionais: [DimensionRenderingRegistry — Fabric API 0.102.1+1.21.1](https://maven.fabricmc.net/docs/fabric-api-0.102.1+1.21.1/net/fabricmc/fabric/api/client/rendering/v1/DimensionRenderingRegistry.html).

O efeito de tela utiliza `HudRenderCallback`, `ClientPlayNetworking` e `PayloadTypeRegistry` da distribuição oficial Fabric API 0.102.1+1.21.1; os contratos também foram consultados nos sources dessa versão.

Áudio local da entrada: [PositionedSoundInstance — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/sound/PositionedSoundInstance.html).

Pós-processamento: [PostEffectProcessor — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/gl/PostEffectProcessor.html).

Persistência: [PersistentState — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/world/PersistentState.html).

Agressividade: [MeleeAttackGoal — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/entity/ai/goal/MeleeAttackGoal.html).

Carregamento antecipado do grito: [Sound — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/sound/Sound.html). Os campos `preload` e `stream` também foram conferidos no carregador de sons de 1.21.1.

Equipamentos: [ArmorMaterial — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/item/ArmorMaterial.html). O contrato de `ArmorRenderer` foi conferido nos sources oficiais do Fabric API 0.102.1+1.21.1. Receitas, loot e geração usam os formatos dos recursos vanilla distribuídos com Minecraft 1.21.1.

Flores dimensionais: [WorldRenderEvents — Fabric API 0.102.1+1.21.1](https://maven.fabricmc.net/docs/fabric-api-0.102.1+1.21.1/net/fabricmc/fabric/api/client/rendering/v1/WorldRenderEvents.html) e [FlowerPotBlock — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/block/FlowerPotBlock.html).

Atlas: [SingleAtlasSource — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/client/texture/atlas/SingleAtlasSource.html); estrutura também conferida em `assets/minecraft/atlases/blocks.json` da distribuição vanilla 1.21.1.

Disparo por dano: [LivingEntity — Yarn 1.21.1+build.3](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/entity/LivingEntity.html).
