import java.io.*;
import java.net.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BerkeleyClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

    public static void main(String[] args) throws Exception {
        Socket socket = new Socket(HOST, PORT);
        InputStream input = socket.getInputStream();
        InputStreamReader isr = new InputStreamReader(input);
        BufferedReader br = new BufferedReader(isr);

        OutputStream output = socket.getOutputStream();
        PrintWriter pw = new PrintWriter(output, true);

        String comando = br.readLine();
        if (comando.equals("REQ_HORA")) {
            // Hora do servidor recebida como String
            String horaServidorStr = br.readLine();
            LocalDateTime horaServidor = LocalDateTime.parse(horaServidorStr, FORMATTER);
            LocalDateTime horaLocal = LocalDateTime.now();

            // Passo 2: calcula diferença
            double diferencaSegundos = Duration.between(horaServidor, horaLocal).toMillis() / 1000.0;
            System.out.println("Minha hora: " + horaLocal.format(FORMATTER));
            System.out.println("Hora servidor: " + horaServidor.format(FORMATTER));
            System.out.println("Diferença enviada: " + String.format("%.3f", diferencaSegundos) + " s");
            pw.println(diferencaSegundos);

            // Passo 5: recebe ajuste
            String ajusteStr = br.readLine();
            double ajusteSegundos = Double.parseDouble(ajusteStr);
            long nanos = (long) (ajusteSegundos * 1_000_000_000);
            LocalDateTime novaHora = horaLocal.plusNanos(nanos);

            System.out.println("Ajuste recebido: " + String.format("%.3f", ajusteSegundos) + " s");
            System.out.println("Nova hora simulada: " + novaHora.format(FORMATTER));
        }

        socket.close();
    }
}
