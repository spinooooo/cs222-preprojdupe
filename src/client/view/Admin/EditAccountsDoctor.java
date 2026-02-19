package client.view.Admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EditAccountsDoctor extends JFrame {

    private JPanel mainPanel;
    private JPanel titleContainer;
    private JLabel title;
    private JTable doctorsListTable;
    private JLabel doctorslistlabel;
    private JButton makeActiveBtn;
    private JPanel actionContainer;
    private JButton makeInactiveBtn;
    private JButton goBackBtn;

    public EditAccountsDoctor() {
        super();

        setTitle("Edit Doctor Accounts");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(mainPanel);

        initTable();

        setVisible(true);
    }

    private void initTable() {
        doctorsListTable.setModel(new DefaultTableModel(
                new Object[]{"Doctor ID", "Name", "Specialization", "Status"}, 0
        ));
        doctorsListTable.getTableHeader().setReorderingAllowed(false);
        doctorsListTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    // ===== Getters (for controller) =====
    public JTable getDoctorsTable() {
        return doctorsListTable;
    }

    public JButton getMakeActiveBtn() {
        return makeActiveBtn;
    }

    public JButton getMakeInactiveBtn() {
        return makeInactiveBtn;
    }

    public JButton getGoBackBtn() {
        return goBackBtn;
    }

    public JLabel getTitleLabel() {
        return title;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
