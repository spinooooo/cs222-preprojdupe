package server;

import java.io.IOException;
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
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server initialized");

            while (running) {
                Socket client = serverSocket.accept();
                pool.execute(new ClientHandler(client));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
