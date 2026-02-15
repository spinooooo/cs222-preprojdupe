package client.ui;

import javax.swing.*;

public class MainFrameClient extends JFrame {
    private JPanel panel1;
    private JTabbedPane tabbedPane1;
    private JTextField textField1;
    private JComboBox comboBox1;
    private JCheckBox upcomingAppoinmentsCheckBox;
    private JCheckBox completedAppoinmentsCheckBox;
    private JCheckBox cancelledAppointmentsCheckBox;
    private JTable table1;
    private JButton cancelButton;
    private JPanel showAppointmentsPanel;
    private JPanel upperPanel;
    private JComboBox purposeDropdown;
    private JComboBox dayDropdown;
    private JComboBox timeslotDropdown;
    private JButton submitAppointmentButton;
    private JTable schedulesTable;

    public MainFrameClient() {
        super();
        setTitle("Barangay Health Center Booking Appointments App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800,600);
        setLocationRelativeTo(null);

        // TODO: Add other functions

        setVisible(true);
    }
}
