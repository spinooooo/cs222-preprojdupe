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
            if (!connection.connect()) return;

            String request = xmlHandler.buildDoctorsListResponse();
            connection.send(request);

            String response = connection.receive();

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
        } finally {
            connection.disconnect();
        }
    }

    private void loadResidents() {
        try {
            if (!connection.connect()) return;

            String request = xmlHandler.buildResidentsListResponse();
            connection.send(request);

            String response = connection.receive();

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
        } finally {
            connection.disconnect();
        }
    }

    private void updateTotalUsers() {
        int doctors = view.getDoctorsList().getRowCount();
        int residents = view.getResList().getRowCount();

        view.getTotalUsers().setText(
                "Total Users: " + (doctors + residents)
        );
    }
}
