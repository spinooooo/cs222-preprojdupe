package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AdminManager;
import client.view.*;
import client.xml.XMLRequestHandler;
import client.view.Admin.MainFrameAdmin;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.swing.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

public class LoginController {

    private final LoginForm view;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlHandler;

    public LoginController(LoginForm view, ClientConnection connection, XMLRequestHandler xmlHandler) {
        this.view = view;
        this.connection = connection;
        this.xmlHandler = xmlHandler;

        initListeners();
    }

    private void initListeners() {

        view.getLoginButton().addActionListener(e -> doLogin());

        view.getRegisterResidentButton().addActionListener(e -> {
            RegisterResident registerView = new RegisterResident();
            new RegisterResidentController(registerView, this.connection, view); // pass login view

            registerView.pack();
            registerView.setLocationRelativeTo(view);
            registerView.setVisible(true);

            view.setVisible(false); // hide login
        });

        view.getRegisterDoctorButton().addActionListener(e -> {
            RegisterDoctor registerView = new RegisterDoctor();
            new RegisterDoctorController(registerView, this.connection, view);

            registerView.pack();
            registerView.setLocationRelativeTo(view);
            registerView.setVisible(true);

            view.setVisible(false);
        });

        view.getRegisterAsAdminButton().addActionListener(e -> {
            RegisterAdmin registerView = new RegisterAdmin();
            new RegisterAdminController(this.connection, registerView, view);

            registerView.pack();
            registerView.setLocationRelativeTo(view);
            registerView.setVisible(true);
        });


    }

    private void doLogin() {
        String id = view.getUserId().trim();
        String pass = view.getPassword().trim();

        if (id.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Please enter ID and Password.",
                    "Missing Fields",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Decide request type by ID prefix (example rules)
        // You can change these depending on your ID formats.
        String requestType;
        if (id.toLowerCase().startsWith("d-")) {
            requestType = "LOGIN_DOCTOR";
        } else if (id.toLowerCase().startsWith("a-")) {
            requestType = "LOGIN_ADMIN";
        } else if (id.toLowerCase().startsWith("r-")) {
            requestType = "LOGIN_RESIDENT";
        } else {
            JOptionPane.showMessageDialog(null,
                    "Unknown ID format. Use d- / r- / a-",
                    "Invalid ID",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(null,
                        "Unable to connect to server.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Build request XML
            String requestXml = xmlHandler.buildLoginRequest(requestType, id, pass);

            connection.send(requestXml);
            String responseXml = connection.receive();

            boolean success = parseSuccess(responseXml);
            String message = parseMessage(responseXml);

            if (!success) {
                JOptionPane.showMessageDialog(null,
                        message != null ? message : "Login Failed",
                        "Error",
                        JOptionPane.INFORMATION_MESSAGE);
                connection.disconnect();
                return;
            }

            // Success - show message and proceed
            JOptionPane.showMessageDialog(null,
                    message != null ? message : "Login Successful",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            view.dispose(); // close login window

            // OPEN CORRECT MAIN FRAME
            try {
                switch (requestType) {
                    case "LOGIN_DOCTOR" -> {
                        MainFrameDoctor doctorView = new MainFrameDoctor(id);
                        doctorView.pack();
                        doctorView.setLocationRelativeTo(null);
                        doctorView.setVisible(true);

                        new DoctorsScheduleController(
                                doctorView,
                                connection,
                                xmlHandler,
                                id
                        );

                        new DoctorAppointmentsController(
                                doctorView,
                                connection
                        );
                    }
                    case "LOGIN_ADMIN" -> {
                        MainFrameAdmin adminView = new MainFrameAdmin();
                        adminView.pack();
                        adminView.setLocationRelativeTo(null);
                        adminView.setVisible(true);

                        new AdminController(
                                adminView,
                                connection,
                                new AdminManager()
                        );
                    }
                    case "LOGIN_RESIDENT" -> {
                        MainFrameClient resView = new MainFrameClient(id);
                        resView.pack();
                        resView.setLocationRelativeTo(null);
                        resView.setVisible(true);

                        new ResidentController(
                                resView,
                                connection
                        );
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Error opening main window.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error during login: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            try {
                connection.disconnect();
            } catch (Exception ignored) {}
        }
    }

    private boolean parseSuccess(String xml) {
        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml)));

            String text = doc.getElementsByTagName("success").item(0).getTextContent();
            return Boolean.parseBoolean(text.trim());
        } catch (Exception e) {
            return false;
        }
    }

    private String parseMessage(String xml) {
        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml)));

            return doc.getElementsByTagName("message").item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }
}
