package client.view.Admin;

import javax.swing.*;

public class MainFrameAdmin extends JFrame{
    private JPanel mainPanel;
    private JPanel textContainer;
    private JLabel text;
    private JTabbedPane Users;
    private JPanel DoctorsPane;
    private JPanel ResidentsPane;
    private JPanel drTextCont;
    private JLabel drText;
    private JTable doctorsList;
    private JPanel resTextCont;
    private JLabel resText;
    private JTable resList;
    private JPanel HomePane;
    private JPanel listContainer;
    private JTextPane totalUsers;


    public MainFrameAdmin() {
      super();

      setTitle("Admin");
      setContentPane(mainPanel);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setSize(800,600);
      setLocationRelativeTo(null);


    }
}
