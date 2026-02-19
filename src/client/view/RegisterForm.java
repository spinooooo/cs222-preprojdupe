package client.view;

import javax.swing.*;

public class RegisterForm extends JFrame {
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

    public RegisterForm() {
        super();
        setTitle("Resident Registration");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // Getters so RegisterController can see the buttons
    public JButton getSubmitRegistrationButton() { return submitRegistrationButton; }
    public JButton getLoginButton() { return loginButton; }

    // Update these in RegisterForm.java to match the XML tags
    public String getFullName() {
        // Combines Surname, Given Name, and MI into one string for the <name> tag
        return textField2.getText() + " " + textField3.getText() + " " + textField1.getText();
    }

    public String getContactNumber() {
        // Matches the <contact> tag in your XML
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
