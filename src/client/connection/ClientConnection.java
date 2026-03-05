package client.connection;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ClientConnection {

    private String hostIP;
    private int port;
    private Socket socket;
    private PrintWriter outStream;
    private BufferedReader inStream;
    private static final int CONNECTION_TIMEOUT = 5000; // 5 seconds

    public ClientConnection(int port) {
        this.hostIP = null;
        this.port = port;
    }

    // Connect to server
    public boolean connect() {
        try {
            System.out.println("Attempting to connect to " + hostIP + ":" + port + "...");
            socket = new Socket();
            socket.connect(new java.net.InetSocketAddress(hostIP, port), CONNECTION_TIMEOUT);
            socket.setSoTimeout(CONNECTION_TIMEOUT);

            outStream = new PrintWriter(socket.getOutputStream(), true);
            inStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("✓ Successfully connected to server at " + hostIP + ":" + port);
            return true;
        } catch (SocketTimeoutException e) {
            System.err.println("✗ Connection timeout: Server at " + hostIP + ":" + port + " did not respond within " + CONNECTION_TIMEOUT + "ms");
            System.err.println("  - Check if the server is running");
            System.err.println("  - Check if the IP address is correct");
            System.err.println("  - Check firewall settings on the server");
            return false;
        } catch (java.net.ConnectException e) {
            System.err.println("✗ Connection refused: Server at " + hostIP + ":" + port + " is not accepting connections");
            System.err.println("  - Ensure the server is running on that IP and port");
            System.err.println("  - Check firewall rules");
            return false;
        } catch (java.net.UnknownHostException e) {
            System.err.println("✗ Unknown host: Cannot resolve IP address " + hostIP);
            return false;
        } catch (IOException e) {
            System.err.println("✗ Failed to connect to server at " + hostIP + ":" + port);
            System.err.println("  Error: " + e.getMessage());
            e.printStackTrace();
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
            // Check if we are actually connected before trying to read
            if (inStream != null && socket != null && !socket.isClosed()) {
                return inStream.readLine();
            }
        } catch (IOException e) {
            // ONLY print the error if we weren't trying to disconnect
            if (socket != null && !socket.isClosed()) {
                System.err.println("Failed to receive message: " + e.getMessage());
            }
        }
        return null;
    }

    // Close connection
    public void disconnect() {
        try {
            // 1. Close streams first
            if (inStream != null) inStream.close();
            if (outStream != null) outStream.close();
            // 2. Close socket
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("✓ Disconnected from server.");
        } catch (IOException e) {
            // Ignore errors during closing
        } finally {
            // 3. NULLIFY references so receive() stops immediately
            inStream = null;
            outStream = null;
            socket = null;
        }
    }

    // Getters
    public String getHostIP() { return hostIP; }
    public int getPort() { return port; }

    // Setter
    public void setHostIP(String hostIP) {
        this.hostIP = hostIP;
    }
}