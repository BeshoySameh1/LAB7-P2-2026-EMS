package ems.ui;

import ems.auth.AuthService;
import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import ems.ui.panel.AddEmployeePanel;
import ems.ui.panel.BasePanel;
import ems.ui.panel.DashboardPanel;
import ems.ui.panel.DepartmentPanel;
import ems.ui.panel.SearchUpdatePanel;
import ems.ui.panel.ViewEmployeesPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

public class MainFrame extends JFrame{

    public static final String DASHBOARD = "Dashboard";
    public static final String ADD_EMPLOYEE = "Add Employee";
    public static final String VIEW_EMPLOYEES = "View Employees";
    public static final String SEARCH_UPDATE = "Search & Update";
    public static final String DEPARTMENTS = "Departments";

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, BasePanel> panels;
    private List<JToggleButton> navButtons;
    private JButton logoutButton;

    private AuthService authService;
    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    public MainFrame(
            String username,
            AuthService authService,
            EmployeeManager employeeManager,
            DepartmentManager departmentManager) {

        this.authService = authService;
        this.employeeManager = employeeManager;
        this.departmentManager = departmentManager;

        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 650));

        Runnable onDataChanged = this::refreshAll;

        panels = new LinkedHashMap<>();
        panels.put(DASHBOARD, new DashboardPanel(
                username, employeeManager, departmentManager, onDataChanged));
        panels.put(ADD_EMPLOYEE, new AddEmployeePanel(
                employeeManager, departmentManager, onDataChanged));
        panels.put(VIEW_EMPLOYEES, new ViewEmployeesPanel(
                employeeManager, departmentManager, onDataChanged));
        panels.put(SEARCH_UPDATE, new SearchUpdatePanel(
                employeeManager, departmentManager, onDataChanged));
        panels.put(DEPARTMENTS, new DepartmentPanel(
                employeeManager, departmentManager, onDataChanged));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        for (Map.Entry<String, BasePanel> entry : panels.entrySet()) {
            contentPanel.add(entry.getValue(), entry.getKey());
        }

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        sidebar.setPreferredSize(new Dimension(190, 0));

        JLabel appName = new JLabel("EMS");
        appName.setFont(new Font("Arial", Font.BOLD, 24));
        appName.setBorder(BorderFactory.createEmptyBorder(0, 5, 15, 0));

        JPanel navPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        navButtons = new ArrayList<>();
        ButtonGroup navGroup = new ButtonGroup();

        for (String name : panels.keySet()) {
            JToggleButton button = new JToggleButton(name);
            button.setFocusable(false);
            button.addActionListener(e -> showPanel(name));
            navGroup.add(button);
            navButtons.add(button);
            navPanel.add(button);
        }

        JPanel navWrapper = new JPanel(new BorderLayout());
        navWrapper.add(navPanel, BorderLayout.NORTH);

        logoutButton = new JButton("Logout");
        logoutButton.setFocusable(false);
        logoutButton.addActionListener(e -> logout());

        sidebar.add(appName, BorderLayout.NORTH);
        sidebar.add(navWrapper, BorderLayout.CENTER);
        sidebar.add(logoutButton, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        showPanel(DASHBOARD);

        pack();
        setLocationRelativeTo(null);
    }

    public void showPanel(String name) {

        BasePanel panel = panels.get(name);

        if (panel == null) {
            return;
        }

        panel.refresh();
        cardLayout.show(contentPanel, name);

        for (JToggleButton button : navButtons) {

            boolean current = button.getText().equals(name);

            button.setSelected(current);
            button.setFont(button.getFont().deriveFont(
                    current ? Font.BOLD : Font.PLAIN));
        }
    }

    public void refreshAll() {

        for (BasePanel panel : panels.values()) {
            panel.refresh();
        }
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        dispose();

        LoginFrame loginFrame = new LoginFrame(
                authService, employeeManager, departmentManager);
        loginFrame.setVisible(true);
    }
}
