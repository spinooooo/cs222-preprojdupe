package client;

import client.connection.ClientConnection;
import client.controller.LoginController;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;

import javax.swing.*;

public class ClientMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            // 1) create the view
            LoginForm loginView = new LoginForm();

            // 2) create connection + xml handler
            ClientConnection connection = new ClientConnection("127.0.0.1", 6767); // change port if needed
            XMLRequestHandler xmlHandler = new XMLRequestHandler();

            // 3) attach controller (THIS is what makes buttons work)
            new LoginController(loginView, connection, xmlHandler);
        });

        boolean startServer = false;
        for (String a : args) {
            if ("--start-server".equals(a)) {
                startServer = true;
                break;
            }
        }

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
