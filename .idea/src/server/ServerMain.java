package server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerMain {
    static void main() {

        int port = 6767;
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try {

            HealthServer healthServer = new HealthServer(port);
            healthServer.run();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
