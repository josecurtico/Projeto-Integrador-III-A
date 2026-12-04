import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "localhost";
    private static final int PORTA = 5000;
    private static final String TRUSTSTORE = "cliente-truststore.p12";
    private static final String SENHA = "senha123"; 

    public static void main(String[] args) {
        try (Socket socket = criarConexaoSegura();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter saida = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in)) {

            boolean continuar = true;
            while (continuar) {
                mostrarMenu();
                String opcao = teclado.nextLine().trim();
                String comando = traduzirOpcao(opcao);

                if (comando == null) {
                    System.out.println("Opcao invalida.\n");
                    continue;
                }

                saida.println(comando); // envia o pedido ao servidor

                // le a resposta ate chegar a linha "FIM"
                String linha;
                while ((linha = entrada.readLine()) != null && !linha.equals("FIM")) {
                    System.out.println(linha);
                }
                System.out.println();

                if (linha == null) {
                    System.out.println("O servidor encerrou a conexao.");
                    continuar = false;
                }
                if (comando.equals("SAIR")) {
                    continuar = false;
                }
            }
        } catch (Exception e) {
            System.out.println("Nao foi possivel falar com o servidor: " + e.getMessage());
        }
    }

    // Conecta usando TLS e confia somente no certificado do cliente-truststore.p12
    private static Socket criarConexaoSegura() throws Exception {
        char[] senha = SENHA.toCharArray();

        KeyStore ts = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(TRUSTSTORE)) {
            ts.load(fis, senha);
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ts);

        SSLContext contexto = SSLContext.getInstance("TLS");
        contexto.init(null, tmf.getTrustManagers(), null);

        SSLSocket socket = (SSLSocket) contexto.getSocketFactory().createSocket(HOST, PORTA);
        socket.setEnabledProtocols(new String[]{"TLSv1.2"});

        // Verifica se o certificado apresentado pelo servidor corresponde ao endereco
        // usado pelo cliente na conexao (HOST)
        SSLParameters parametros = socket.getSSLParameters();
        parametros.setEndpointIdentificationAlgorithm("HTTPS");
        socket.setSSLParameters(parametros);

        socket.startHandshake(); // Inicia o handshake TLS (negociacao e validacao da conexao segura)
        return socket;
    }

    private static void mostrarMenu() {
        System.out.println("=== Consultorio Odontologico - Consulta de Informacoes ===");
        System.out.println("1 - Horarios de atendimento");
        System.out.println("2 - Procedimentos oferecidos");
        System.out.println("3 - Orientacoes");
        System.out.println("4 - Convenios e pagamento");
        System.out.println("5 - Endereco e contato");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opcao: ");
    }

    private static String traduzirOpcao(String opcao) {
        switch (opcao) {
            case "1": return "HORARIOS";
            case "2": return "PROCEDIMENTOS";
            case "3": return "ORIENTACOES";
            case "4": return "CONVENIOS";
            case "5": return "CONTATO";
            case "0": return "SAIR";
            default:  return null;
        }
    }
}