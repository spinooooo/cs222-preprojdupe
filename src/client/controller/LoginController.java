package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;
import client.view.MainFrameClient;
import client.view.Admin.MainFrameAdmin;
import client.view.MainFrameDoctor.MainFrameDoctor;
import client.view.RegisterForm;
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

        view.getRegisterButton().addActionListener(e -> {
            RegisterForm registerView = new RegisterForm();
            new RegisterController(registerView, this.connection);
            registerView.pack();
            registerView.setVisible(true);
        });

        initListeners();
    }

    private void initListeners() {

        view.getLoginButton().addActionListener(e -> doLogin());

        // optional: register button
        view.getRegisterButton().addActionListener(e -> {
            // TODO: open RegisterForm
            // new RegisterFormFrame();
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

            if (success) {
                JOptionPane.showMessageDialog(null,
                        message != null ? message : "Login Successful",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // ✅ OPEN CORRECT MAIN FRAME
                switch (requestType) {
                    case "LOGIN_DOCTOR" -> new MainFrameDoctor();
                    case "LOGIN_ADMIN" -> new MainFrameAdmin();
                    case "LOGIN_RESIDENT" -> new MainFrameClient(id); // <-- residentID required
                }

                view.dispose(); // close login window

            } else {
                JOptionPane.showMessageDialog(null,
                        message != null ? message : "Login Failed",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error during login.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            connection.disconnect();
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
