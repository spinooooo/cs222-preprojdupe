package client.view.Admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EditAccountsResidents extends JFrame {

    private JPanel mainPanel;
    private JPanel titleContainer;
    private JPanel tablePanel;
    private JLabel residentsListLabel;
    private JTable residentsListTable;
    private JPanel actionsContainer;
    private JButton makeActiveBtn;
    private JButton makeInactiveBtn;
    private JButton goBackBtn;
    private JButton makeDr;
    private JButton makeAdmin;

    public EditAccountsResidents() {
        super();

        setTitle("Edit Resident Accounts");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(mainPanel);

        initTable();

        setVisible(true);
    }

    private void initTable() {
        residentsListTable.setModel(new DefaultTableModel(
                new Object[]{"Resident ID", "Name", "Status"}, 0
        ));

        residentsListTable.getTableHeader().setReorderingAllowed(false);
        residentsListTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }


    // ===== Getters (for controller) =====
    public JTable getResidentsTable() {
        return residentsListTable;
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

    public JButton getMakeDrBtn() {
        return makeDr;
    }

    public JButton getMakeAdminBtn() {
        return makeAdmin;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
