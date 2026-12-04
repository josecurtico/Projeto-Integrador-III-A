import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.KeyStore;
import java.util.*;

public class Servidor {

    private static final int PORTA = 5000;
    private static final String ARQUIVO = "dados.txt";
    private static final String KEYSTORE = "servidor.p12";
    private static final String SENHA = "senha123"; 

    public static void main(String[] args) throws Exception {
        Map<String, List<String>> dados = carregarDados();

        try (ServerSocket servidor = criarServidorSeguro()) {
            System.out.println("Servidor seguro (TLS) aguardando na porta " + PORTA);

            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());
                atender(cliente, dados);
            }
        }
    }

    // Cria o servidor com TLS usando o certificado do servidor.p12
    private static ServerSocket criarServidorSeguro() throws Exception {
        char[] senha = SENHA.toCharArray();

        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(KEYSTORE)) {
            ks.load(fis, senha);
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, senha);

        SSLContext contexto = SSLContext.getInstance("TLS");
        contexto.init(kmf.getKeyManagers(), null, null);

        SSLServerSocket servidor =
                (SSLServerSocket) contexto.getServerSocketFactory().createServerSocket(PORTA);
        servidor.setEnabledProtocols(new String[]{"TLSv1.2"}); // aceita apenas TLS 1.2
        return servidor;
    }

    // Le o arquivo dados.txt e organiza as informacoes por categoria
    private static Map<String, List<String>> carregarDados() throws IOException {
        Map<String, List<String>> dados = new HashMap<>();
        List<String> linhas = Files.readAllLines(Paths.get(ARQUIVO), StandardCharsets.UTF_8);

        for (String linha : linhas) {
            linha = linha.trim();
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue; 
            }
            String[] partes = linha.split("\\|", 2);
            if (partes.length < 2) {
                continue; 
            }
            String categoria = partes[0].trim().toUpperCase();
            String texto = partes[1].trim();

            if (!dados.containsKey(categoria)) {
                dados.put(categoria, new ArrayList<String>());
            }
            dados.get(categoria).add(texto);
        }
        return dados;
    }

    // Conversa com o cliente ate ele selecionar para sair da aplicaçao
    private static void atender(Socket cliente, Map<String, List<String>> dados) {
        try (BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter saida = new PrintWriter(
                     new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String comando;
            while ((comando = entrada.readLine()) != null) {
                comando = comando.trim().toUpperCase();

                if (comando.equals("SAIR")) {
                    saida.println("Ate logo!");
                    saida.println("FIM");
                    break;
                }

                List<String> resposta = dados.get(comando);
                if (resposta == null) {
                    saida.println("Comando invalido.");
                } else {
                    for (String linha : resposta) {
                        saida.println(linha);
                    }
                }
                saida.println("FIM");
            }
        } catch (IOException e) {
            System.out.println("Erro na comunicacao: " + e.getMessage());
        }
        System.out.println("Cliente desconectado.");
    }
}