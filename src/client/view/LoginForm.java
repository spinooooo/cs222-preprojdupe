package client.view;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private JPanel panel1;
    private JButton loginButton;
    private JButton registerResidentButton;
    private JTextField textField1;
    private JPasswordField passwordField1;
    private JButton registerDoctorButton;
    private JButton registerAsAdminButton;

    public LoginForm() {
        super();

        setTitle("Barangay Health Center Login");
        setMinimumSize(new Dimension(400, 300));
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(panel1);

        setVisible(true);
    }

    public String getUserId() {
        return textField1.getText();
    }

    public String getPassword() {
        return new String(passwordField1.getPassword());
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JButton getRegisterResidentButton() {
        return registerResidentButton;
    }

    public JButton getRegisterDoctorButton() {
        return registerDoctorButton;
    }

    public JButton getRegisterAsAdminButton() {
        return registerAsAdminButton;
    }
}
