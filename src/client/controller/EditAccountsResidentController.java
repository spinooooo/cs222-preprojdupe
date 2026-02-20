package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.Admin.EditAccountsResidents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class EditAccountsResidentController {

    private final EditAccountsResidents view;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlHandler;
    private final XMLResponseHandler xmlResponseHandler;
    private final Runnable onPromotionCallback;

    public EditAccountsResidentController(EditAccountsResidents view,
                                           ClientConnection connection,
                                           XMLRequestHandler xmlHandler,
                                           XMLResponseHandler xmlResponseHandler) {
        this(view, connection, xmlHandler, xmlResponseHandler, null);
    }

    public EditAccountsResidentController(EditAccountsResidents view,
                                           ClientConnection connection,
                                           XMLRequestHandler xmlHandler,
                                           XMLResponseHandler xmlResponseHandler,
                                           Runnable onPromotionCallback) {
        this.view = view;
        this.connection = connection;
        this.xmlHandler = xmlHandler;
        this.xmlResponseHandler = xmlResponseHandler;
        this.onPromotionCallback = onPromotionCallback;

        // Connect once for this window
        if (!connection.connect()) {
            JOptionPane.showMessageDialog(view, "Unable to connect to server.");
            view.dispose();
            return;
        }

        initListeners();
        refreshResidentsTable();
        updateButtonState();

        // Disconnect when this window closes
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                connection.disconnect();
            }
        });

    }

    private void initListeners() {
        // Enable/disable buttons based on selection
        view.getResidentsTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateButtonState();
        });

        view.getMakeActiveBtn().addActionListener(e -> setResidentStatus(true));
        view.getMakeInactiveBtn().addActionListener(e -> setResidentStatus(false));
        view.getMakeDrBtn().addActionListener(e -> promoteResidentToDr());
        view.getMakeAdminBtn().addActionListener(e -> promoteResidentToAdmin());

        view.getGoBackBtn().addActionListener(e -> view.dispose());
    }

    private void updateButtonState() {
        boolean selected = view.getResidentsTable().getSelectedRow() != -1;
        view.getMakeActiveBtn().setEnabled(selected);
        view.getMakeInactiveBtn().setEnabled(selected);
        view.getMakeDrBtn().setEnabled(selected);
        view.getMakeAdminBtn().setEnabled(selected);
    }

    private void refreshResidentsTable() {
        try {
            String request = xmlHandler.buildResidentsListRequest(); // should send GET_RESIDENTS
            String response = sendRequest(request);
            if (response == null) return;

            List<String[]> residents = xmlResponseHandler.getResidents(response);

            DefaultTableModel model = (DefaultTableModel) view.getResidentsTable().getModel();
            model.setRowCount(0);

            for (String[] r : residents) {
                // expected: {"r-00001", "First Last", "ACTIVE"}
                model.addRow(r);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Failed to load residents.");
        }
    }

    private void setResidentStatus(boolean active) {
        int row = view.getResidentsTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a resident.");
            return;
        }

        String residentId = view.getResidentsTable().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                (active ? "Activate" : "Deactivate") + " resident " + residentId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String request = active
                    ? xmlHandler.buildResidentEnableRequest(residentId)   // should map to ACTIVATE_ACCOUNT
                    : xmlHandler.buildResidentDisableRequest(residentId); // should map to DEACTIVATE_ACCOUNT

            String response = sendRequest(request);
            if (response == null) return;

            if (xmlResponseHandler.isSuccess(response)) {
                JOptionPane.showMessageDialog(
                        view,
                        active ? "Resident account is now Active." : "Resident account is now Inactive.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshResidentsTable();
            } else {
                String msg = xmlResponseHandler.getMessage(response);
                JOptionPane.showMessageDialog(
                        view,
                        msg != null ? msg : "Server rejected the request.",
                        "Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error updating resident status.");
        }
    }

    private void promoteResidentToDr() {
        int row = view.getResidentsTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a resident.");
            return;
        }

        String residentId = view.getResidentsTable().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Promote resident " + residentId + " to Doctor?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String request = xmlHandler.buildPromoteToDoctorRequest(residentId);
            String response = sendRequest(request);
            if (response == null) return;

            if (xmlResponseHandler.isSuccess(response)) {
                String newDoctorId = xmlResponseHandler.extractDoctorId(response);
                String message = "Resident promoted to Doctor successfully!";
                if (newDoctorId != null) {
                    message += "\n\nNew Doctor ID: " + newDoctorId;
                }
                JOptionPane.showMessageDialog(
                        view,
                        message,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshResidentsTable();

                // Call callback to refresh parent window
                if (onPromotionCallback != null) {
                    onPromotionCallback.run();
                }
            } else {
                String msg = xmlResponseHandler.getMessage(response);
                JOptionPane.showMessageDialog(
                        view,
                        msg != null ? msg : "Server rejected the request.",
                        "Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error promoting resident to doctor.");
        }
    }

    private void promoteResidentToAdmin() {
        int row = view.getResidentsTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a resident.");
            return;
        }

        String residentId = view.getResidentsTable().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Promote resident " + residentId + " to Admin?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String request = xmlHandler.buildPromoteToAdminRequest(residentId);
            String response = sendRequest(request);
            if (response == null) return;

            if (xmlResponseHandler.isSuccess(response)) {
                String newAdminId = xmlResponseHandler.extractAdminId(response);
                String message = "Resident promoted to Admin successfully!";
                if (newAdminId != null) {
                    message += "\n\nNew Admin ID: " + newAdminId;
                }
                JOptionPane.showMessageDialog(
                        view,
                        message,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshResidentsTable();

                // Call callback to refresh parent window
                if (onPromotionCallback != null) {
                    onPromotionCallback.run();
                }
            } else {
                String msg = xmlResponseHandler.getMessage(response);
                JOptionPane.showMessageDialog(
                        view,
                        msg != null ? msg : "Server rejected the request.",
                        "Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error promoting resident to admin.");
        }
    }

    private String sendRequest(String requestXml) {
        try {
            connection.send(requestXml);
            return connection.receive();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Connection error while sending request.");
            return null;
        }
    }
}
