package client;

import client.connection.ClientConnection;
import client.controller.LoginController;
import client.xml.XMLRequestHandler;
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

            ClientConnection connection = new ClientConnection(6767); // change port if needed

            boolean connected = false;
            while (!connected) {
                String ip = JOptionPane.showInputDialog("Enter server ip: ");
                if (ip == null) System.exit(0);

                connection.setHostIP(ip);
                connected = connection.connect();
                JOptionPane.showMessageDialog(
                        null,
                        connected ? "Client connection success." : "Client connection failed.",
                        "Connection Status",
                        connected ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
            }

            LoginForm loginView = new LoginForm();
            XMLRequestHandler xmlHandler = new XMLRequestHandler();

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
