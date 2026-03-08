package client.view.Admin;

import javax.swing.*;
import java.awt.*;

public class MainFrameAdmin extends JFrame{
    private JPanel mainPanel;
    private JPanel textContainer;
    private JLabel text;
    private JTabbedPane Users;
    private JPanel UsersPane;
    private JPanel HomePane;
    private JPanel listContainer;
    private JTextPane totalUsers;
    private JTable doctorsList;
    private JPanel actionsDrContainer;
    public JButton editDoctor;
    public JButton deleteDr;
    public JButton editRes;
    public JButton deleteRes;
    private JButton logoutbtn;
    private JPanel PendingUsers;
    private JTabbedPane PannedUsers;
    private JPanel DoctorUsers;
    private JPanel ResidentUsers;
    private JTable residenstList;
    private JTable penUsersList;
    private JButton approveBtn;
    private JTextPane adminName;
    private JButton createNewAdminAccountButton;


    public MainFrameAdmin() {
        super();

        setTitle("Barangay Health Center Accounts Manager");
        setMinimumSize(new Dimension(800, 300));
        setSize(800,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        setContentPane(mainPanel);
        pack();

        // Initialize missing buttons if not created by form designer
        if (editRes == null) {
            editRes = new JButton("Edit Account");
            editRes.setBackground(new java.awt.Color(-10197916));
        }
        if (deleteRes == null) {
            deleteRes = new JButton("Delete Account");
            deleteRes.setBackground(new java.awt.Color(-5762034));
        }

        setVisible(true);

        initTables();
    }

    private void initTables() {
        doctorsList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Doctor ID", "Name", "Specialization", "Status"}, 0
        ));

        residenstList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"Resident ID", "Name", "Status"}, 0
        ));

        penUsersList.setModel(new javax.swing.table.DefaultTableModel(
                new Object[]{"User Type", "ID", "Name", "Specialization", "Status"}, 0
        ));
    }

    public JTable getDoctorsTable() {
        return doctorsList;
    }

    public JTable getResidentsTable() {
        return residenstList;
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
        return residenstList;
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
    public JTable getPendingUsersTable() {
        return penUsersList;
    }

    public JButton getApproveBtn() {
        return approveBtn;
    }

    public JButton getCreateNewAdminAccountButton() {
        return createNewAdminAccountButton;
    }

    public JTabbedPane getPannedUsers() {
        return PannedUsers;
    }
}
