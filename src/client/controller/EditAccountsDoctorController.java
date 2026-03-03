package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.Admin.EditAccountsDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class EditAccountsDoctorController {

    private final EditAccountsDoctor view;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlHandler;
    private final XMLResponseHandler xmlResponseHandler;
    private final Runnable onChangeCallBack;

    public EditAccountsDoctorController(EditAccountsDoctor view,
                                        ClientConnection connection,
                                        XMLRequestHandler xmlHandler,
                                        XMLResponseHandler xmlResponseHandler,
                                        Runnable onChangeCallBack) {
        this.view = view;
        this.connection = connection;
        this.xmlHandler = xmlHandler;
        this.xmlResponseHandler = xmlResponseHandler;
        this.onChangeCallBack = onChangeCallBack;

        // Connect once for this window (same style as your AdminController)
        if (!connection.connect()) {
            JOptionPane.showMessageDialog(view, "Unable to connect to server.");
            view.dispose();
            return;
        }

        initListeners();
        refreshDoctorsTable();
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

        // Table selection -> enable/disable buttons
        view.getDoctorsTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonState();
            }
        });

        view.getMakeActiveBtn().addActionListener(e -> setDoctorStatus(true));
        view.getMakeInactiveBtn().addActionListener(e -> setDoctorStatus(false));

        view.getGoBackBtn().addActionListener(e -> {
            // windowClosing will handle disconnect
            try { connection.disconnect(); } catch (Exception ignored) {}
            view.dispose();
        });
    }

    private void updateButtonState() {
        boolean selected = view.getDoctorsTable().getSelectedRow() != -1;
        view.getMakeActiveBtn().setEnabled(selected);
        view.getMakeInactiveBtn().setEnabled(selected);
    }

    private void refreshDoctorsTable() {
        try {
            String request = xmlHandler.buildDoctorsListRequest();
            String response = sendRequest(request);
            if (response == null) return;

            List<String[]> doctors = xmlResponseHandler.getDoctors(response);

            DefaultTableModel model = (DefaultTableModel) view.getDoctorsTable().getModel();
            model.setRowCount(0);

            for (String[] d : doctors) {
                // Expected columns from your table: ID, Name, Specialization, Status
                // Your XMLResponseHandler.getDoctors() must return matching array length/order.
                model.addRow(d);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Failed to load doctors.");
        }
    }

    private void setDoctorStatus(boolean active) {
        int row = view.getDoctorsTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a doctor.");
            return;
        }

        String doctorId = view.getDoctorsTable().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                (active ? "Activate" : "Deactivate") + " doctor " + doctorId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String request = active
                    ? xmlHandler.buildDoctorEnableRequest(doctorId)
                    : xmlHandler.buildDoctorDisableRequest(doctorId);

            String response = sendRequest(request);
            if (response == null) return;

            if (xmlResponseHandler.isSuccess(response)) {
                JOptionPane.showMessageDialog(
                        view,
                        active ? "Doctor enabled!" : "Doctor disabled!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshDoctorsTable();
                if (onChangeCallBack != null) {
                    onChangeCallBack.run();
                }
            }
            else {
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
            JOptionPane.showMessageDialog(view, "Error updating doctor status.");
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
