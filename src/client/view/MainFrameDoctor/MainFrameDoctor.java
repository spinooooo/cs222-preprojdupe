package client.view.MainFrameDoctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class MainFrameDoctor extends JFrame {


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
    private JComboBox<String> createSchedDate;
    private JTable createSchedCalendar;
    private JComboBox<String> editDate;
    private JTable editSchedCalendar;
    private JComboBox appointmentDate;
    private JList namesList;
    private JList dateList;
    private JPanel createSchedContainer;
    private JPanel schedTxtContainer;
    private JPanel createSchedDateContainer;
    private JPanel editSchedContainer;
    private JPanel editTxtContainer;
    private JPanel editDateContainer;
    private JLabel createSchedTxt;
    private JLabel editSchedTxt;
    private JButton createSchedSaveBtn;
    private JButton createSchedCancelBtn;
    private JPanel CreateActionsContainer;
    private JPanel createSchedSaveBtnContainer;
    private JPanel createSchedCancelBtnContainer;
    private JPanel createCalendarContainer;
    private JScrollPane scrollPane1;
    private JTextPane Notice;
    private JPanel editCalendarContainer;
    private JScrollPane scrollPane2;
    private JPanel editActionsContainer;
    private JPanel editSaveBtnContainer;
    private JButton editSaveBtn;
    private JButton editCancelBtn;
    private JTextPane pleaseClickTheDayTextPane;
    private JPanel listContainer;
    private JPanel resTxtContainer;
    private JPanel appointmentDateContainer;
    private JPanel appointmentListContainer;
    private JPanel listsContainers;
    private JLabel welcomeMsg;
    private JTextPane infoDoc;
    private JLabel docInfo;
    private JButton editName;
    private JButton editSpecialization;
    private JPanel timeSlotPanel;
    private JTextPane details;
    private JLabel appointmentListLabel;

    private List<JCheckBox> timeCheckBoxes = new ArrayList<>();

    public MainFrameDoctor() {
        super();

        setTitle("Doctor Management System");
        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setSize(800,600);
        setLocationRelativeTo(null);
        pack();
        tabbedPane1.setSelectedIndex(1);
        tabbedPane2.setSelectedIndex(0);

        initializeMonths();
        initializeTables();
        setUpTimeSlots();


        // Initialize logout button if not created by the form designer
        if (logoutButton == null) {
            logoutButton = new JButton("Logout");
            logoutButton.setFont(new Font("Franklin Gothic Book", Font.PLAIN, 18));
            homePanel.add(logoutButton, BorderLayout.SOUTH);
        }

        setVisible(true);
    }

    private void initializeMonths() {
        String[] months = {
                "January 2026","February 2026","March 2026",
                "April 2026","May 2026","June 2026",
                "July 2026","August 2026","September 2026",
                "October 2026","November 2026","December 2026"
        };

        createSchedDate.setModel(new DefaultComboBoxModel<>(months));
        editDate.setModel(new DefaultComboBoxModel(months));

    }

    private void setUpTimeSlots() {
        // 1. Force the panel to use a simple FlowLayout or BoxLayout
        // This ignores the IntelliJ GridLayoutManager for this panel
        timeSlotPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        String[] times = {
                "8:00 AM - 9:00 AM", "9:00 - 10:00 AM", "10:00 AM", "11:00 AM",
                "1:00 PM", "2:00 PM", "3:00 PM", "4:00 PM"
        };

        for (String time : times) {
            JCheckBox box = new JCheckBox(time);
            box.setFont(new Font("Arial", Font.PLAIN, 12));

            box.setForeground(Color.BLACK);
            box.setOpaque(false);
            timeCheckBoxes.add(box);

            // 2. Now you can just add it normally!
            timeSlotPanel.add(box);
        }

        timeSlotPanel.revalidate();
        timeSlotPanel.repaint();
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

        generateCalendar(model1, YearMonth.of(2026,1));
        generateCalendar(model2, YearMonth.of(2026,1));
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

    public JComboBox getCreateSchedDate() {
        return createSchedDate;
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

    public JComboBox getEditDate() {
        return editDate;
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrameDoctor::new);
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

    public JButton getEditSpecialization() {
        return editSpecialization;
    }

    public JComboBox getAppointmentDate() {
        return appointmentDate;
    }

    public JList getNamesList() {
        return namesList;
    }

    public JList getDateList() {
        return dateList;
    }

    public JLabel getAppointmentListLabel() {
        return appointmentListLabel;
    }

    public List<JCheckBox> getTimeCheckBoxes() {
        return timeCheckBoxes;
    }
}


