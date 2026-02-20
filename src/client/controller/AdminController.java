package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AdminManager;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.Admin.EditAccountsDoctor;
import client.view.Admin.EditAccountsResidents;
import client.view.Admin.MainFrameAdmin;
import client.modelmanager.XMLRequestHandler;
import client.view.LoginForm;
import client.controller.LoginController;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class AdminController {
    private MainFrameAdmin view;
    private ClientConnection connection;
    private AdminManager adminManager;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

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

        // disconnect when window closes
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                connection.disconnect();
            }
        });

        view.getEditDoctor().addActionListener(e -> openEditDoctorsWindow());
        view.getEditRes().addActionListener(e -> openEditResidentsWindow());
        view.getDeleteDr().addActionListener(e -> deleteDoctorAction());
        view.getDeleteRes().addActionListener(e -> deleteResidentAction());
        view.getLogoutbtn().addActionListener(e -> logout());

    }

    private void loadDoctors() {
        try {
            String request = xmlHandler.buildDoctorsListRequest();
            String response = sendRequest(request);
            if (response == null) return;

            List<String[]> doctors =
                    xmlResponseHandler.getDoctors(response);

            DefaultTableModel model =
                    (DefaultTableModel) view.getDoctorsList().getModel();

            model.setRowCount(0);

            for (String[] d : doctors) {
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

            List<String[]> residents =
                    xmlResponseHandler.getResidents(response);

            DefaultTableModel model =
                    (DefaultTableModel) view.getResList().getModel();

            model.setRowCount(0);

            for (String[] r : residents) {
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
        return new ClientConnection(connection.getHostIP(), connection.getPort());
    }

    private void openEditDoctorsWindow() {
        EditAccountsDoctor editView = new EditAccountsDoctor();

        // Use a separate connection so popup disconnect won't affect main admin window
        ClientConnection popupConn = newPopupConnection();

        new EditAccountsDoctorController(
                editView,
                popupConn,
                xmlHandler,
                xmlResponseHandler
        );
    }

    private void openEditResidentsWindow() {
        EditAccountsResidents editView = new EditAccountsResidents();

        ClientConnection popupConn = newPopupConnection();

        // Create a callback to refresh the main admin window when a resident is promoted
        Runnable refreshCallback = () -> {
            loadDoctors();
            loadResidents();
            updateTotalUsers();
        };

        new EditAccountsResidentController(
                editView,
                popupConn,
                xmlHandler,
                xmlResponseHandler,
                refreshCallback
        );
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
                loadDoctors();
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
                loadDoctors();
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

    public boolean updateResident(String[] residentData) {
        try {
            String request = xmlHandler.buildResidentUpdateRequest(residentData);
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
                loadResidents();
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
                loadResidents();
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

    private void handleDeleteRequest(String type, String id) {
        if (type.equals("Doctor")) {

            deleteDoctor(id);

        } else {

            deleteResident(id);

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

    private void setupEditDoctorWindow(EditAccountsDoctor editView) {
        refreshDoctorTable(editView.getDoctorsTable());

        editView.getMakeActiveBtn().addActionListener(e -> {
            int row = editView.getDoctorsTable().getSelectedRow();
            if (row != -1) {
                String id = editView.getDoctorsTable().getValueAt(row, 0).toString();


                if (enableDoctor(id)) {
                    refreshDoctorTable(editView.getDoctorsTable()); // Refresh popup
                    JOptionPane.showMessageDialog(editView, "Doctor Enabled!");
                }
            }
        });

        editView.getMakeInactiveBtn().addActionListener(e -> {
            int row = editView.getDoctorsTable().getSelectedRow();
            if (row != -1) {
                String id = editView.getDoctorsTable().getValueAt(row, 0).toString();


                if (disableDoctor(id)) {
                    refreshDoctorTable(editView.getDoctorsTable()); // Refresh popup
                    JOptionPane.showMessageDialog(editView, "Doctor Disabled!");
                }
            }
        });

        editView.getDoctorsTable().getSelectionModel().addListSelectionListener(e -> {
            boolean selected = editView.getDoctorsTable().getSelectedRow() != -1;
            editView.getMakeActiveBtn().setEnabled(selected);
            editView.getMakeInactiveBtn().setEnabled(selected);
        });


        editView.getGoBackBtn().addActionListener(e -> editView.dispose());
    }

    private void refreshDoctorTable(JTable table) {
        try {
            String request = xmlHandler.buildDoctorsListRequest();
            String response = sendRequest(request);
            if (response != null) {
                List<String[]> doctors = xmlResponseHandler.getDoctors(response);
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                model.setRowCount(0);
                for (String[] d : doctors) {
                    model.addRow(d);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupEditResidentWindow(EditAccountsResidents resView) {
        refreshResidentTable(resView.getResidentsTable());


        resView.getMakeActiveBtn().addActionListener(e -> {
            int row = resView.getResidentsTable().getSelectedRow();
            if (row != -1) {
                String id = resView.getResidentsTable().getValueAt(row, 0).toString();


                if (enableResident(id)) {
                    refreshResidentTable(resView.getResidentsTable());
                    JOptionPane.showMessageDialog(resView, "Resident account is now Active.");
                }
            }
        });


        resView.getMakeInactiveBtn().addActionListener(e -> {
            int row = resView.getResidentsTable().getSelectedRow();
            if (row != -1) {
                String id = resView.getResidentsTable().getValueAt(row, 0).toString();


                if (disableResident(id)) {
                    refreshResidentTable(resView.getResidentsTable());
                    JOptionPane.showMessageDialog(resView, "Resident account is now Inactive.");
                }
            }
        });


        resView.getGoBackBtn().addActionListener(e -> resView.dispose());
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
                    new ClientConnection(connection.getHostIP(), connection.getPort());

            XMLRequestHandler loginXmlHandler = new XMLRequestHandler();

            new LoginController(loginView, loginConn, loginXmlHandler);

            loginView.pack();
            loginView.setLocationRelativeTo(null);
            loginView.setVisible(true);
        });
    }

}
