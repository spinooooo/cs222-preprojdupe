package client.controller;

import client.view.LoginForm;
import client.view.RegisterForm;
import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import javax.swing.JOptionPane;

public class RegisterController {
    private final LoginForm loginForm;
    private RegisterForm view;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public RegisterController(RegisterForm view, ClientConnection connection, LoginForm loginForm) {
        this.view = view;
        this.connection = connection;
        this.loginForm = loginForm;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        this.view.getSubmitRegistrationButton().addActionListener(e -> handleRegistration());

        this.view.getLoginButton().addActionListener(e -> {
            this.view.dispose();
            this.loginForm.setVisible(true); // show login again
        });

        this.view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                loginForm.setVisible(true);
            }
        });
    }

    private void handleRegistration() {

        String fullName = view.getGivenName() + " " + view.getMiddleInitial() + " " + view.getSurname();
        String contact = view.getPhone();

        if (view.getSurname().isEmpty() || view.getGivenName().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Name fields cannot be empty!");
            return;
        }

        String xmlRequest = xmlHandler.buildRegisterResidentRequest(fullName, contact);
        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(view, "Could not connect to server.");
                return;
            }

            connection.send(xmlRequest);
            String response = connection.receive();

            System.out.println("[REGISTER] Response = " + response);
            System.out.println("[REGISTER] Request = " + xmlRequest);

            if (response == null || response.isBlank()) {
                JOptionPane.showMessageDialog(view,
                        "No response from server. Is the server running on the correct port?",
                        "Server Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (xmlResponseHandler.isSuccess(response)) {
                JOptionPane.showMessageDialog(view, "Registration Successful!");
                view.dispose();
            } else {
                JOptionPane.showMessageDialog(view, "Server rejected registration.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
        } finally {
            connection.disconnect();
        }
    }
}