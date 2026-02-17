package client.connection;

import java.io.*;
import java.net.Socket;

public class ClientConnection {

    private String hostIP;
    private int port;
    private Socket socket;
    private PrintWriter outStream;
    private BufferedReader inStream;

    public ClientConnection(String hostIP, int port) {
        this.hostIP = hostIP;
        this.port = port;
    }

    // Connect to server
    public boolean connect() {
        try {
            socket = new Socket(hostIP, port);
            outStream = new PrintWriter(socket.getOutputStream(), true);
            inStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("Connected to server at " + hostIP + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }

    // Send message to server
    public void send(String message) {
        if (outStream != null) {
            outStream.println(message);
        } else {
            System.err.println("Not connected. Cannot send message.");
        }
    }

    // Receive message from server
    public String receive() {
        try {
            if (inStream != null) {
                return inStream.readLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to receive message: " + e.getMessage());
        }
        return null;
    }

    // Close connection
    public void disconnect() {
        try {
            if (socket != null) socket.close();
            if (inStream != null) inStream.close();
            if (outStream != null) outStream.close();
            System.out.println("Disconnected from server.");
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    // Getters
    public String getHostIP() { return hostIP; }
    public int getPort() { return port; }
}