package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;
import client.view.MainFrameClient;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;


import javax.swing.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;


public class ResidentController {

    private final MainFrameClient view;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlHandler;
    private ShowAppointmentsController showAppointmentsController;


    public ResidentController(MainFrameClient view) {
        this.view = view;

        this.connection = new ClientConnection("localhost", 6767);
        this.xmlHandler = new XMLRequestHandler();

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
        this.showAppointmentsController = new ShowAppointmentsController(view, connection);
        initHomeProfile();
        initEditName();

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
        int confirm = JOptionPane.showConfirmDialog(view, "Logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // 3. NOW THIS WILL WORK
        if (showAppointmentsController != null) {
            showAppointmentsController.stopAutoRefresh();
        }

        // DISCONNECT
        try {
            connection.disconnect();
        } catch (Exception ignored) {}

        view.dispose();

        // open login window again
        SwingUtilities.invokeLater(() -> {
            LoginForm loginView = new LoginForm();

            ClientConnection loginConn = new ClientConnection("localhost", 6767);

            new LoginController(loginView, loginConn, xmlHandler);

            loginView.pack();
            loginView.setLocationRelativeTo(null);
            loginView.setVisible(true);
        });
    }

    private void initHomeProfile() {
        setResidentInfo(view.getResidentID(), "-");

        try {
            if (!connection.connect()) return;

            String req = xmlHandler.buildResidentsListRequest(); // GET_RESIDENTS
            connection.send(req);
            String res = connection.receive();

            String data = extractTagValue(res, "data"); // <residents>...</residents>
            if (data == null || data.isBlank()) return;

            String fullName = findResidentNameFromXml(data, view.getResidentID());
            if (fullName == null || fullName.isBlank()) return;

            setResidentInfo(view.getResidentID(), fullName);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void setResidentInfo(String id, String name) {
        if (view.getInfoRes() == null) return;

        JTextPane pane = view.getInfoRes();
        pane.setEditable(false);
        pane.setText(
                "Resident Information\n\n" +
                        "ID: " + safe(id) + "\n" +
                        "Name: " + safe(name) + "\n"
        );
        pane.setCaretPosition(0);
    }

    private String findResidentNameFromXml(String residentsXml, String targetId) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(residentsXml)));

            NodeList list = doc.getElementsByTagName("resident");
            for (int i = 0; i < list.getLength(); i++) {
                Element r = (Element) list.item(i);
                String id = r.getAttribute("id");

                if (!targetId.equals(id)) continue;

                String first = getChildText(r, "firstname");
                String last = getChildText(r, "lastname");
                return (first + " " + last).trim();
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void initEditName() {
        if (view.getEditName() == null) return;

        view.getEditName().addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(view, "Enter new full name:");
            if (newName == null) return;

            newName = newName.trim();
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Name cannot be empty.", "Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Unable to connect to server.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String req = xmlHandler.buildUpdateResidentNameRequest(view.getResidentID(), newName);
                connection.send(req);
                String res = connection.receive();

                if (responseSuccess(res)) {
                    JOptionPane.showMessageDialog(view, "Name updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    initHomeProfile(); // refresh the textpane
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to update name.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "Server error.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        });
    }

    private boolean responseSuccess(String responseXml) {
        if (responseXml == null) return false;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(responseXml)));

            String successText = doc.getElementsByTagName("success").item(0).getTextContent();
            return Boolean.parseBoolean(successText.trim());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String extractTagValue(String xml, String tag) {
        if (xml == null) return null;
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int s = xml.indexOf(open);
        int e = xml.indexOf(close);
        if (s == -1 || e == -1) return null;
        return xml.substring(s + open.length(), e).trim();
    }

    private String getChildText(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return "";
        return nodes.item(0).getTextContent().trim();
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }
}
