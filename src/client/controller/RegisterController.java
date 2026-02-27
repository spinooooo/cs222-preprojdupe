package client.controller;

import client.view.LoginForm;
import client.view.RegisterResident;
import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import javax.swing.JOptionPane;

public class RegisterController {
    private final LoginForm loginForm;
    private RegisterResident view;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public RegisterController(RegisterResident view, ClientConnection connection, LoginForm loginForm) {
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

            if (xmlResponseHandler.isSuccess(response)) {
                String generatedPassword = xmlResponseHandler.getGeneratedPassword(response);
                String residentId = xmlResponseHandler.getResidentId(response); // optional
                String msg = "Registration Successful!\n\n"
                        + "Your ID: " + residentId + "\n"
                        + "Your Permanent Password: " + generatedPassword + "\n\n";

                JOptionPane.showMessageDialog(
                        view,
                        msg,
                        "Registration Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                view.dispose();
                loginForm.setVisible(true);

            } else {
                String serverMsg = xmlResponseHandler.getMessage(response);

                JOptionPane.showMessageDialog(
                        view,
                        serverMsg != null && !serverMsg.isBlank() ? serverMsg : "Server rejected registration.",
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
        } finally {
            connection.disconnect();
        }
    }
}