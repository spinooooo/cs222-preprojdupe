package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.ScheduleManager;
import client.modelmanager.XMLRequestHandler;
import client.view.MainFrameDoctor.AvailabilityCellMarker;
import client.view.MainFrameDoctor.MainFrameDoctor;
import client.view.LoginForm;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.YearMonth;
import java.util.*;

public class DoctorsScheduleController {

    MainFrameDoctor view;
    Set<String> availableDays = new HashSet<>();
    ClientConnection connection;
    XMLRequestHandler xmlHandler;
    ScheduleManager scheduleManager;
    String drID;


    public DoctorsScheduleController(MainFrameDoctor view,
                                     ScheduleManager scheduleManager,
                                     ClientConnection connection,
                                     XMLRequestHandler xmlHandler,
                                     String drID) {

        this.view = view;
        this.scheduleManager = scheduleManager;
        this.connection = connection;
        this.xmlHandler = xmlHandler;
        this.drID = drID;

        AvailabilityCellMarker.setAvailableDays(availableDays);
        initListeners();
    }


    private void initListeners() {

        view.getLogoutButton().addActionListener(e -> logout());

        view.getCreateSchedDate().addActionListener(e -> {
            int month = view.getCreateSchedDate().getSelectedIndex() + 1;
            YearMonth ym = YearMonth.of(2026, month);

            availableDays.clear();

            DefaultTableModel model =
                    (DefaultTableModel) view.getCreateSchedCalendar().getModel();

            view.generateCalendar(model, ym);
        });

        view.getCreateSchedCalendar().addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = view.getCreateSchedCalendar().getSelectedRow();
                int col = view.getCreateSchedCalendar().getSelectedColumn();

                Object value = view.getCreateSchedCalendar().getValueAt(row, col);
                if (value != null && !value.toString().isEmpty()) {
                    toggleAvailability(view.getCreateSchedCalendar(), value.toString());
                }
            }
        });

        view.getEditSchedCalendar().addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = view.getEditSchedCalendar().getSelectedRow();
                int col = view.getEditSchedCalendar().getSelectedColumn();

                Object value = view.getEditSchedCalendar().getValueAt(row, col);
                if (value != null && !value.toString().isEmpty()) {
                    toggleAvailability(view.getEditSchedCalendar(), value.toString());
                }
            }
        });

        view.getEditDate().addActionListener(e -> {
            int month = view.getEditDate().getSelectedIndex() + 1;
            YearMonth ym = YearMonth.of(2026, month);

            DefaultTableModel model =
                    (DefaultTableModel) view.getEditSchedCalendar().getModel();

            view.generateCalendar(model, ym);

            loadScheduleForEdit();
        });



        view.getCreateSchedSaveBtn().addActionListener(e -> saveSchedule());


        view.getCreateSchedCancelBtn().addActionListener(e -> {
            availableDays.clear();
            view.getCreateSchedCalendar().repaint();
        });

        view.getEditSaveBtn().addActionListener(e -> updateSchedule());

        view.getEditCancelBtn().addActionListener(e -> {
            availableDays.clear();
            view.getEditSchedCalendar().repaint();
        });
    }

    private void toggleAvailability(JTable table, String day) {
        if (availableDays.contains(day)) {
            availableDays.remove(day);
        } else {
            availableDays.add(day);
        }
        table.repaint();
    }

    private void refreshCalendar(YearMonth month) {
        DefaultTableModel model =
                (DefaultTableModel) view.getCreateSchedCalendar().getModel();

        model.setRowCount(0);

        int firstDay = month.atDay(1).getDayOfWeek().getValue() % 7;
        int days = month.lengthOfMonth();

        Object[] week = new Object[7];
        int day = 1;

        for (int i = 0; i < firstDay; i++) week[i] = "";

        for (int i = firstDay; i < 7; i++) week[i] = day++;
        model.addRow(week);

        while (day <= days) {
            week = new Object[7];
            for (int i = 0; i < 7 && day <= days; i++) {
                week[i] = day++;
            }
            model.addRow(week);
        }
    }

    private void saveSchedule() {

        if (availableDays.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Please Select at least one available day",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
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

            int monthIndex = view.getCreateSchedDate().getSelectedIndex() + 1;

            List<String> daysList = new ArrayList<>(availableDays);
            Collections.sort(daysList);

            // Example fixed time block for availability
            String timeBlock = "08:00-17:00";

            boolean allOk = true;

            for (String dayStr : daysList) {
                int day = Integer.parseInt(dayStr);

                // build ISO date: 2026-MM-DD
                String date = String.format("2026-%02d-%02d", monthIndex, day);

                String xmlRequest = xmlHandler.buildSchedule(drID, date, timeBlock);

                connection.send(xmlRequest);

                String response = connection.receive();
                if (!responseSuccess(response)) {
                    allOk = false;
                }

            }

            if (allOk) {
                JOptionPane.showMessageDialog(null,
                        "Schedule saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                        "Failed to save schedule (one or more days).",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error connecting to server.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            connection.disconnect();
        }
    }

    private void loadScheduleForEdit() {
        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(null,
                        "Unable to connect to server.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int monthIndex = view.getEditDate().getSelectedIndex() + 1;

            String xmlRequest = xmlHandler.getDoctorScheduleEntries(drID);
            connection.send(xmlRequest);

            String response = connection.receive();

            availableDays.clear();

            // Extract <data>...</data>
            String data = extractTagValue(response, "data");
            if (data != null && !data.isBlank()) {
                String[] dates = data.split(",");

                for (String date : dates) {
                    // date format expected: YYYY-MM-DD
                    String[] parts = date.trim().split("-");
                    if (parts.length == 3) {
                        int m = Integer.parseInt(parts[1]);
                        int d = Integer.parseInt(parts[2]);

                        if (m == monthIndex) {
                            availableDays.add(String.valueOf(d));
                        }
                    }
                }
            }

            view.getEditSchedCalendar().repaint();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            connection.disconnect();
        }
    }

    //
    private String extractTagValue(String xml, String tag) {
        if (xml == null) return null;
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int s = xml.indexOf(open);
        int e = xml.indexOf(close);
        if (s == -1 || e == -1) return null;
        return xml.substring(s + open.length(), e).trim();
    }



    private void updateSchedule(){
        if (availableDays.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please select at least one available day", "Warning", JOptionPane.WARNING_MESSAGE);{
                return;
            }
        }

        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(null, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int monthIndex = view.getEditDate().getSelectedIndex() + 1;
            String month = String.valueOf(monthIndex);

            List<String> daysList = new ArrayList<>(availableDays);

            String xmlRequest = xmlHandler.updateDoctorSchedule(drID, month, daysList);

            connection.send(xmlRequest);

            String response = connection.receive();

            if (response != null && response.contains("success")) {
                JOptionPane.showMessageDialog(null,
                        "Schedule updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                        "Failed to update schedule.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            connection.disconnect();
        }
    }

    //Helper method for successful response
    private boolean responseSuccess(String responseXml) {
        if (responseXml == null) return false;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(responseXml)));

            String successText = doc.getElementsByTagName("success")
                    .item(0).getTextContent();

            return Boolean.parseBoolean(successText.trim());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String responseData(String responseXml) {
        if (responseXml == null) return null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(responseXml)));

            NodeList data = doc.getElementsByTagName("data");
            if (data.getLength() == 0) return null;
            return data.item(0).getTextContent().trim();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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

        // disconnect
        try { connection.disconnect(); } catch (Exception ignored) {}

        // close doctor window
        view.dispose();

        // open login window again
        SwingUtilities.invokeLater(() -> {
            LoginForm loginView = new LoginForm();

            ClientConnection loginConn = new ClientConnection("localhost", 6767);
            XMLRequestHandler xmlHandler = new XMLRequestHandler();

            new LoginController(loginView, loginConn, xmlHandler);

            loginView.pack();
            loginView.setLocationRelativeTo(null);
            loginView.setVisible(true);
        });
    }


}
