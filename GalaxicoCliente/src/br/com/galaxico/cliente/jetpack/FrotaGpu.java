package br.com.galaxico.cliente.jetpack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.feature.*;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.*;
import org.joml.Matrix4f;

/** Cache dos vértices completos, inclusive normais, UV, pintura e luz. Somente a camada opaca. */
public final class FrotaGpu implements SubmitNodeCollector.CustomGeometryRenderer {
    @FunctionalInterface interface Emissor {
        void emitir(Matrix4f pose,VertexConsumer out,int inicio,int fim);
    }
    private static final long LIMITE=192L<<20, POR_QUADRO=12L<<20;
    private static final Map<Chave,Entrada> cache=new HashMap<>();
    private static final ArrayList<GpuBuffer> pendentes=new ArrayList<>();
    private static long usados,quadro,subidos,acertos,envios,desenhos;
    private static boolean desativado=Boolean.getBoolean("galaxico.testes.gpuOriginal");
    private static boolean compatibilidade;
    private record Chave(Object casco,Object modelo,boolean pintura){}
    private final Chave chave;
    private final int[] ativos,pecas;
    private final int[][] tinta,luz;
    private final Matrix4f[] ossos;
    private final boolean vaga;
    private final Emissor emissor;

    FrotaGpu(Object casco,Object modelo,boolean pintura,int[] ativos,int[] pecas,int[][] tinta,
             Matrix4f[] ossos,int[][] luz,boolean vaga,Emissor emissor){
        this.chave=new Chave(casco,modelo,pintura);this.ativos=ativos;this.pecas=pecas;
        this.tinta=tinta;this.ossos=ossos;this.luz=luz;this.vaga=vaga;this.emissor=emissor;
    }
    @Override public void render(PoseStack.Pose pose,VertexConsumer out){
        emissor.emitir(pose.pose(),out,0,ativos.length);
    }
    private boolean movel(int indice){
        int b=ativos[indice];
        return vaga?(b==17||b==28||b==43||b>=60):(b==6||b==10);
    }
    private static final class Entrada {
        final Matrix4f pose=new Matrix4f();
        final Matrix4f[] matrizes;
        final int[][] luz,cores;
        final int[] pecas;
        final RenderType tipo;
        final List<Parte> partes=new ArrayList<>();
        long visto;
        int repeticoes;
        boolean pronto;
        Entrada(FrotaGpu f,Matrix4f p,RenderType tipo){
            this.tipo=tipo;
            matrizes=new Matrix4f[f.ativos.length];
            luz=new int[f.ativos.length][];
            cores=new int[f.tinta.length][];
            pecas=f.pecas.clone();
            atualizar(f,p);
        }
        void atualizar(FrotaGpu f,Matrix4f p){
            visto=quadro;repeticoes=0;
            pose.set(p);
            System.arraycopy(f.pecas,0,pecas,0,pecas.length);
            for(int i=0;i<cores.length;i++)cores[i]=f.tinta[i].clone();
            for(int i=0;i<matrizes.length;i++)if(!f.movel(i)){
                int b=f.ativos[i];
                if(matrizes[i]==null)matrizes[i]=new Matrix4f();
                matrizes[i].set(f.ossos[b]);
                luz[i]=f.luz[b];
            }
        }
        boolean igual(FrotaGpu f,Matrix4f p){
            if(!pose.equals(p)||!Arrays.equals(pecas,f.pecas)||!Arrays.deepEquals(cores,f.tinta))return false;
            for(int i=0;i<matrizes.length;i++)if(matrizes[i]!=null){
                int b=f.ativos[i];
                if(!matrizes[i].equals(f.ossos[b])||!Arrays.equals(luz[i],f.luz[b]))return false;
            }
            return true;
        }
        void liberar(){
            for(Parte p:partes)if(p.gpu!=null){usados-=p.gpu.size();pendentes.add(p.gpu);}
            partes.clear();pronto=false;
        }
    }
    private record Parte(int ini,int fim,GpuBuffer gpu,int indices){}
    private record Comando(PreparedRenderType tipo,Parte parte,StagedVertexBuffer.Draw dinamico){}
    public static final class Lote {
        private final ArrayList<Comando> comandos=new ArrayList<>();
        public void desenhar(FeatureFrameContext ctx,OitStage oit,RenderPass pass){
            for(var cmd:comandos){
                var p=cmd.parte;
                StagedVertexBuffer.ExecuteInfo info;
                if(p==null)info=ctx.stagedVertexBuffer().getExecuteInfo(cmd.dinamico);
                else {
                    var auto=RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                    info=new StagedVertexBuffer.ExecuteInfo(p.gpu,null,auto.type(),0,0,p.indices,PrimitiveTopology.QUADS);
                    desenhos++;
                }
                if(info==null)continue;
                if(oit==null)cmd.tipo.drawFromBuffer(info,pass);
                else cmd.tipo.drawFromBufferOit(info,oit,pass);
            }
        }
    }
    private static boolean shaders(){
        if(!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("iris"))return false;
        try{
            Class<?> api=Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return (boolean)api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null));
        }catch(ReflectiveOperationException|LinkageError e){return true;}
    }
    public static void quadro(){
        quadro++;subidos=0;
        if(quadro==1||quadro%60==0)compatibilidade=shaders();
        if(quadro%60==0){
            cache.values().removeIf(e->{if(quadro-e.visto<120)return false;e.liberar();return true;});
            devolver();
        }
        if(quadro%600==0&&!cache.isEmpty())registro();
    }
    public static void registro(){
        System.out.println("[GX_GPU] alocados="+usados+" envios="+envios+" reusos="+acertos+
            " desenhos="+desenhos+" entradas="+cache.size()+" original="+(desativado||compatibilidade));
    }
    public static void devolver(){
        if(pendentes.isEmpty())return;
        var antigos=List.copyOf(pendentes);pendentes.clear();
        RenderSystem.queueFencedTask(()->antigos.forEach(GpuBuffer::close));
    }
    public static void limpar(){
        cache.values().forEach(Entrada::liberar);cache.clear();devolver();
    }
    private boolean montar(Entrada e,Matrix4f pose,RenderType tipo){
        if(subidos>=POR_QUADRO || usados>=LIMITE)return false;
        try(var arena=new ByteBufferBuilder(65536)){
            for(int ini=0;ini<ativos.length;){
                int fim=ini+1;
                boolean animado=movel(ini);
                while(fim<ativos.length&&movel(fim)==animado)fim++;
                if(animado)e.partes.add(new Parte(ini,fim,null,0));
                else {
                    var escritor=new BufferBuilder(arena,PrimitiveTopology.QUADS,tipo.format());
                    emissor.emitir(pose,escritor,ini,fim);
                    try(var mesh=escritor.build()){
                        if(mesh!=null){
                            int n=mesh.vertexBuffer().remaining();
                            if(n+usados>LIMITE){e.liberar();return false;}
                            var gpu=RenderSystem.getDevice().createBuffer(()->"Galaxico Testes / casco",GpuBuffer.USAGE_VERTEX,mesh.vertexBuffer());
                            e.partes.add(new Parte(ini,fim,gpu,mesh.drawState().indexCount()));
                            usados+=n;subidos+=n;envios++;
                        }
                    }
                }
                ini=fim;
            }
            return e.pronto=true;
        }catch(RuntimeException ex){
            e.liberar();desativado=true;
            System.err.println("[GX_GPU] Usando o caminho original. "+ex);
            return false;
        }
    }
    private Entrada obter(Matrix4f pose,RenderType tipo){
        Entrada e=cache.get(chave);
        if(e==null||e.tipo!=tipo){
            if(e!=null)e.liberar();
            cache.put(chave,new Entrada(this,pose,tipo));
            return null;
        }
        e.visto=quadro;
        if(!e.igual(this,pose)){
            e.liberar();e.atualizar(this,pose);return null;
        }
        if(e.pronto){acertos++;return e;}
        if(++e.repeticoes<3||!montar(e,pose,tipo))return null;
        return e;
    }
    public static Lote preparar(FeatureFrameContext ctx,List<?> lista){
        if(desativado||compatibilidade||lista.isEmpty()||!RenderSystem.isOnRenderThread())return null;
        for(Object obj:lista){
            if(!(obj instanceof CustomFeatureRenderer.Submit s)||!(s.customGeometryRenderer() instanceof FrotaGpu)
                ||s.renderType().primitiveTopology()!=PrimitiveTopology.QUADS||s.renderType().sortOnUpload())return null;
        }
        Lote lote=new Lote();
        var buffer=ctx.stagedVertexBuffer();
        for(Object obj:lista){
            var s=(CustomFeatureRenderer.Submit)obj;
            var f=(FrotaGpu)s.customGeometryRenderer();
            var tipo=s.renderType();var pose=s.pose().pose();
            var e=f.obter(pose,tipo);
            var preparado=tipo.prepare();
            if(e==null){
                var d=buffer.appendDraw(tipo.format(),tipo.primitiveTopology());
                f.render(s.pose(),buffer.getVertexBuilder(d));
                buffer.requestIndexCount(d);
                lote.comandos.add(new Comando(preparado,null,d));
            }else for(Parte p:e.partes){
                if(p.gpu!=null){
                    RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).requestIndexCount(p.indices);
                    lote.comandos.add(new Comando(preparado,p,null));
                }else{
                    var d=buffer.appendDraw(tipo.format(),tipo.primitiveTopology());
                    f.emissor.emitir(pose,buffer.getVertexBuilder(d),p.ini,p.fim);
                    buffer.requestIndexCount(d);
                    lote.comandos.add(new Comando(preparado,null,d));
                }
            }
        }
        return lote;
    }
}
