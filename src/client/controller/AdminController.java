package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.Admin.MainFrameAdmin;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class AdminController {
    private MainFrameAdmin view;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;

    public AdminController(MainFrameAdmin view,
                           ClientConnection connection) {

        this.view = view;
        this.connection = connection;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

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
}
