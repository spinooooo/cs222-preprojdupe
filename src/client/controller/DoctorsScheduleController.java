package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.ScheduleManager;
import client.modelmanager.XMLRequestHandler;
import client.view.MainFrameDoctor.AvailabilityCellMarker;
import client.view.MainFrameDoctor.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
            JOptionPane.showMessageDialog(null, "Please Select at least one available day", "Warning", JOptionPane.WARNING_MESSAGE);{
                return;
            }
        }

        try{
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(null, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int monthIndex = view.getCreateSchedDate().getSelectedIndex() + 1;
            String month = String.valueOf(monthIndex);

            List<String> daysList = new ArrayList<>(availableDays);
            Collections.sort(daysList);

            String xmlRequest = xmlHandler.createDoctorSchedule(drID, month, daysList);

            connection.send(xmlRequest);

            String response = connection.receive();

            if (response != null && response.contains("success")) {
                JOptionPane.showMessageDialog(null, "Schedule saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE
                );

            } else {
                JOptionPane.showMessageDialog(null, "Failed to save schedule.", "Error", JOptionPane.ERROR_MESSAGE
                );
            }
        }catch (Exception e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error connecting to server.", "Connection Error", JOptionPane.ERROR_MESSAGE
            );
        }finally{
            connection.disconnect();
        }
    }

    private void loadScheduleForEdit() {
        try{

            //Throws an error message being unable to connect to server

            if (!connection.connect()) {
                JOptionPane.showMessageDialog(null, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int monthIndex = view.getEditDate().getSelectedIndex() + 1;
            String month = String.valueOf(monthIndex);

            String xmlRequest = xmlHandler.getDoctorSchedule(drID, month);

            connection.send(xmlRequest);

            String response = connection.receive();

            availableDays.clear();

            if (response != null && !response.isEmpty()) {

                String[] days = response.split(",");

                for (String day : days) {
                    availableDays.add(day.trim());
                }
            }

            view.getEditSchedCalendar().repaint();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            connection.disconnect();
        }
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
}
