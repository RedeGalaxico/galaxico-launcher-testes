package br.com.galaxico.cliente;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

// Intervalo entre quadros de mundo. Sem alocação por quadro.
public final class Medicao {
    private static final long[] tempos=new long[65536];
    private static long inicio,ultimo;
    private static int n;
    static void iniciar(){
        inicio=System.nanoTime()+3_000_000_000L;
        ultimo=0;n=0;
        mensagem("Aquecimento de 3 s. Medindo 20 s em seguida. Mantenha a câmera fixa.");
    }
    static void parar(){inicio=0;}
    private static void mensagem(String texto){
        System.out.println("[GX_PERF] "+texto);
        var p=Minecraft.getInstance().player;
        if(p!=null)p.sendSystemMessage(Component.literal(texto));
    }
    public static void quadro(){
        if(inicio==0)return;
        long agora=System.nanoTime();
        if(agora<inicio)return;
        if(ultimo==0){inicio=ultimo=agora;return;}
        tempos[n++]=agora-ultimo;ultimo=agora;
        if(agora-inicio<20_000_000_000L && n<tempos.length)return;
        double fps=n*1e9/(agora-inicio);
        inicio=0;
        br.com.galaxico.cliente.jetpack.FrotaGpu.registro();
        Arrays.sort(tempos,0,n);
        int k=(n+99)/100;
        long total=0;
        for(int i=n-k;i<n;i++)total+=tempos[i];
        mensagem(String.format(Locale.ROOT,"%.1f FPS médios | 1%% low %.1f FPS | p99 %.1f ms | %d quadros",fps,k*1e9/total,tempos[n-k]/1e6,n));
    }
}
