package ems.ui.panel;

import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Employee;
import model.EmployeeType;

public class DashboardPanel extends BasePanel{

    private JLabel welcomeLabel;
    private JLabel totalEmployeesLabel;
    private JLabel fullTimeLabel;
    private JLabel partTimeLabel;
    private JLabel departmentsLabel;
    private JLabel payrollLabel;

    public DashboardPanel(
            String username,
            EmployeeManager employeeManager,
            DepartmentManager departmentManager,
            Runnable onDataChanged) {

        super(employeeManager, departmentManager, onDataChanged);

        setLayout(new BorderLayout(10, 10));

        welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
                "Use the menu on the left to manage employees and departments.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        topPanel.add(subtitle, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        totalEmployeesLabel = createValueLabel();
        fullTimeLabel = createValueLabel();
        partTimeLabel = createValueLabel();
        departmentsLabel = createValueLabel();
        payrollLabel = createValueLabel();

        JPanel statsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Summary"));

        statsPanel.add(new JLabel("Total employees:"));
        statsPanel.add(totalEmployeesLabel);

        statsPanel.add(new JLabel("Full-time employees:"));
        statsPanel.add(fullTimeLabel);

        statsPanel.add(new JLabel("Part-time employees:"));
        statsPanel.add(partTimeLabel);

        statsPanel.add(new JLabel("Departments:"));
        statsPanel.add(departmentsLabel);

        statsPanel.add(new JLabel("Total monthly salaries:"));
        statsPanel.add(payrollLabel);

        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.add(statsPanel, BorderLayout.NORTH);

        add(statsWrapper, BorderLayout.CENTER);

        refresh();
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.BOLD, 14));

        return label;
    }

    @Override
    public void refresh() {

        int fullTime = 0;
        int partTime = 0;
        double totalSalaries = 0;

        for (Employee employee : employeeManager.getEmployees()) {

            if (employee.getEmployeeType() == EmployeeType.FULL_TIME) {
                fullTime++;
            } else {
                partTime++;
            }

            totalSalaries += employee.calculateSalary();
        }

        totalEmployeesLabel.setText(String.valueOf(fullTime + partTime));
        fullTimeLabel.setText(String.valueOf(fullTime));
        partTimeLabel.setText(String.valueOf(partTime));
        departmentsLabel.setText(
                String.valueOf(departmentManager.getDepartments().size()));
        payrollLabel.setText(String.format("%,.2f EGP", totalSalaries));
    }
}
