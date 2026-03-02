package client.view;

import javax.swing.*;

public class RegisterDoctor extends JFrame {
    private JPanel panel1;
    private JButton submitRegistrationButton;
    private JButton loginButton;
    private JTextField surnameField;
    private JTextField givenNameField;
    private JTextField middleNameField;
    private JTextField dobField;
    private JRadioButton maleRadioButton;
    private JRadioButton femaleRadioButton;
    private JRadioButton doctorRadioButton;
    private JRadioButton dentistRadioButton;
    private JTextField addressField;
    private JTextField contactField;
    private JTextField passwordField;
    private ButtonGroup sexBtnGroup;
    private ButtonGroup specialtyBtnGroup;

    public RegisterDoctor() {
        super();
        setTitle("Doctor Registration");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initRadioButtons();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initRadioButtons() {
        sexBtnGroup = new ButtonGroup();
        specialtyBtnGroup = new ButtonGroup();

        sexBtnGroup.add(maleRadioButton);
        sexBtnGroup.add(femaleRadioButton);

        specialtyBtnGroup.add(doctorRadioButton);
        specialtyBtnGroup.add(dentistRadioButton);

        maleRadioButton.setActionCommand("Male");
        femaleRadioButton.setActionCommand("Female");

        doctorRadioButton.setActionCommand("Doctor");
        dentistRadioButton.setActionCommand("Dentist");
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JButton getSubmitRegistrationButton() {
        return submitRegistrationButton;
    }

    public String getSurname() {
        return surnameField.getText();
    }
    public String getGivenName() {
        return givenNameField.getText();
    }
    public String getMiddleInitial() {
        return middleNameField.getText();
    }
    public String getDOB() {
        return dobField.getText();
    }
    public String getAddress() {
        return addressField.getText();
    }
    public String getPhone() {
        return contactField.getText();
    }
    public String getGender() {
        if (sexBtnGroup.getSelection() == null)
            return null;
        return sexBtnGroup.getSelection().getActionCommand();
    }
    public String getSpecialty() {
        if (specialtyBtnGroup.getSelection() == null)
            return null;
        return specialtyBtnGroup.getSelection().getActionCommand();
    }
    public String getPassword() {
        return passwordField.getText();
    }
}
