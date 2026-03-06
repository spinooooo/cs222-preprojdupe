package client.view;

import javax.swing.*;

public class RegisterAdmin extends JFrame {
    private JPanel panel1;
    private JButton submitRegistrationButton;
    private JButton loginButton;
    private JPasswordField passwordField1;
    private JTextField surnameField;
    private JTextField givenNameField;

    public RegisterAdmin() {
        super();
        setTitle("Register Admin");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public JButton getSubmitRegistrationButton() {
        return submitRegistrationButton;
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JPasswordField getPasswordField1() {
        return passwordField1;
    }

    public JTextField getSurnameField() {
        return surnameField;
    }

    public JTextField getGivenNameField() {
        return givenNameField;
    }
}
