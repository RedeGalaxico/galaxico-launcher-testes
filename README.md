# Galáxico Testes

[Baixar GalaxicoLauncherTestes.exe](https://github.com/RedeGalaxico/galaxico-launcher-testes/releases/latest/download/GalaxicoLauncherTestes.exe)

Canal experimental para Minecraft Java 26.3. O launcher instala e atualiza os quatro mods pelo manifesto da última release deste repositório. O servidor de laboratório usa 127.0.0.1 na porta 25566 e só funciona no computador que hospeda o teste. Para outra máquina, adicione manualmente o servidor apropriado.

## Instalação

Abra o executável e escolha **Jogar testes**. Selecione **Galáxico Testes** no Minecraft Launcher ou no CurseForge. No Prism, a instância é GalaxicoTestes. Os launchers que usam uma versão própria recebem GalaxicoTestes-26.3. Outros launchers podem importar GalaxicoTestes.mrpack a cada atualização.

Os dados ficam em %APPDATA%/.galaxico-testes. O instalador tem pasta, atalhos e desinstalador próprios. A versão comum do Fabric Loader pode ser compartilhada com outros perfis. Para sincronizar só o Minecraft Launcher, use --somente-perfil.

## Publicação

O projeto do launcher deriva da revisão b612570 do launcher de produção. As fontes do mod de testes vêm de mods/GalaxicoClienteTestes na árvore de desenvolvimento. A cópia em GalaxicoCliente acompanha cada distribuição. Compile o mod com build.py e teste o launcher com python -m unittest e python publicar.py --local em uma pasta isolada.

Execute python publicar.py --preparar, revise o código, a cópia do mod e versao.json. Faça commit e push para main e confira o SHA remoto no repositório RedeGalaxico/galaxico-launcher-testes. Para uma entrega autorizada, execute python publicar.py --notas com as notas da versão. Se apenas o launcher mudar, aumente a versão em pacote.json e use a mesma revisão nova com --rev nas duas etapas. O publicador verifica a árvore, o JAR e o commit antes de criar a release.
