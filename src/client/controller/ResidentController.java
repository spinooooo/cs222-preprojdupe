package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;
import client.view.MainFrameClient;

import javax.swing.*;

public class ResidentController {

    private final MainFrameClient view;
    private final ClientConnection connection;

    public ResidentController(MainFrameClient view) {
        this.view = view;

        this.connection = new ClientConnection("localhost", 6767);

        // Connect to the server
        if (!connection.connect()) {
            JOptionPane.showMessageDialog(view,
                    "Unable to connect to server. Some features may not work.",
                    "Connection Warning",
                    JOptionPane.WARNING_MESSAGE);
        }

        // attach feature controllers
        new BookAppointmentController(view, connection);
        new ShowAppointmentsController(view, connection);

        // Add logout button listener with null check
        if (view.getLogoutButton() != null) {
            view.getLogoutButton().addActionListener(e -> logout());
        } else {
            System.err.println("Warning: Logout button not found in MainFrameClient");
        }

        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                try { connection.disconnect(); } catch (Exception ignored) {}
            }
        });
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        // disconnect
        try { connection.disconnect(); } catch (Exception ignored) {}

        // close resident window
        view.dispose();

        // open login window again
        SwingUtilities.invokeLater(() -> {
            LoginForm loginView = new LoginForm();

            ClientConnection loginConn = new ClientConnection("localhost", 6767);
            XMLRequestHandler xmlHandler = new XMLRequestHandler();

            new LoginController(loginView, loginConn, xmlHandler);

            loginView.pack();
            loginView.setLocationRelativeTo(null);
            loginView.setVisible(true);
        });
    }
}
