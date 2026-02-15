package client.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrameClient extends JFrame {
    private JPanel mainPanel;

    // show appointments components
    private JTextField searchAppointmentField;
    private JComboBox columnFilterAppointmentsDropdown;
    private JCheckBox upcomingAppointmentsCheckBox;
    private JCheckBox completedAppointmentsCheckBox;
    private JCheckBox cancelledAppointmentsCheckBox;
    private JTable appointmentsTable;
    private JButton cancelAnAppointmentButton;
    private JButton removeAnAppointmentButton;

    // book appointments components
    private JComboBox purposeDropdown;
    private JComboBox dayDropdown;
    private JComboBox timeslotDropdown;
    private JTable schedulesTable;
    private JButton submitBookingButton;

    public MainFrameClient() {
        super();
        setTitle("Barangay Health Center Booking Appointments App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800,600);
        setLocationRelativeTo(null);

        initDropdowns();
        initTables();

        setContentPane(mainPanel);
        setVisible(true);
    }

    private void initDropdowns() {
        columnFilterAppointmentsDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "ID",
                "Date",
                "Time",
                "Doctor",
                "Purpose of Visit",
                "Status"
        }));
        purposeDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "General Checkup",
                "Vaccination",
                "Medical Certificate",
                "Prenatal Checkup",
                "Consultation"
        }));
        dayDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "Monday",
                "Tuesday",
                "Wednesday",
                "Thursday",
                "Friday",
                "Saturday"
        }));
        timeslotDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "9:00am-10:00am",
                "10:00am-11:00am",
                "11:00am-12:00am",
                "13:00am-14:00am",
                "14:00am-15:00am",
                "15:00am-16:00am",
                "16:00am-17:00am"
        }));
    }

    private void initTables() {
        String[] columnsAppointmentsTable = {
                "ID",
                "Date",
                "Time",
                "Doctor",
                "Purpose of Visit",
                "Status"
        };

        String[] columnsSchedulesTable = {
                "Date",
                "Doctor",
                "Capacity"
        };

        DefaultTableModel appointmentsTableMode = new DefaultTableModel(columnsAppointmentsTable, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        DefaultTableModel schedulesTableMode = new DefaultTableModel(columnsSchedulesTable, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentsTable.setModel(appointmentsTableMode);
        schedulesTable.setModel(schedulesTableMode);
    }

    public JButton getCancelAnAppointmentButton() {
        return cancelAnAppointmentButton;
    }

    public JButton getRemoveAnAppointmentButton() {
        return removeAnAppointmentButton;
    }

    public JButton getSubmitBookingButton() {
        return submitBookingButton;
    }

    public String getSearchAppointmentFieldText() {
        return searchAppointmentField.getText();
    }

    public boolean getUpcomingAppointmentsCheckBoxSelected() {
        return upcomingAppointmentsCheckBox.isSelected();
    }

    public boolean getCompletedAppointmentsCheckBoxSelected() {
        return completedAppointmentsCheckBox.isSelected();
    }

    public boolean getCancelledAppointmentsCheckBoxSelected() {
        return cancelledAppointmentsCheckBox.isSelected();
    }


}
