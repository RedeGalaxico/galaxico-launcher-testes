using System;
using System.IO;

namespace Galaxico.Launcher
{
    static class Recursos
    {
        sealed class Parte
        {
            internal readonly string Id, Sha;
            internal readonly long Bytes;
            internal Parte(string id, string sha, long bytes) { Id = id; Sha = sha; Bytes = bytes; }
            internal bool Ok(string path)
            {
                return File.Exists(path) && (File.GetAttributes(path) & FileAttributes.ReparsePoint)==0
                    && new FileInfo(path).Length == Bytes && Hash.Sha512(path) == Sha;
            }
        }

        static readonly Parte[] Pilha = {
            new Parte("165a6e029fb01e3e08e54611fb26ec4d1cab3094", "a359413e3bab3e0510a05d226489993e9694cc16e54e51dc9ef4a06a7b8ffc3bf9fc4f8904b8b058d4f9978e48413e60082e35869de0c20cbe8fe77bca070ef5", 56504962),
            new Parte("ee256a30199f608286f48080dc4d1ff687e5683c", "4e6718ebe87db5d4075c1cd139e458f98ff17975bc3b7b98f429a731104d590bd1fa25d94c1499ed8444995443d456064fcaf2977864611e14f943e9fe958cde", 49069070),
            new Parte("c29089e7425d09280323bf1ea02d271aa0849300", "57b3c1136eb8d94a2d75bcf7ea8bab72616fe7310465616688b3a4e7d0b380aa5a5cc34f3f5ec3c0a6c61f065fe0f073d534e716312afc07bc0e341769e1bbf5", 55313853),
            new Parte("55cd359d246148ddf6ed2fb5bde7ad337ebe2874", "82ac8b6cbd216a79dbfa385d6edba2f909773e49de6f19c4b768c651f3cc0a515f1be86ff650267c7a85e97729ab77c13ee7ed75087a24d71eaa1f2c00807bab", 54574685),
            new Parte("12ff4696f5b2085ec3e62f246bb2799e9a6d40a1", "7422e25be73633b775d966d6bbd1cb12abe568342400a95f9e9c8514a967c15ffdb61b9a4c6be833fe8d2bb997cffc554df6fea497549c1593407ecc1c008e57", 54230954),
            new Parte("dd0d81fec0ec1702b55284ee31fad3f99610e8ef", "e29cf57af7842a8701f85c85db8d21f7cbfe8cddec5182e5231e80a30e1a3e0b96668786a5d1ce194f54165a24df06d7815b1e7333eeb9a459805c36495a3137", 53078660),
            new Parte("fb7430cdb55d03047f748a5567eea60fc33b9c7e", "d0f53ab85221ec9727389317d576d5babf580044a58e24b52cd5f9d2d0d0a4f2d29133f836e0960dd247d6d87ff38e1bee287de0514c02865d8f01a8e540101a", 48395994),
            new Parte("5b3c15aae8e56b6345a07ef34ac91043a69c253b", "395f423eefb4e44a9f1f58166b55a5c554e428469bd71c9166a98a38bcbee51944a356c9db14d1baa560d41be0cf25e7dfa39ae68cbfd0f61b22061c07c0ef28", 42134307),
        };

        static string CopiaLocal(string jogo, Parte parte)
        {
            string cf = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
                @"curseforge\minecraft\Instances\Galáxico Testes");
            foreach (string raiz in new [] { jogo, cf })
            {
                string pasta = Path.Combine(raiz, "downloads");
                if (!Directory.Exists(pasta) || (File.GetAttributes(pasta) & FileAttributes.ReparsePoint)!=0) continue;
                foreach (string sub in Directory.GetDirectories(pasta))
                {
                    if ((File.GetAttributes(sub) & FileAttributes.ReparsePoint)!=0) continue;
                    string local = Path.Combine(sub, parte.Id);
                    if (parte.Ok(local)) return local;
                }
            }
            return null;
        }

        internal static void Preparar(string jogo, bool offline, Action<string> log, Action<string,double> etapa)
        {
            try
            {
                string dir = Path.Combine(jogo, "launcher", "packs");
                Directory.CreateDirectory(dir);
                int baixadas = 0, copiadas = 0;
                for (int i=0; i<Pilha.Length; ++i)
                {
                    Parte parte = Pilha[i];
                    string zip = Path.Combine(dir, parte.Id+".zip");
                    string label = "Texturas de testes "+(i+1)+"/"+Pilha.Length;
                    etapa(label, (double)i/Pilha.Length);
                    if (parte.Ok(zip)) continue;
                    string origem = CopiaLocal(jogo, parte);
                    if (origem == null)
                    {
                        if (offline) throw new IOException("Pilha local incompleta");
                        origem = "https://packs-teste.redegalaxico.com.br/packs-teste/"+parte.Id+".zip";
                        ++baixadas;
                    }
                    else ++copiadas;
                    Rede.BaixarUmaVez(origem, zip, parte.Sha,
                        lidos => etapa(label, (i+(double)lidos/parte.Bytes)/Pilha.Length));
                }
                log("Texturas de testes verificadas. Total "+Pilha.Length+", reaproveitadas do Minecraft "+copiadas+", baixadas "+baixadas+".");
            }
            catch (Exception ex) { log("Pré-carga indisponível. O servidor poderá oferecer os recursos ao entrar. "+ex.Message); }
        }
    }
}
