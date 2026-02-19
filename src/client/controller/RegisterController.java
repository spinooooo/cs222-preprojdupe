package client.controller;

import client.view.RegisterForm;
import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import javax.swing.JOptionPane;

public class RegisterController {
    private RegisterForm view;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public RegisterController(RegisterForm view, ClientConnection connection) {
        this.view = view;
        this.connection = connection;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        this.view.getSubmitRegistrationButton().addActionListener(e -> handleRegistration());

        this.view.getLoginButton().addActionListener(e -> this.view.dispose());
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
            if (connection.connect()) {
                connection.send(xmlRequest);
                String response = connection.receive();

                if (xmlResponseHandler.isSuccess(response)) {
                    JOptionPane.showMessageDialog(view, "Registration Successful! Data saved to healthcenter.xml");
                    view.dispose();
                } else {
                    JOptionPane.showMessageDialog(view, "Server rejected registration.");
                }
            } else {
                JOptionPane.showMessageDialog(view, "Could not connect to server.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
        }
    }
}