package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AdminManager;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.Admin.EditAccountsDoctor;
import client.view.Admin.EditAccountsResidents;
import client.view.Admin.MainFrameAdmin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class AdminController {
    private MainFrameAdmin view;
    private ClientConnection connection;
    private AdminManager adminManager;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public AdminController(MainFrameAdmin view,
                           ClientConnection connection, AdminManager adminManager) {

        this.view = view;
        this.connection = connection;
        this.adminManager = adminManager;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        view.deleteDr.addActionListener(e -> {
            int row = view.getDoctorsList().getSelectedRow();
            if (row != -1) {
                String id = view.getDoctorsList().getValueAt(row, 0).toString();
                handleDeleteRequest("Doctor", id);
            }
        });

        view.deleteRes.addActionListener(e -> {
            int row = view.getResList().getSelectedRow();
            if (row != -1) {
                String id = view.getResList().getValueAt(row, 0).toString();
                handleDeleteRequest("Resident", id);
            }
        });

        view.editDoctor.addActionListener(e -> {

            EditAccountsDoctor editView = new EditAccountsDoctor();


            setupEditDoctorWindow(editView);
        });


        view.editRes.addActionListener(e -> {

            EditAccountsResidents resView = new EditAccountsResidents();

            setupEditResidentWindow(resView);
        });

        loadDoctors();
        loadResidents();
        updateTotalUsers();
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
            if (!connection.connect()) return null;
            connection.send(request);
            return connection.receive();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            connection.disconnect();
        }
    }

    // Doctor operations
    public boolean createDoctor(String[] doctorData) {
        try {
            String request = xmlHandler.buildDoctorCreateRequest(doctorData);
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

    public boolean updateDoctor(String[] doctorData) {
        try {
            String request = xmlHandler.buildDoctorUpdateRequest(doctorData);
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
}
