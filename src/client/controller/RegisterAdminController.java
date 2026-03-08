package client.controller;

import client.connection.ClientConnection;
import client.view.Admin.MainFrameAdmin;
import client.view.LoginForm;
import client.view.RegisterAdmin;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;

import javax.swing.*;

public class RegisterAdminController {
    private ClientConnection connection;
    private RegisterAdmin view;
    private XMLRequestHandler requestHandler;
    private XMLResponseHandler responseHandler;

    public RegisterAdminController(ClientConnection connection, RegisterAdmin view) {
        this.connection = connection;
        this.view = view;
        this.requestHandler = new XMLRequestHandler();
        this.responseHandler = new XMLResponseHandler();

        initListeners();
    }

    public void initListeners() {
        view.getSubmitRegistrationButton().addActionListener(e -> submitRegistration());
    }

    public void login() {

    }

    public void submitRegistration() {
        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(view, "Connection error", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String fName = view.getGivenNameField().getText();
            String lName = view.getSurnameField().getText();
            String pass = view.getPasswordField1().getText();

            // null check
            if (fName.isEmpty() || lName.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please fill all the required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String request = requestHandler.buildRegisterAdminRequest(fName, lName, pass);
            connection.send(request);
            String response = connection.receive();
            if (responseHandler.isSuccess(response)) {
                String doctorId = responseHandler.getAdminId(response);
                String msg = "Registration Successful!\n\n"
                        + "Your ID: " + doctorId + "\n"
                        + "Your Permanent Password: " + pass + "\n\n";

                JOptionPane.showMessageDialog(
                        view,
                        msg,
                        "Registration Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                view.dispose();
            } else {
                String serverMsg = responseHandler.getMessage(response);

                JOptionPane.showMessageDialog(
                        view,
                        serverMsg != null && !serverMsg.isBlank() ? serverMsg : "Server rejected registration.",
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } finally {
            connection.disconnect();
        }

    }
}
