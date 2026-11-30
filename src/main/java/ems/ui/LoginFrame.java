package ems.ui;

import ems.auth.AuthService;
import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame{

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;

    private AuthService authService;
    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    public LoginFrame(
            AuthService authService,
            EmployeeManager employeeManager,
            DepartmentManager departmentManager) {

        this.authService = authService;
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;

        setTitle("Employee Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Employee Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel subtitle = new JLabel("Please log in to continue", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 8, 8));

        fieldsPanel.add(new JLabel("Username:"));
        fieldsPanel.add(usernameField);

        fieldsPanel.add(new JLabel("Password:"));
        fieldsPanel.add(passwordField);

        mainPanel.add(fieldsPanel, BorderLayout.CENTER);

        loginButton = new JButton("Login");
        exitButton = new JButton("Exit");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loginButton.addActionListener(e -> handleLogin());
        exitButton.addActionListener(e -> handleExit());

        getRootPane().setDefaultButton(loginButton);

        pack();
        setLocationRelativeTo(null);
    }

    private void handleLogin() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both username and password.",
                    "Login",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.authenticate(username, password)) {

            MainFrame mainFrame = new MainFrame(
                    username, authService, employeeManager, departmentManager);
            mainFrame.setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);

            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void handleExit() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
