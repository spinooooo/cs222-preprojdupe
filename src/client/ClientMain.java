package client;

import client.connection.ClientConnection;
import client.controller.LoginController;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;

import javax.swing.*;

public class ClientMain {
    public static void main(String[] args) {
        // Parse command-line arguments for server IP and port
        String serverIP = "127.0.0.1"; // default for local testing
        int serverPort = 6767;
        boolean startServer = false;

        for (int i = 0; i < args.length; i++) {
            if ("--server-ip".equals(args[i]) && i + 1 < args.length) {
                serverIP = args[i + 1];
                i++;
            } else if ("--server-port".equals(args[i]) && i + 1 < args.length) {
                serverPort = Integer.parseInt(args[i + 1]);
                i++;
            } else if ("--start-server".equals(args[i])) {
                startServer = true;
            }
        }

        final String finalServerIP = serverIP;
        final int finalServerPort = serverPort;

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            // 1) create the view
            LoginForm loginView = new LoginForm();

            // 2) create connection + xml handler
            ClientConnection connection = new ClientConnection(finalServerIP, finalServerPort);
            XMLRequestHandler xmlHandler = new XMLRequestHandler();

            // 3) attach controller (THIS is what makes buttons work)
            new LoginController(loginView, connection, xmlHandler);
        });

        // ...existing code...

        if (startServer) {
            Thread serverThread = new Thread(() -> {
                try {
                    server.ServerMain.main(new String[0]);
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }, "embedded-server");
            serverThread.setDaemon(true);
            serverThread.start();

            try {
                Thread.sleep(500); // give server a moment to bind (adjust if needed)
            } catch (InterruptedException ignored) {
            }
        }
    }
}
