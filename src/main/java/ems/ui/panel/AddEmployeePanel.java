package ems.ui.panel;

import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import ems.validation.ValidationException;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Employee;

public class AddEmployeePanel extends BasePanel{

    private EmployeeFormPanel form;
    private JButton addButton;
    private JButton clearButton;

    public AddEmployeePanel(
            EmployeeManager employeeManager,
            DepartmentManager departmentManager,
            Runnable onDataChanged) {

        super(employeeManager, departmentManager, onDataChanged);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Add Employee");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        add(title, BorderLayout.NORTH);

        form = new EmployeeFormPanel(departmentManager);
        form.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.add(form, BorderLayout.NORTH);

        add(formWrapper, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        addButton = new JButton("Add Employee");
        clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> handleAdd());
        clearButton.addActionListener(e -> form.clearForm());

        refresh();
    }

    private void handleAdd() {

        if (!form.hasDepartments()) {
            showError("Please add a department first from the Departments page.");
            return;
        }

        try {

            employeeManager.addEmployee(
                    form.getIdText(),
                    form.getNameText(),
                    form.getAgeText(),
                    form.getDepartmentIdText(),
                    form.getPositionText(),
                    form.getTypeText(),
                    form.getBasicSalaryText(),
                    form.getBonusText(),
                    form.getHourlyRateText(),
                    form.getHoursWorkedText()
            );

            showInfo("Employee added successfully!");

            form.clearForm();

            if (onDataChanged != null) {
                onDataChanged.run();
            } else {
                refresh();
            }

        } catch (ValidationException e) {

            showError(e.getMessage());
        }
    }

    private int nextEmployeeId() {

        int maxId = 0;

        for (Employee employee : employeeManager.getEmployees()) {
            if (employee.getId() > maxId) {
                maxId = employee.getId();
            }
        }

        return maxId + 1;
    }

    @Override
    public void refresh() {

        form.refreshDepartments();
        form.setEmployeeId(nextEmployeeId());
    }
}
