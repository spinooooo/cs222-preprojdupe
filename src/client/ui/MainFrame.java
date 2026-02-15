package client.ui;

import javax.swing.*;

public class MainFrame extends JFrame {
    private JPanel panel1;
    private JTabbedPane tabbedPane1;
    private JPanel contentPanel;

    public MainFrame() {
        super();
        setTitle("Barangay Health Center Booking Appointments App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800,600);
        setLocationRelativeTo(null);

        // TODO: Add other functions

        setVisible(true);
    }
}
