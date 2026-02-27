package client.view;

import javax.swing.*;

public class RegisterResident extends JFrame {
    private JPanel panel1;
    private JButton submitRegistrationButton;
    private JButton loginButton;
    private JPanel nameFieldPanel;
    private JPanel dobPanel;
    private JPanel allFieldsPanel;
    private JPanel genderPanel;
    private JPanel addressPanel;
    private JPanel contactsPanel;
    private JTextField textField1;
    private JTextField textField2;
    private JTextField textField3;
    private JTextField textField4;
    private JRadioButton maleRadioButton;
    private JRadioButton femaleRadioButton;
    private JTextField textField5;
    private JTextField textField6;

    public RegisterResident() {
        super();
        setTitle("Resident Registration");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        // OPTIONAL but very useful for debugging .form property issues:
        textField1.setEnabled(true); textField1.setEditable(true); textField1.setFocusable(true);
        textField2.setEnabled(true); textField2.setEditable(true); textField2.setFocusable(true);
        textField3.setEnabled(true); textField3.setEditable(true); textField3.setFocusable(true);
        textField4.setEnabled(true); textField4.setEditable(true); textField4.setFocusable(true);
        textField5.setEnabled(true); textField5.setEditable(true); textField5.setFocusable(true);
        textField6.setEnabled(true); textField6.setEditable(true); textField6.setFocusable(true);
    }


    public JButton getSubmitRegistrationButton() { return submitRegistrationButton; }
    public JButton getLoginButton() { return loginButton; }

    public String getFullName() {
        return textField2.getText() + " " + textField3.getText() + " " + textField1.getText();
    }

    public String getContactNumber() {

        return textField6.getText();
    }

    // Inside RegisterForm.java
    public String getSurname() { return textField1.getText(); }
    public String getGivenName() { return textField2.getText(); }
    public String getMiddleInitial() { return textField3.getText(); }
    public String getDOB() { return textField4.getText(); }
    public String getGender() {
        return maleRadioButton.isSelected() ? "Male" : "Female";
    }
    public String getAddress() { return textField5.getText(); }
    public String getPhone() { return textField6.getText(); }
}
