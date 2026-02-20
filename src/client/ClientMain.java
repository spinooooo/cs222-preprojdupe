package client;

import client.connection.ClientConnection;
import client.controller.LoginController;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;
import client.config.ServerConfig;

import javax.swing.*;

public class ClientMain {
    public static void main(String[] args) {
        // Load configuration system
        ServerConfig config = new ServerConfig();

        System.out.println("====================================");
        System.out.println("Configuration loaded from: config/server-profiles.properties");
        System.out.println("====================================");

        // Parse command-line arguments for server IP and port
        String serverIP = null;
        int serverPort = -1;
        String profileName = null;
        boolean startServer = false;
        boolean listProfiles = false;

        for (int i = 0; i < args.length; i++) {
            if ("--server-ip".equals(args[i]) && i + 1 < args.length) {
                serverIP = args[i + 1];
                i++;
            } else if ("--server-port".equals(args[i]) && i + 1 < args.length) {
                serverPort = Integer.parseInt(args[i + 1]);
                i++;
            } else if ("--profile".equals(args[i]) && i + 1 < args.length) {
                profileName = args[i + 1];
                i++;
            } else if ("--start-server".equals(args[i])) {
                startServer = true;
            } else if ("--list-profiles".equals(args[i])) {
                listProfiles = true;
            }
        }

        // If list profiles requested, show them and exit
        if (listProfiles) {
            config.listProfiles();
            return;
        }

        // Determine which profile to use
        ServerConfig.ServerProfile profile = null;
        if (profileName != null) {
            profile = config.getProfile(profileName);
            if (profile == null) {
                System.err.println("Error: Profile '" + profileName + "' not found");
                config.listProfiles();
                return;
            }
            config.setActiveProfile(profileName);
        } else if (serverIP != null) {
            // Command-line IP takes precedence
            profile = new ServerConfig.ServerProfile("custom", serverIP, serverPort > 0 ? serverPort : 6767, "Command-line specified");
        } else {
            // Use active profile from config
            profile = config.getActiveProfile();
        }

        // Override port if specified via command line
        if (serverPort > 0) {
            serverIP = profile.getIp();
        } else {
            serverIP = profile.getIp();
            serverPort = profile.getPort();
        }

        final String finalServerIP = serverIP;
        final int finalServerPort = serverPort;

        System.out.println("====================================");
        System.out.println("Active Profile: " + profile.getName());
        System.out.println("Server Address: " + finalServerIP + ":" + finalServerPort);
        System.out.println("====================================\n");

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
