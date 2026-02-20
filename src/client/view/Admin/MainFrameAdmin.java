package client.view.Admin;

import javax.swing.*;
import java.awt.*;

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
    public JButton editDoctor;
    public JButton deleteDr;
    private JPanel actionsResContainer;
    public JButton editRes;
    public JButton deleteRes;
    private JButton logoutbtn;


    public MainFrameAdmin() {
        super();

        setTitle("Barangay Health Center Accounts Manager");
        setMinimumSize(new Dimension(800, 300));
        setSize(800,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        setContentPane(mainPanel);
        pack();

        setVisible(true);

        initTables();
    }

    private void initTables() {
        doctorsList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Doctor ID", "Name", "Specialization", "Status"}, 0
        ));

        resList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Resident ID", "Name", "Status"}, 0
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

    public JButton getEditDoctor() {
        return editDoctor;
    }

    public JButton getDeleteDr() {
        return deleteDr;
    }

    public JButton getEditRes() {
        return editRes;
    }

    public JButton getDeleteRes() {
        return deleteRes;
    }

    public JButton getLogoutbtn() {
        return logoutbtn;
    }
}
