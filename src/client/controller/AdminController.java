package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AdminManager;
import client.view.RegisterAdmin;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;
import client.view.Admin.EditAccountsDoctor;
import client.view.Admin.EditAccountsResidents;
import client.view.Admin.MainFrameAdmin;
import client.view.LoginForm;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private MainFrameAdmin view;
    private ClientConnection connection;
    private AdminManager adminManager;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;
    private List<String[]> loadedDoctors = new ArrayList<>();
    private List<String[]> loadedResidents = new ArrayList<>();

    public AdminController(MainFrameAdmin view, ClientConnection connection, AdminManager adminManager) {
        this.view = view;
        this.connection = connection;
        this.adminManager = adminManager;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        // connect once
        if (!connection.connect()) {
            JOptionPane.showMessageDialog(view, "Unable to connect to server.");
            return;
        }

        loadDoctors();
        loadResidents();
        updateTotalUsers();
        loadPendingAccounts();

        // disconnect when window closes
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                connection.disconnect();
            }
        });

        // Make the edit/delete buttons context-aware based on active tab
        view.getEditDoctor().addActionListener(e -> handleEditButtonClick());
        view.getDeleteDr().addActionListener(e -> handleDeleteButtonClick());
        view.getEditRes().addActionListener(e -> openEditResidentsWindow());
        view.getDeleteRes().addActionListener(e -> deleteResidentAction());
        view.getLogoutbtn().addActionListener(e -> logout());
        view.getApproveBtn().addActionListener(e -> approveSelectedPending());
        view.getCreateNewAdminAccountButton().addActionListener(e -> registerAdmin());

    }

    private void loadDoctors() {
        try {
            String request = xmlHandler.buildDoctorsListRequest();
            String response = sendRequest(request);
            if (response == null) return;

            loadedDoctors = xmlResponseHandler.getDoctors(response);

            DefaultTableModel model = (DefaultTableModel) view.getDoctorsList().getModel();
            model.setRowCount(0);

            for (String[] d : loadedDoctors) {
                model.addRow(d);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadResidents() {
        try {
            String request = xmlHandler.buildResidentsListRequest();
            String response = sendRequest(request);
            if (response == null) return;

            loadedResidents = xmlResponseHandler.getResidents(response);

            DefaultTableModel model = (DefaultTableModel) view.getResList().getModel();
            model.setRowCount(0);

            for (String[] r : loadedResidents) {
                model.addRow(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // helper to centralize connection lifecycle
    private String sendRequest(String request) {
        try {
            connection.send(request);
            return connection.receive();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private ClientConnection newPopupConnection() {
        ClientConnection popup = new ClientConnection(connection.getPort());
        popup.setHostIP(connection.getHostIP());
        return popup;
    }

    private void openEditDoctorsWindow() {
        EditAccountsDoctor editView = new EditAccountsDoctor();

        // Use a separate connection so popup disconnect won't affect main admin window
        ClientConnection popupConn = newPopupConnection();

        new EditAccountsDoctorController(
                editView,
                popupConn,
                xmlHandler,
                xmlResponseHandler,
                this::refreshAll

        );
    }

    private void openEditResidentsWindow() {
        EditAccountsResidents editView = new EditAccountsResidents();

        ClientConnection popupConn = newPopupConnection();

        // Create a callback to refresh the main admin window when a resident is promoted
        Runnable refreshCallback = this::refreshAll;

        new EditAccountsResidentController(
                editView,
                popupConn,
                xmlHandler,
                xmlResponseHandler,
                refreshCallback
        );
    }

    private void handleEditButtonClick() {
        // Check which inner tab is active in PannedUsers (0=Doctors, 1=Residents)
        int activeTab = view.getPannedUsers().getSelectedIndex();

        if (activeTab == 0) {
            // Doctors tab is active
            openEditDoctorsWindow();
        } else if (activeTab == 1) {
            // Residents tab is active
            openEditResidentsWindow();
        } else {
            // Default to doctors if unclear
            openEditDoctorsWindow();
        }
    }

    private void handleDeleteButtonClick() {
        // Check which inner tab is active in PannedUsers (0=Doctors, 1=Residents)
        int activeTab = view.getPannedUsers().getSelectedIndex();

        if (activeTab == 0) {
            // Doctors tab is active
            deleteDoctorAction();
        } else if (activeTab == 1) {
            // Residents tab is active
            deleteResidentAction();
        } else {
            JOptionPane.showMessageDialog(view, "Please select a tab and record to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean deleteDoctor(String doctorId) {
        try {
            String request = xmlHandler.buildDoctorDeleteRequest(doctorId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                loadDoctors();
                updateTotalUsers();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean enableDoctor(String doctorId) {
        try {
            String request = xmlHandler.buildDoctorEnableRequest(doctorId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                refreshAll();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean disableDoctor(String doctorId) {
        try {
            String request = xmlHandler.buildDoctorDisableRequest(doctorId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                refreshAll();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Resident operations
    public boolean createResident(String[] residentData) {
        try {
            String request = xmlHandler.buildResidentCreateRequest(residentData);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                loadResidents();
                updateTotalUsers();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void approveSelectedPending() {
        JTable t = view.getPendingUsersTable();
        int row = t.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Select an account to approve.");
            return;
        }

        String type = t.getValueAt(row, 0).toString(); // Doctor/Resident
        String id = t.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Approve this account?\n" + type + " - " + id,
                "Confirm Approve",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = "Doctor".equalsIgnoreCase(type)
                ? enableDoctor(id)          // ENABLE_DOCTOR
                : enableResident(id);       // ACTIVATE_ACCOUNT

        if (ok) {
            JOptionPane.showMessageDialog(view, "Account approved!");
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(view, "Approve failed.");
        }
    }

    public boolean deleteResident(String residentId) {
        try {
            String request = xmlHandler.buildResidentDeleteRequest(residentId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                loadResidents();
                updateTotalUsers();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean enableResident(String residentId) {
        try {
            String request = xmlHandler.buildResidentEnableRequest(residentId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                refreshAll();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean disableResident(String residentId) {
        try {
            String request = xmlHandler.buildResidentDisableRequest(residentId);
            String response = sendRequest(request);
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                refreshAll();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateTotalUsers() {
        int doctors = view.getDoctorsList().getRowCount();
        int residents = view.getResList().getRowCount();

        view.getTotalUsers().setText(
                "Total Users: " + (doctors + residents)
        );
    }

    private void loadPendingAccounts() {
        DefaultTableModel pendingModel =
                (DefaultTableModel) view.getPendingUsersTable().getModel();
        pendingModel.setRowCount(0);

        // doctors: [id, name, specialization, status]
        for (String[] d : loadedDoctors) {
            String status = safe(d, 3);
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                pendingModel.addRow(new Object[]{
                        "Doctor", safe(d, 0), safe(d, 1), safe(d, 2), status
                });
            }
        }

        // residents: [id, name, status]
        for (String[] r : loadedResidents) {
            String status = safe(r, 2);
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                pendingModel.addRow(new Object[]{
                        "Resident", safe(r, 0), safe(r, 1), "", status
                });
            }
        }
    }
    private void deleteDoctorAction() {
        int row = view.getDoctorsList().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a doctor to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String doctorId = view.getDoctorsList().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete doctor " + doctorId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (deleteDoctor(doctorId)) {
                refreshAll();
                JOptionPane.showMessageDialog(view, "Doctor deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(view, "Failed to delete doctor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteResidentAction() {
        int row = view.getResList().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Please select a resident to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String residentId = view.getResList().getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete resident " + residentId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (deleteResident(residentId)) {
                JOptionPane.showMessageDialog(view, "Resident deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(view, "Failed to delete resident.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static String safe(String[] arr, int idx) {
        if (arr == null) return "";
        if (idx < 0 || idx >= arr.length) return "";
        return arr[idx] == null ? "" : arr[idx];
    }

    private void refreshAll() {
        loadDoctors();
        loadResidents();
        updateTotalUsers();
        loadPendingAccounts();
    }

    private void refreshResidentTable(JTable table) {
        try {
            String request = xmlHandler.buildResidentsListRequest();
            String response = sendRequest(request);
            if (response != null) {
                List<String[]> residents = xmlResponseHandler.getResidents(response);
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                model.setRowCount(0);
                for (String[] r : residents) {
                    model.addRow(r);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        // 1) disconnect current connection
        try {
            connection.disconnect();
        } catch (Exception ignored) {}

        // 2) close admin window
        view.dispose();

        // 3) open login again (with fresh connection/controller)
        SwingUtilities.invokeLater(() -> {
            LoginForm loginView = new LoginForm();

            ClientConnection loginConn =
                    new ClientConnection(connection.getPort());
            loginConn.setHostIP(connection.getHostIP());

            XMLRequestHandler loginXmlHandler = new XMLRequestHandler();

            new LoginController(loginView, loginConn, loginXmlHandler);

            loginView.pack();
            loginView.setLocationRelativeTo(null);
            loginView.setVisible(true);
        });
    }

    private void registerAdmin() {
        RegisterAdmin registerView = new RegisterAdmin();
        new RegisterAdminController(this.connection, registerView);

        registerView.pack();
        registerView.setLocationRelativeTo(null);
        registerView.setVisible(true);

    }

}
