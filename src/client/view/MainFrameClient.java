package client.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrameClient extends JFrame {
    private JPanel mainPanel;
    private String residentID;
    private DefaultTableModel appointmentsTableModel;
    private DefaultTableModel schedulesTableModel;

    // show appointments components
    private JTextField searchAppointmentField;
    private JComboBox<String> columnFilterAppointmentsDropdown;
    private JCheckBox upcomingAppointmentsCheckBox;
    private JCheckBox completedAppointmentsCheckBox;
    private JTable appointmentsTable;
    private JButton cancelAnAppointmentButton;
    private JButton clickToApplyFiltersButton;

    // book appointments components
    private JComboBox<String> purposeDropdown;
    private JTable schedulesTable;
    private JButton submitBookingButton;
    private JButton logoutButton;
    private JPanel homPanel;
    private JLabel resInfo;
    private JTextPane infoRes;
    private JButton editName;
    private JButton refreshSchedulesButton;
    private JButton refreshAppointmentButton;
    private JComboBox<String> dayDropdown;
    private JComboBox<String> timeslotDropdown;

    public MainFrameClient(String residentID) {
        super();
        setTitle("Barangay Health Center Booking Appointments App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600,400);
        setLocationRelativeTo(null);

        this.residentID = residentID;

        initTables();
        initDropdowns();
        setupMutuallyExclusiveStatusCheckBoxes();

        setContentPane(mainPanel);

        // Initialize logout button if not created by form designer
        if (logoutButton == null) {
            logoutButton = new JButton("Logout");
            // Add to a panel if mainPanel has a layout that supports it
            if (mainPanel.getLayout() instanceof java.awt.BorderLayout) {
                mainPanel.add(logoutButton, java.awt.BorderLayout.SOUTH);
            }
        }

        setVisible(true);
    }

    private void initDropdowns() {
        columnFilterAppointmentsDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "ID", "Date", "Time", "Doctor", "Service type"
        }));
        purposeDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "General Checkup", "Vaccination", "Medical Certificate", "Prenatal Checkup", "Consultation"
        }));

        // Populate the Day Sorter
        dayDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "All Days", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
        }));

        // Populate the Time Sorter
        timeslotDropdown.setModel(new DefaultComboBoxModel<>(new String[]{
                "All Times", "08:00 - 08:30", "08:30 - 09:00", "09:00 - 09:30",
                "09:30 - 10:00", "10:00 - 10:30", "10:30 - 11:00", "11:00 - 11:30",
                "13:00 - 13:30", "13:30 - 14:00", "14:00 - 14:30", "14:30 - 15:00",
                "15:00 - 15:30", "15:30 - 16:00", "16:00 - 16:30", "16:30 - 17:00"
        }));
    }

    private void initTables() {
        // 1. Headers for the "Show Appointments" tab
        String[] columnsAppointmentsTable = {
                "ID", "Date", "Time", "Doctor", "Service Type", "Status"
        };

        // 2. Headers for the "Book Appointment" tab (removing the 5)
        appointmentsTableModel = new DefaultTableModel(columnsAppointmentsTable, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentsTable.setModel(appointmentsTableModel);

        // This array defines your headers.
        // We added "Seats" back so people can see the available spots.
        // Match the controller: exactly 3 headers
        String[] columnsSchedulesTable = {"ID", "Date", "Timeslot", "Doctor", "Purpose"}; // Added Purpose

        schedulesTableModel = new DefaultTableModel(columnsSchedulesTable, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // CRITICAL: Attach the models to the actual JTables
        appointmentsTable.setModel(appointmentsTableModel);
        schedulesTable.setModel(schedulesTableModel);
    }

    public void setupMutuallyExclusiveStatusCheckBoxes() {
        JCheckBox[] boxes = {completedAppointmentsCheckBox, upcomingAppointmentsCheckBox};

        for (JCheckBox box : boxes) {
            box.addActionListener(e -> {
                if (box.isSelected()) {
                    // Disable all other checkboxes
                    for (JCheckBox other : boxes) {
                        if (other != box) {
                            other.setEnabled(false);
                            other.setSelected(false); // optional: uncheck others
                        }
                    }
                } else {
                    // Re-enable all checkboxes if none are selected
                    boolean anySelected = false;
                    for (JCheckBox b : boxes) {
                        if (b.isSelected()) {
                            anySelected = true;
                            break;
                        }
                    }
                    if (!anySelected) {
                        for (JCheckBox b : boxes) {
                            b.setEnabled(true);
                        }
                    }
                }
            });
        }
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(mainPanel, message);
    }

    public boolean showConfirmPrompt(String message) {
        int choice = JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }

    public void resetBookingFields() {
        purposeDropdown.setSelectedIndex(0);
        // Add these back so the UI stays in sync with the 'All Days' logic
        dayDropdown.setSelectedIndex(0);
        timeslotDropdown.setSelectedIndex(0);

        if (schedulesTableModel != null) {
            schedulesTableModel.setRowCount(0);
        }
    }

    public JButton getRefreshAppointmentsButton() {
        return refreshAppointmentButton;
    }

    public JComboBox<String> getDayDropdown() {
        return dayDropdown;
    }

    public JComboBox<String> getPurposeDropdown() {
        return purposeDropdown;
    }

    public JComboBox<String> getTimeslotDropdown() {
        return timeslotDropdown;
    }


    public String getResidentID() {
        return residentID;
    }

    public JTable getAppointmentsTable() {
        return appointmentsTable;
    }

    public JTable getSchedulesTable() {
        return schedulesTable;
    }

    public DefaultTableModel getAppointmentsTableModel() {
        return appointmentsTableModel;
    }

    public DefaultTableModel getSchedulesTableModel() {
        return schedulesTableModel;
    }

    public JButton getCancelAnAppointmentButton() {
        return cancelAnAppointmentButton;
    }

    public JButton getSubmitBookingButton() {
        return submitBookingButton;
    }
    public JButton getRefreshSchedulesButton() {
        return refreshSchedulesButton;
    }

    public JTextField getSearchAppointmentField() {
        return searchAppointmentField;
    }

    public String getSearchAppointmentFieldText() {
        return searchAppointmentField.getText();
    }

    public String getPurposeDropdownText() {
        return purposeDropdown.getSelectedItem().toString();
    }

    public JComboBox<String> getColumnFilterAppointmentsDropdown() {
        return columnFilterAppointmentsDropdown;
    }

    public JCheckBox getUpcomingAppointmentsCheckBox() {
        return upcomingAppointmentsCheckBox;
    }

    public JCheckBox getCompletedAppointmentsCheckBox() {
        return completedAppointmentsCheckBox;
    }


    public boolean getUpcomingAppointmentsCheckBoxSelected() {
        return upcomingAppointmentsCheckBox.isSelected();
    }

    public boolean getCompletedAppointmentsCheckBoxSelected() {
        return completedAppointmentsCheckBox.isSelected();
    }
    public JButton getLogoutButton() {
        return logoutButton;
    }
    public JTextPane getInfoRes() {
        return infoRes;
    }

    public JButton getEditName() {
        return editName;
    }

    public JButton getClickToApplyFiltersButton() {
        return clickToApplyFiltersButton;
    }
}
