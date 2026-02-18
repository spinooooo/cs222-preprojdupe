package client.view.Admin;

import javax.swing.*;

public class MainFrameAdmin extends JFrame{
    private JPanel mainPanel;
    private JPanel textContainer;
    private JLabel text;
    private JTabbedPane Users;
    private JPanel DoctorsPane;
    private JPanel ResidentsPane;
    private JPanel drTextCont;
    private JLabel drText;
    private JPanel resTextCont;
    private JLabel resText;
    private JPanel HomePane;
    private JPanel listContainer;
    private JTextPane totalUsers;
    private JTable doctorsList;
    private JTable resList;
    private JPanel actionsDrContainer;
    private JButton editDoctor;
    private JButton deleteDr;
    private JPanel actionsResContainer;
    private JButton editRes;
    private JButton deleteRes;


    public MainFrameAdmin() {
        super();

        setTitle("Barangay Health Center Accounts Manager");
        setSize(800,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        setContentPane(mainPanel);

        setVisible(true);

        initTables();
    }

    private void initTables() {
        doctorsList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Doctor ID", "Name"}, 0
        ));

        resList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Resident ID", "Name"}, 0
        ));
    }

    public JTable getDoctorsTable() {
        return doctorsList;
    }

    public JTable getResidentsTable() {
        return resList;
    }

    public JTextPane getTotalUsersPane() {
        return totalUsers;
    }

    public JTabbedPane getUsersTabs() {
        return Users;
    }

    public JTable getDoctorsList() {
        return doctorsList;
    }

    public JTable getResList() {
        return resList;
    }

    public JTextPane getTotalUsers() {
        return totalUsers;
    }

}
