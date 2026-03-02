package client.controller;

import client.view.LoginForm;
import client.view.RegisterDoctor;
import client.view.RegisterResident;
import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class RegisterDoctorController {
    private final LoginForm loginForm;
    private RegisterDoctor view;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public RegisterDoctorController(RegisterDoctor view, ClientConnection connection, LoginForm loginForm) {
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
        String dob = view.getDOB().trim();
        String gender = view.getGender();
        String address = view.getAddress();
        String contact = view.getPhone();
        String specialty = view.getSpecialty();
        String password = view.getPassword();

        // name null check
        if (view.getSurname().isEmpty() || view.getGivenName().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Name fields cannot be empty!");
            return;
        }

        // dob null check
        if (dob == null || dob.equals("")) {
            JOptionPane.showMessageDialog(view, "Date of Birth cannot be empty!");
            return;
        }

        // dob format check
        if (!isValidDate(dob)) {
            JOptionPane.showMessageDialog(view, "Please follow yyyy-mm-dd format (2020-02-14");
            return;
        }

        // sex check or gender check... asta
        if (gender == null || gender.equals("")) {
            JOptionPane.showMessageDialog(null, "Please select your sex");
            return;
        }

        // address null check
        if (address == null || address.equals("")) {
            JOptionPane.showMessageDialog(null, "Please enter your address");
            return;
        }

        // contact null check
        if (contact == null || contact.equals("")) {
            JOptionPane.showMessageDialog(view, "Please enter your contact");
            return;
        }

        // specialty null check
        if (specialty == null || specialty.equals("")) {
            JOptionPane.showMessageDialog(null, "Please select your specialty");
            return;
        }

        // password null check
        if (password == null || password.equals("")) {
            JOptionPane.showMessageDialog(view, "Please enter your password");
            return;
        }


        String xmlRequest = xmlHandler.buildRegisterDoctorRequest(fullName, dob, gender, address, contact, specialty, password);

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
                String residentId = xmlResponseHandler.getResidentId(response); // optional
                String msg = "Registration Successful!\n\n"
                        + "Your ID: " + residentId + "\n"
                        + "Your Permanent Password: " + password + "\n\n";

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

    public static boolean isValidDate(String input) {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("uuuu-MM-dd")
                        .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate.parse(input, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}