package server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerMain {
    public static void main(String[] args) {

        int port = 6767;
        try {

            HealthServer healthServer = new HealthServer(port);

            Thread serverThread = new Thread(healthServer);
            serverThread.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
