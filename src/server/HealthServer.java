package server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HealthServer implements Runnable{
    private int port;
    private boolean running = true;
    private ExecutorService pool = Executors.newFixedThreadPool(10);

    public HealthServer (int port) {
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"))) {
            System.out.println("====================================");
            System.out.println("Server initialized on port: " + port);
            System.out.println("Server IP: " + InetAddress.getLocalHost().getHostAddress());
            System.out.println("Listening on all network interfaces (0.0.0.0)");
            System.out.println("====================================");

            while (running) {
                Socket client = serverSocket.accept();
                System.out.println("New client connected from: " + client.getInetAddress().getHostAddress());
                pool.execute(new ClientHandler(client));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
