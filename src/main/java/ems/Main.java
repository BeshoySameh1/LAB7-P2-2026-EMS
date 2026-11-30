package ems;

import ems.auth.AuthService;
import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import ems.ui.LoginFrame;
import ems.validation.ValidationException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    private static final String[][] DEFAULT_DEPARTMENTS = {
        {"1", "IT"},
        {"2", "Human Resources"},
        {"3", "Finance"},
        {"4", "Marketing"},
        {"5", "Sales"}
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {

        DepartmentManager departmentManager;
        EmployeeManager employeeManager;

        try {

            departmentManager = new DepartmentManager();
            employeeManager = new EmployeeManager(departmentManager);

        } catch (IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage()
                            + "\n\nThe data files in the 'data' folder could not be read."
                            + "\nMove or delete them to start with empty data.",
                    "Data Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (departmentManager.getDepartments().isEmpty()) {
            addDefaultDepartments(departmentManager);
        }

        LoginFrame loginFrame = new LoginFrame(
                new AuthService(), employeeManager, departmentManager);
        loginFrame.setVisible(true);
    }

    private static void addDefaultDepartments(DepartmentManager departmentManager) {

        try {

            for (String[] department : DEFAULT_DEPARTMENTS) {
                departmentManager.addDepartment(department[0], department[1]);
            }

        } catch (ValidationException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Could not create the default departments: " + e.getMessage(),
                    "Data Error",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
