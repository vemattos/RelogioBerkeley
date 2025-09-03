import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BerkeleyServer {
    private static final int PORT = 5000;
    private static final int TIMEOUT_MS = 10000;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

    public static void main(String[] args) throws Exception {
        ServerSocket servidor = new ServerSocket(PORT);
        servidor.setSoTimeout(TIMEOUT_MS);

        System.out.println("Servidor aguardando conexões...");
        List<ClienteInfo> clientes = new ArrayList<>();

        // Hora do servidor
        LocalDateTime horaServidor = LocalDateTime.now();
        System.out.println("Hora servidor: " + horaServidor.format(FORMATTER));

        while (true) {
            try {
                Socket clienteSocket = servidor.accept();
                System.out.println("Cliente conectado");

                InputStream input = clienteSocket.getInputStream();
                InputStreamReader isr = new InputStreamReader(input);
                BufferedReader br = new BufferedReader(isr);

                OutputStream output = clienteSocket.getOutputStream();
                PrintWriter pw = new PrintWriter(output, true);

                // Passo 1: envia hora do servidor como String
                pw.println("REQ_HORA");
                pw.println(horaServidor.format(FORMATTER));

                // Passo 2: recebe diferença do cliente
                double diferenca = Double.parseDouble(br.readLine());
                clientes.add(new ClienteInfo(clienteSocket, diferenca));

            } catch (SocketTimeoutException e) {
                System.out.println("Tempo limite atingido, calculando média...");
                break;
            }
        }

        // Passo 3: calcula média
        double soma = 0.0;
        for (ClienteInfo cliente : clientes) {
            soma += cliente.diferenca;
        }
        double media = soma / (clientes.size() + 1);
        System.out.println("Média calculada: " + String.format("%.3f", media) + " s");

        long nanosServidor = (long) (media * 1_000_000_000);
        LocalDateTime novaHoraServidor = horaServidor.plusNanos(nanosServidor);
        System.out.println("Nova hora simulada do servidor: " + novaHoraServidor.format(FORMATTER));

        // Passo 4: envia ajuste para cada cliente
        for (ClienteInfo c : clientes) {
            double ajuste = media - c.diferenca;
            PrintWriter pw = new PrintWriter(c.socket.getOutputStream(), true);
            pw.println(ajuste);
            c.socket.close();
        }

        servidor.close();
    }
}