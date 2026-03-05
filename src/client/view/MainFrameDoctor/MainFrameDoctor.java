package client.view.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainFrameDoctor extends JFrame {

    private String doctorId;

    //Headers
    private JPanel mainPanel;
    private JTabbedPane tabbedPane1;

    //Home Panel
    private JPanel homePanel;
    private JButton logoutButton;

    //Schedule Components
    private JPanel schedulePanel;
    private JTabbedPane tabbedPane2;
    private JPanel createSched;
    private JPanel editSched;
    private JPanel appointmentsPanel;
    private JTable createSchedCalendar;
    private JTable editSchedCalendar;
    private JComboBox<YearMonth> createSchedDateComboBox;
    private JComboBox<YearMonth> editScheduleAppointmentComboBox;
    private JComboBox<YearMonth> appointmentMonthComboBox;
    private JButton createSchedSaveBtn;
    private JButton createSchedCancelBtn;
    private JButton editSaveBtn;
    private JButton editCancelBtn;
    private JLabel welcomeMsg;
    private JTextPane infoDoc;
    private JButton editName;
    private JPanel timeslotCreatePanel;
    private JTable doctorAppointments;
    private JButton refreshAppointmentsButton;
    private JPanel timeslotEditPanel;
    private JTextPane details;
    private JLabel appointmentListLabel;

    DefaultTableModel doctorAppointmentsModel;

    private Map<JCheckBox, LocalTime[]> createTimeSlotMap = new HashMap<>();
    private Map<JCheckBox, LocalTime[]> editTimeSlotMap = new HashMap<>();

    private List<JCheckBox> createSchedTimeCheckBoxes = new ArrayList<>();
    private List<JCheckBox> editSchedTimeCheckBoxes = new ArrayList<>();

    public MainFrameDoctor(String doctorId) {
        super();
        this.doctorId = doctorId;

        setTitle("Doctor Management System");
        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setSize(800,600);
        setLocationRelativeTo(null);
        pack();
        tabbedPane1.setSelectedIndex(1);
        tabbedPane2.setSelectedIndex(0);

        initializeComboBoxes();
        initializeTables();
        attachComboListeners();
        setUpTimeSlots();


        // Initialize logout button if not created by the form designer
        if (logoutButton == null) {
            logoutButton = new JButton("Logout");
            logoutButton.setFont(new Font("Franklin Gothic Book", Font.PLAIN, 18));
            homePanel.add(logoutButton, BorderLayout.SOUTH);
        }

        setVisible(true);
    }

    private void initializeComboBoxes() {
        appointmentMonthComboBox.setModel(createMonthModel());
        createSchedDateComboBox.setModel(createMonthModel());
        editScheduleAppointmentComboBox.setModel(createMonthModel());

        formatComboBox(appointmentMonthComboBox);
        formatComboBox(createSchedDateComboBox);
        formatComboBox(editScheduleAppointmentComboBox);
    }

    private void attachComboListeners() {
        // CREATE SCHEDULE calendar listener
        createSchedDateComboBox.addActionListener(e -> {
            YearMonth selected =
                    (YearMonth) createSchedDateComboBox.getSelectedItem();

            generateCalendar(
                    (DefaultTableModel) createSchedCalendar.getModel(),
                    selected
            );
        });

        // EDIT SCHEDULE calendar listener
        editScheduleAppointmentComboBox.addActionListener(e -> {
            YearMonth selected =
                    (YearMonth) editScheduleAppointmentComboBox.getSelectedItem();

            generateCalendar(
                    (DefaultTableModel) editSchedCalendar.getModel(),
                    selected
            );
        });
    }

    private DefaultComboBoxModel<YearMonth> createMonthModel() {
        DefaultComboBoxModel<YearMonth> model = new DefaultComboBoxModel<>();
        YearMonth start = YearMonth.now();
        for (int i=0 ; i<6 ; i++) {
            model.addElement(start.plusMonths(i));
        }
        return model;
    }

    private void formatComboBox(JComboBox<YearMonth> comboBox) {
        comboBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();

            if (value != null) {
                label.setText(
                        value.getMonth() + " " + value.getYear()
                );
            }

            label.setOpaque(true);
            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }

            return label;
        });
    }

    private void setUpTimeSlots() {

        timeslotCreatePanel.setLayout(new GridLayout(2, 0));
        timeslotEditPanel.setLayout(new GridLayout(2,0));

        LocalTime start = LocalTime.of(8, 0);
        LocalTime clinicEnd = LocalTime.of(17, 0);

        while (start.isBefore(clinicEnd)) {

            LocalTime end = start.plusMinutes(30);

            // skip lunch
            if (!start.equals(LocalTime.of(12, 0))) {

                String label = start + " - " + end;

                JCheckBox createBox = new JCheckBox(label);
                JCheckBox editBox = new JCheckBox(label);

                createSchedTimeCheckBoxes.add(createBox);
                editSchedTimeCheckBoxes.add(editBox);

                createTimeSlotMap.put(createBox, new LocalTime[]{start, end});
                editTimeSlotMap.put(editBox, new LocalTime[]{start, end});

                timeslotCreatePanel.add(createBox);
                timeslotEditPanel.add(editBox);
            }

            start = end;
        }

        timeslotCreatePanel.revalidate();
        timeslotCreatePanel.repaint();

        timeslotEditPanel.revalidate();
        timeslotEditPanel.repaint();
    }

    private void initializeTables() {

        String[] columns = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};

        DefaultTableModel model1 = new DefaultTableModel(columns, 0);
        DefaultTableModel model2 = new DefaultTableModel(columns, 0);


        createSchedCalendar.setModel(model1);
        editSchedCalendar.setModel(model2);

        createSchedCalendar.setRowHeight(60);
        editSchedCalendar.setRowHeight(60);

        createSchedCalendar.getTableHeader().setReorderingAllowed(false);
        createSchedCalendar.getTableHeader().setVisible(true);
        editSchedCalendar.getTableHeader().setReorderingAllowed(false);

        generateCalendar(
                model1,
                (YearMonth) createSchedDateComboBox.getSelectedItem()
        );

        generateCalendar(
                model2,
                (YearMonth) editScheduleAppointmentComboBox.getSelectedItem()
        );
    }


    public void generateCalendar(DefaultTableModel model, YearMonth yearMonth) {

        model.setRowCount(0);

        int firstDay = yearMonth.atDay(1).getDayOfWeek().getValue() % 7;
        int length = yearMonth.lengthOfMonth();

        Object[] week = new Object[7];
        int dayCounter = 1;

        for(int i = 0; i < firstDay; i++) {
            week[i] = "";
        }

        for(int i = firstDay; i < 7; i++) {
            week[i] = dayCounter++;
        }

        model.addRow(week);

        while(dayCounter <= length) {
            week = new Object[7];
            for(int i = 0; i < 7 && dayCounter <= length; i++) {
                week[i] = dayCounter++;
            }
            model.addRow(week);
        }
    }

    public JComboBox<YearMonth> getCreateSchedDateComboBox() {
        return createSchedDateComboBox;
    }

    public JTable getCreateSchedCalendar() {
        return createSchedCalendar;
    }

    public JButton getCreateSchedSaveBtn() {
        return createSchedSaveBtn;
    }

    public JButton getCreateSchedCancelBtn() {
        return createSchedCancelBtn;
    }

    public JComboBox<YearMonth> getEditScheduleAppointmentComboBox() {
        return editScheduleAppointmentComboBox;
    }

    public JTable getEditSchedCalendar() {
        return editSchedCalendar;
    }

    public JButton getEditSaveBtn() {
        return editSaveBtn;
    }

    public JButton getEditCancelBtn() {
        return editCancelBtn;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }

    public JTabbedPane getScheduleTabs() {
        return tabbedPane2; // create/edit tabs
    }
    public JLabel getWelcomeMsg() {
        return welcomeMsg;
    }

    public JTextPane getDetails() {
        return details;
    }

    public JTextPane getInfoDoc() {
        return infoDoc;
    }
    public JButton getEditName() {
        return editName;
    }

    public JComboBox<YearMonth> getAppointmentMonthComboBox() {
        return appointmentMonthComboBox;
    }

    public JLabel getAppointmentListLabel() {
        return appointmentListLabel;
    }

    public List<JCheckBox> getCreateSchedTimeCheckBoxes() {
        return createSchedTimeCheckBoxes;
    }

    public List<JCheckBox> getEditSchedTimeCheckBoxes() {
        return editSchedTimeCheckBoxes;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public JButton getRefreshAppointmentsButton() {
        return refreshAppointmentsButton;
    }

    public DefaultTableModel getDoctorAppointmentsModel() {
        return (DefaultTableModel) doctorAppointments.getModel();
    }
}


