package server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Server {
    static void main() {

        int port = 6767;
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (
                ServerSocket serverSocket = new ServerSocket(port);
                Socket socket = serverSocket.accept();
                BufferedReader streamRdr = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter streamWtr = new PrintWriter(socket.getOutputStream(), true);
                ) {

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
