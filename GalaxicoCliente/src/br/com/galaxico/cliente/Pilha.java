package br.com.galaxico.cliente;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.*;

public final class Pilha {
    private static final String PREFIXO="galaxico_testes_";
    private static final List<String> HASH=List.of(
        "165a6e029fb01e3e08e54611fb26ec4d1cab3094",
        "ee256a30199f608286f48080dc4d1ff687e5683c",
        "c29089e7425d09280323bf1ea02d271aa0849300",
        "55cd359d246148ddf6ed2fb5bde7ad337ebe2874",
        "12ff4696f5b2085ec3e62f246bb2799e9a6d40a1",
        "dd0d81fec0ec1702b55284ee31fad3f99610e8ef",
        "fb7430cdb55d03047f748a5567eea60fc33b9c7e",
        "5b3c15aae8e56b6345a07ef34ac91043a69c253b"
    );
    static final byte[] assinatura=HexFormat.of().parseHex(String.join("",HASH));
    private static String nome(int i){return PREFIXO+"0"+(HASH.size()-1-i)+"_"+HASH.get(i);}

    public static void adicionar(Consumer<Pack> destino){
        var bases=new LinkedHashSet<Path>();
        bases.add(FabricLoader.getInstance().getGameDir());
        var app=System.getenv("APPDATA");
        if(app!=null)bases.add(Path.of(app,".galaxico-testes"));
        for(var base:bases){
            try{
                var dir=base.resolve("launcher/packs");
                var pilha=new ArrayList<Pack>();
                var digest=MessageDigest.getInstance("SHA-1");
                byte[] buf=new byte[131072];
                for(int i=0;i<HASH.size();i++){
                    var file=dir.resolve(HASH.get(i)+".zip");
                    if(!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))break;
                    try(var in=Files.newInputStream(file)){
                        for(int n;(n=in.read(buf))!=-1;)digest.update(buf,0,n);
                    }
                    if(!HexFormat.of().formatHex(digest.digest()).equals(HASH.get(i)))break;
                    var info=new PackLocationInfo(nome(i),Component.literal("Galáxico Testes "+(i+1)),PackSource.BUILT_IN,Optional.empty());
                    var pack=Pack.readMetaAndCreate(info,new FilePackResources.FileResourcesSupplier(file),
                        PackType.CLIENT_RESOURCES,new PackSelectionConfig(true,Pack.Position.TOP,true));
                    if(pack==null)break;
                    pilha.add(pack);
                }
                if(pilha.size()==HASH.size()){
                    // Os pacotes obrigatórios no topo entram em ordem inversa no Minecraft 26.3.
                    pilha.reversed().forEach(destino);
                    System.out.println("[GX_TESTES] Pilha local conferida "+pilha.size());
                    return;
                }
            }catch(Exception e){System.err.println("[GX_TESTES] Cache ignorado "+e);}
        }
    }
    static boolean ativa(Minecraft mc){
        var ids=mc.getResourceManager().listPacks().map(PackResources::packId).filter(id->id.startsWith(PREFIXO)).toList();
        if(ids.size()!=HASH.size())return false;
        for(int i=0;i<ids.size();i++)if(!nome(i).equals(ids.get(i)))return false;
        return true;
    }
}
