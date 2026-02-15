package client.controller;

import client.view.MainFrameDoctor.AvailabilityCellMarker;
import client.view.MainFrameDoctor.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;

public class DoctorsScheduleController {

    private final MainFrameDoctor view;
    private final Set<String> availableDays = new HashSet<>();

//    public DoctorsScheduleController(MainFrameDoctor view) {
//        this.view = view;
//        AvailabilityCellMarker.setAvailableDays(availableDays);
//        initListeners();
//    }
//
//    private void initListeners() {
//
//
//        view.getCreateSchedDate().addActionListener(e -> {
//            int monthIndex = view.getCreateSchedDate().getSelectedIndex() + 1;
//            YearMonth selectedMonth = YearMonth.of(2026, monthIndex);
//            availableDays.clear();
//            refreshCalendar(selectedMonth);
//        });
//
//        view.getCreateSchedCalendar().addMouseListener(new java.awt.event.MouseAdapter() {
//            public void mouseClicked(java.awt.event.MouseEvent e) {
//                int row = view.getCreateSchedCalendar().getSelectedRow();
//                int col = view.getCreateSchedCalendar().getSelectedColumn();
//
//                Object value = view.getCreateSchedCalendar().getValueAt(row, col);
//                if (value != null && !value.toString().isEmpty()) {
//                    toggleAvailability(value.toString());
//                }
//            }
//        });
//
//        view.getCreateSchedSaveBtn().addActionListener(e -> saveSchedule());
//
//
//        view.getCreateSchedCancelBtn().addActionListener(e -> {
//            availableDays.clear();
//            view.getCreateSchedCalendar().repaint();
//        });
//    }
//
//    private void toggleAvailability(String day) {
//        if (availableDays.contains(day)) {
//            availableDays.remove(day);
//        } else {
//            availableDays.add(day);
//        }
//        view.getCreateSchedCalendar().repaint();
//    }

//    private void refreshCalendar(YearMonth month) {
//        DefaultTableModel model =
//                (DefaultTableModel) view.getCreateSchedCalendar().getModel();
//
//        model.setRowCount(0);
//
//        int firstDay = month.atDay(1).getDayOfWeek().getValue() % 7;
//        int days = month.lengthOfMonth();
//
//        Object[] week = new Object[7];
//        int day = 1;
//
//        for (int i = 0; i < firstDay; i++) week[i] = "";
//
//        for (int i = firstDay; i < 7; i++) week[i] = day++;
//        model.addRow(week);
//
//        while (day <= days) {
//            week = new Object[7];
//            for (int i = 0; i < 7 && day <= days; i++) {
//                week[i] = day++;
//            }
//            model.addRow(week);
//        }
//    }

//    private void saveSchedule() {
//
//        System.out.println("Saving available days: " + availableDays);
//
//        JOptionPane.showMessageDialog(
//                null,
//                "Schedule saved successfully!",
//                "Success",
//                JOptionPane.INFORMATION_MESSAGE
//        );
//    }
}
