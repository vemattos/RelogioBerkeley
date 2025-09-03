import java.net.Socket;

public class ClienteInfo {
    Socket socket;
    double diferenca;

    ClienteInfo(Socket socket, double diferenca) {
        this.socket = socket;
        this.diferenca = diferenca;
    }
}