# Galáxico Testes

[Baixar GalaxicoLauncherTestes.exe](https://github.com/RedeGalaxico/galaxico-launcher-testes/releases/latest/download/GalaxicoLauncherTestes.exe)

Canal experimental para Minecraft Java 26.3. O launcher instala e atualiza os oito mods pelo manifesto da última release deste repositório. O servidor de laboratório usa 127.0.0.1 na porta 25566 e só funciona no computador que hospeda o teste. Para outra máquina, adicione manualmente o servidor apropriado.

## Instalação

Abra o executável e escolha **Jogar testes**. Selecione **Galáxico Testes** no Minecraft Launcher ou no CurseForge. No Prism, a instância é GalaxicoTestes. Os launchers que usam uma versão própria recebem GalaxicoTestes-26.3. Outros launchers podem importar GalaxicoTestes.mrpack a cada atualização.

Os dados ficam em %APPDATA%/.galaxico-testes. O instalador tem pasta, atalhos e desinstalador próprios. A versão comum do Fabric Loader pode ser compartilhada com outros perfis. Para sincronizar só o Minecraft Launcher, use --somente-perfil.

## Publicação

O projeto do launcher deriva da revisão b612570 do launcher de produção. As fontes do mod de testes vêm de mods/GalaxicoClienteTestes na árvore de desenvolvimento. A cópia em GalaxicoCliente acompanha cada distribuição. Compile o mod com build.py e teste o launcher com python -m unittest e python publicar.py --local em uma pasta isolada.

Execute python publicar.py --preparar, revise o código, a cópia do mod e versao.json. Faça commit e push para main e confira o SHA remoto no repositório RedeGalaxico/galaxico-launcher-testes. Para uma entrega autorizada, execute python publicar.py --notas com as notas da versão. Se apenas o launcher mudar, aumente a versão em pacote.json e use a mesma revisão nova com --rev nas duas etapas. O publicador verifica a árvore, o JAR e o commit antes de criar a release.

## Pré-carga e medição na versão 1.4.0

Abra o launcher de testes antes de iniciar o Minecraft. A sincronização verifica as 16 partes pelo SHA-512 no diretório launcher/packs da instalação de testes. Procura arquivos idênticos no cache de downloads do perfil e do CurseForge antes de recorrer ao domínio de testes. A importação do mrpack por si só não executa essa preparação.

O mod 2.8.1-testes.2 carrega as partes na abertura do perfil dedicado. Use o perfil somente no ambiente de testes. O servidor oferece o carregamento normal se não receber a confirmação dos oito hashes ativos em ordem. A primeira abertura ainda precisa construir os atlas. As malhas de itens ficam em galaxico-cache/gxi-v1 no diretório do jogo e podem ser recriadas. Ao trocar a pilha, atualize juntos os hashes em Recursos.cs e Pilha.java e a lista do plugin de testes.

Operadores locais podem usar /gxperf vazio, /gxperf hangar 12, /gxperf hangar 36, /gxperf trajes, /gxperf fauna, /gxperf habitantes, /gxperf efeitos e /gxperf misto. As naves são réplicas visuais estacionadas. Cada cena começa no mesmo mirante. Para ver de perto, use /gxperf pista. Volte com /gxperf mirante. Use /gxperf medir para aquecer por três segundos e medir por vinte segundos. O resultado aparece no chat e no log do cliente. Termine com /gxperf sair.

## Cliente de testes 2.10.62-testes.2 · Mobs no Jade

- O Jade mostra o nome e a vida dos mobs e chefes de modelo próprio. Os nomes ficam em `assets/galaxico/mobs.tsv`, gerado do EcoMobs e do catálogo de chefes.
- Vida e armadura aparecem em número: o HUD do Galáxico deixa transparentes os corações do jogo.
- O plugin GalaxicoMinimapa desliga no servidor o radar de mobs e jogadores do Xaero's Minimap. O mapa, as cavernas e os pontos marcados continuam.

## Cliente de testes 2.10.62-testes.1 · Minimapa, Jade e dano visível

- O pacote passa a trazer o Xaero's Minimap 26.6.3 e o Jade 26.3.5, baixados do Modrinth. O launcher continua na 1.5.20.
- O Jade mostra o nome e o ícone dos veios, das bancadas e dos Marcos de Colônia (`cliente/jei/JadeGalaxico.java`). O modelo de cada bloco vem do pacote de texturas e o item vem do catálogo que o servidor envia ao JEI.
- Mobs de modelo próprio ficam vermelhos ao levar dano (`itens/Golpe.java`).
- Parte da 2.10.61 do canal oficial, com os endereços de testes.

## Cliente de testes 2.10.59-testes.3 · Mapa de missões e bancadas

- Mapa de missões dentro do mod: arrastar, aproximar, ver os planetas e abrir contratos, moradores e ajuda.
- As sete bancadas abrem na mesma moldura do mapa. O servidor continua conferindo materiais, missões e resultado.
- O visor 3D das bancadas usa a malha atual dos sabres, empunhaduras e cristais. Item sem peça de visor gira com o próprio modelo, sem arquivo extra (`itens/Vitrine.java`).
- Os cinco Marcos de Colônia aparecem na Bancada de Montagem, e os 12 materiais sem ícone voltam a mostrar a arte.
- Junta essas telas com os Marcos de Colônia da testes.2. O Terminal, o Hangar e o terminal do jetpack seguem na janela anterior.

## Cliente de testes 2.10.59-testes.2 · Tela dos Marcos de Colônia

- Tela própria para os Marcos de Colônia: lista, mapa de chunks, convites, área e soltar.
- Parede translúcida em volta do terreno, do fundo ao topo do mundo, visível só para quem é dono.

## Cliente de testes 2.10.59-testes.1 · Marcos de Colônia

- A 20ª parte dos pacotes traz os cinco Marcos de Colônia, usados para proteger terrenos por chunk. As regras ficam no plugin GalaxicoTerrenos.
- Launcher 1.5.20: a pré-carga verifica as 20 partes.

## Cliente de testes 2.10.58-testes.1 · Receitas no JEI

- O pacote passa a trazer o Just Enough Items 31.24.0.132 e o MezzConfig 0.7.6, que ele exige. Os dois são baixados do Modrinth, têm licença MIT e entram também no GalaxicoTestes.mrpack.
- O plugin GalaxicoReceitas envia ao JEI as bancadas, os ingredientes e a origem de cada item do servidor. Com o inventário aberto, R mostra como obter o item e U mostra onde ele é usado.
- O launcher continua na 1.5.19: a lista de mods vem do manifesto da release.
- As telas do JEI usam o visual dos inventários (`resources/resourcepacks/jei_galaxico`). Itens do servidor não aparecem em receitas do item comum que usam como base (`cliente/jei/mixin`).
- Editor de HUD: ocultar tudo e exibir tudo, ocultar no jogo ou só na edição, Espaço esconde e mostra o painel, prévia de todos os elementos e tamanho de cada bancada.
- Sabres: com shaders, a lâmina não some mais diante da água e o Eclipse mantém o miolo negro.
- Traz da 2.10.57 o botão que mostra ou esconde o caminho até o objetivo.

## Cliente de testes 2.10.53-testes.1 · Abastecer tudo e trilha em voo

- Traz os sabres da 2.10.52 para o canal de testes.
- A 19ª parte dos pacotes tem os botões "Tudo" dos painéis do jetpack e do hangar. O abastecimento e a trilha em voo mudam nos plugins do servidor.
- Launcher 1.5.19: a pré-carga verifica as 19 partes.

## Cliente de testes 2.10.48-testes.2 · Correções e desempenho

- As armaduras e naves não perdem mais o modelo quando os recursos são recarregados no meio do jogo. `ProgramaLocal` guardava o programa gráfico compilado, que o jogo destrói na recarga. Agora guarda só a receita.
- As nuvens não acompanham mais o balanço da câmera ao andar.
- Modo compatível: uma inicialização interrompida não desliga mais a aceleração. São necessárias duas seguidas, ou uma falha gráfica registrada.
- Armaduras: faces menores que um pixel não são desenhadas de longe, peças encantadas usam a malha guardada na placa de vídeo, a passada das luzes só existe com shaders e as partículas dos outros jogadores são refeitas em intervalos curtos. `-Dgalaxico.otimizacao.armadurasInteiras=true` volta ao desenho completo para comparação.
- Armaduras com shaders do Iris: a malha fica na placa de vídeo e um cálculo na própria placa a põe na pose do quadro (`armadura/MalhaPlaca.java`). O processador envia uma matriz por osso em vez de reescrever cada vértice. A sombra usa a malha sem as faces menores que um ponto do mapa de sombras. Se a placa não suportar, vale o emissor comum, que agora escreve em bloco pelo Sodium (`EmBloco`). `-Dgalaxico.otimizacao.semPlaca=true` desliga só este caminho. O log mostra [GX_PLACA].
- O Alto-Forno não derruba mais o jogo no primeiro quadro em que outro jogador aparece com a armadura.
- Launcher 1.5.17: a memória máxima padrão é 7 GB, com mínimo de 256 MB, e o jogador escolhe qualquer valor. A escolha fica em `memoria.mb` no `qualidade.properties` e vale para Minecraft Launcher, TLauncher e semelhantes, Prism, CurseForge e Modrinth App. O CurseForge e o Modrinth só aceitam a mudança fechados.

## Cliente de testes 2.10.48-testes.1 · Armaduras Tier 1

O canal passa a usar a base de produção 2.10.47 e o launcher 1.5.16, com os nomes, as pastas e o servidor próprios dos testes. Traz as três armaduras Tier 1 de cada um dos oito planetas com os modelos novos, no lugar das aparências 8, 9 e 10 que já existiam.

- Cada armadura tem peças móveis e partículas próprias, com comportamento de corrida, queda e pouso. O código fica em `GalaxicoCliente/src/br/com/galaxico/cliente/armadura/movel`.
- As texturas têm arte própria em 1024, 256 e 64 pixels. As versões menores ficam em `armadura-res` e entram nos ZIPs de qualidade por `tools/gerar_texturas.py`.
- A pilha tem 16 partes. As 15 primeiras são as da produção e a última, `2fa17a06…`, traz os ícones, os visores e a textura vestida das 24 armaduras para quem joga sem o mod.
- Partes já baixadas pelo Galáxico oficial em `%APPDATA%/.galaxico/launcher/packs` são reaproveitadas depois de conferidas.

A release publica os 18 ZIPs de qualidade. Passe `--texturas <pasta-dos-zips>` a `--local` e à publicação, como no canal oficial. Este canal continua somente para Windows.

## Cliente de testes 2.8.1-testes.3

O launcher 1.4.0 continua compatível. O mod usa os mesmos oito ZIPs e tenta compactar os atlas de itens e blocos quando o Minecraft escolhe o nível de mip zero. O processo muda somente a posição dos sprites. Preserva o conteúdo, as bordas, os frames animados e o nível de mip escolhido pelo jogo. Só aplica uma disposição com área menor. O log registra as dimensões originais e as novas em [GX_ATLAS].

A camada opaca das naves estacionadas sem piloto pode permanecer na memória da GPU. Antes de reutilizar os vértices, o cliente compara as matrizes, a montagem, a luz e as cores. O cache se adapta quando a posição da câmera muda. Trechos animados, vidro, emissivos e naves em voo continuam pelo processamento dinâmico. Há limite de 192 MiB para o cache e liberação dos buffers inativos. Com um pacote de shaders do Iris ativo o mod opta pelo renderizador original.

No fim de /gxperf medir, consulte [GX_GPU] no log. Os contadores são acumulados durante a sessão. Para isolar cada mudança em ensaios A/B é possível iniciar a JVM com -Dgalaxico.testes.gpuOriginal=true ou -Dgalaxico.testes.atlasOriginal=true. O perfil padrão dispensa esses parâmetros.

## Revisão 1 do pacote de testes 2.8.1-testes.3

O manifesto usa G1GC para reduzir as pausas de alocação na abertura do jogo. O limite continua em 9 GiB e o mod é o mesmo da primeira publicação. A troca do coletor vale para instalações que leem os argumentos Java do manifesto. O CurseForge recebe o limite de memória e mantém a própria configuração de Java.

## Cliente de testes 2.8.1-testes.4

A Doca 06 permite repetir a mesma cena retirando um componente de cada vez. Compare /gxperf misto com /gxperf misto semnaves, /gxperf misto semtrajes, /gxperf misto semfauna e /gxperf misto semefeitos. Use /gxperf medir depois de estabilizar a câmera. Para terminar, use /gxperf sair.

O cliente conserva os desenhos de outras entidades quando encontra as naves no mesmo grupo. Em materiais compatíveis, guarda a malha opaca no espaço do modelo, agrupa instâncias separadas e atualiza matrizes, cores e iluminação por quadro. Isso inclui trajes sem encantamento e naves estacionadas sem piloto. Vidro, emissão adicional e efeitos continuam nos passes originais. O desenho conserva as animações e as amostras de luz são compartilhadas só dentro do mesmo quadro. A oclusão de naves verifica uma seção sólida na frente de todo o casco. As texturas mantêm os mesmos oito ZIPs. O cliente guarda a largura selecionada para cada atlas e valida novamente o encaixe dos sprites.

[GX_INST] registra as malhas locais, reusos e agrupamentos. [GX_GPU] mede o cache por posição usado na compatibilidade. Os contadores são cumulativos e um dos caminhos pode registrar zero enquanto o outro está ativo. Os dois compartilham o limite de 192 MiB para geometria. Com shaders externos do Iris, o cliente mantém a renderização original. Para diagnóstico, use -Dgalaxico.testes.semInstancias=true para isolar o cache por posição, -Dgalaxico.testes.loteAntigo=true para simular a regra anterior de grupos ou -Dgalaxico.testes.semOclusao=true para desligar a verificação de parede.

## Cliente de testes 2.8.1-testes.5

Este cliente compartilha faces, formas e quadriláteros iguais durante a preparação dos modelos. As tabelas de comparação e os índices dos ZIPs são temporários. Cada consulta continua sujeita à validação de nomes e caminhos do Minecraft.

Os atlas de itens e blocos em mip zero buscam encaixes menores. Sprites estáticos de mesmo tamanho, bordas e conteúdo RGBA podem compartilhar as coordenadas. A comparação verifica todos os bytes antes de reutilizar uma região. Cada nome continua disponível. As animações ficam em regiões independentes. O índice espacial do Sodium usa uma entrada por região compartilhada.

A malha local usa 48 bytes por vértice. Posições, normais e coordenadas de textura preservam a precisão original. Os endereços das instâncias são constantes por malha. O cliente reutiliza os buffers de parâmetros dos equipamentos depois da confirmação de término pela GPU e guarda até 8 MiB disponíveis para os próximos quadros. A recarga de recursos invalida os buffers guardados.

Os logs [GX_RAM] e [GX_ATLAS] permitem conferir a carga. Para diagnóstico individual, os argumentos Java -Dgalaxico.testes.semIndice=true e -Dgalaxico.testes.semCompartilhar=true desligam o índice temporário de pacotes e o compartilhamento de modelos, respectivamente. -Dgalaxico.testes.atlasOriginal=true seleciona os atlas originais do Minecraft. O perfil padrão dispensa essas opções. A versão mantém os oito pacotes, o limite de heap e a resolução das texturas.

## 2.8.1-testes.6

O cliente envia os atlas em lotes, guarda cópias compactadas sem perdas e usa os PNGs originais de fontes até o envio à GPU. Variantes de itens dividem listas de faces e limites. Modelos grandes recuperam as coordenadas e os UVs completos antes da primeira exibição. O cache local em `galaxico-cache/faces-v1` guarda até 512 arquivos de 256 KiB, confere todos os bytes contra a geometria atual e pode ser reconstruído. Os materiais e as animações vêm da carga atual.

O pacote define 6 GiB de heap máximo. O consumo total do processo inclui memória nativa e recursos gráficos. O teto de RAM residente de 8 GiB usado na simulação pertence apenas ao laboratório. O CurseForge recebe o limite de heap e mantém seus demais argumentos Java. Em Windows, o mod seleciona o alocador do sistema para LWJGL antes da carga quando a propriedade ainda não foi definida. Os oito arquivos de texturas não mudaram.

## 2.8.1-testes.7 · Qualidade das naves

No Galáxico Testes 1.5.0, abra **Qualidade** antes de jogar. Selecione **Alta** (padrão), **Média** ou **Baixa** em **Naves**. Em **Agulha** e **Vaga-Lume**, deixe **Seguir Naves** para acompanhar a opção geral ou defina uma exceção para cada família. Clique em **Salvar** e inicie o Minecraft. Se já estava jogando, feche e reabra o jogo. Para voltar ao original, escolha Alta e deixe as duas famílias em Seguir Naves.

Média retira detalhes pequenos e combina faces. Baixa simplifica também a aparência e reduz ao menos 60% dos triângulos de cada variante em relação à Alta. Os cinco modelos da Agulha e os oito da Vaga-Lume têm os três níveis. A resolução das texturas é a mesma. As opções afetam apenas as naves que o mod desenha. A pilha de oito partes, as regras, o movimento e as colisões continuam a cargo do servidor. O mod sem preferências ou sem a malha leve usa a original.

A preferência fica em `%APPDATA%/.galaxico-testes/launcher/qualidade.properties`. A chave `naves` usa `alta`, `media` ou `baixa`. As exceções são `naves.agulha` e `naves.vagalume`. Omitir uma exceção faz a família herdar o valor geral. As categorias futuras terão chaves próprias. O arquivo não altera o perfil oficial.

## 2.8.1-testes.8 · Identidade das naves

Mantém o menu do launcher 1.5.0 e substitui as versões Média e Baixa das 13 variantes. Os grupos de rotação das turbinas, inclusive os rotores duplos, usam a geometria da Alta. Grades, núcleos e tomadas de ar da Agulha têm proteção adicional. A simplificação retira detalhes secundários inteiros, conserva os volumes estruturais e mantém na posição de origem todos os triângulos restantes, inclusive os UVs e canais de pintura. A Baixa continua com pelo menos 60% menos triângulos em cada nave completa. Reabra o Minecraft para aplicar a atualização.
