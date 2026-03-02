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
    private JTextField surnameField;
    private JTextField givenNameField;
    private JTextField middleNameField;
    private JTextField dobField;
    private JRadioButton maleRadioButton;
    private JRadioButton femaleRadioButton;
    private JTextField addressField;
    private JTextField contactField;
    private JTextField passwordField;
    private ButtonGroup sexBtnGroup;

    public RegisterResident() {
        super();
        setTitle("Resident Registration");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initRadioButtons();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        // OPTIONAL but very useful for debugging .form property issues:
        surnameField.setEnabled(true); surnameField.setEditable(true); surnameField.setFocusable(true);
        givenNameField.setEnabled(true); givenNameField.setEditable(true); givenNameField.setFocusable(true);
        middleNameField.setEnabled(true); middleNameField.setEditable(true); middleNameField.setFocusable(true);
        dobField.setEnabled(true); dobField.setEditable(true); dobField.setFocusable(true);
        addressField.setEnabled(true); addressField.setEditable(true); addressField.setFocusable(true);
        contactField.setEnabled(true); contactField.setEditable(true); contactField.setFocusable(true);
    }

    private void initRadioButtons() {
        sexBtnGroup = new ButtonGroup();

        sexBtnGroup.add(maleRadioButton);
        sexBtnGroup.add(femaleRadioButton);

        maleRadioButton.setActionCommand("Male");
        femaleRadioButton.setActionCommand("Female");
    }


    public JButton getSubmitRegistrationButton() { return submitRegistrationButton; }

    public JButton getLoginButton() { return loginButton; }

    // Inside RegisterForm.java

    public String getSurname() { return surnameField.getText(); }
    public String getGivenName() { return givenNameField.getText(); }
    public String getMiddleInitial() { return middleNameField.getText(); }
    public String getDOB() { return dobField.getText(); }
    public String getGender() {
        if (sexBtnGroup.getSelection() == null)
            return null;
        return sexBtnGroup.getSelection().getActionCommand();
    }
    public String getAddress() { return addressField.getText(); }
    public String getPhone() { return contactField.getText(); }
    public String getPassword() { return passwordField.getText(); }
}
