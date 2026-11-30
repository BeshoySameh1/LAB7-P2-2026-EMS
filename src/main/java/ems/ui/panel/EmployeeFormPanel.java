package ems.ui.panel;

import ems.manager.DepartmentManager;
import java.awt.GridLayout;
import javax.swing.*;
import model.Department;
import model.Employee;
import model.EmployeeType;
import model.FullTimeEmployee;
import model.PartTimeEmployee;

public class EmployeeFormPanel extends JPanel {

    private DepartmentManager departmentManager;

    private JTextField idField;
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<Department> departmentCombo;
    private JTextField positionField;

    private JComboBox<EmployeeType> typeCombo;
    private JLabel firstSalaryLabel;
    private JLabel secondSalaryLabel;
    private JTextField firstSalaryField;
    private JTextField secondSalaryField;

    public EmployeeFormPanel(DepartmentManager departmentManager) {

        this.departmentManager = departmentManager;

        setLayout(new GridLayout(0, 2, 8, 8));

        idField = new JTextField();
        idField.setEditable(false);

        nameField = new JTextField();
        ageField = new JTextField();

        departmentCombo = new JComboBox<>();
        refreshDepartments();

        departmentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Department) {
                    setText(((Department) value).getName());
                }

                return this;
            }
        });

        positionField = new JTextField();

        typeCombo = new JComboBox<>(EmployeeType.values());

        firstSalaryLabel = new JLabel();
        secondSalaryLabel = new JLabel();

        firstSalaryField = new JTextField();
        secondSalaryField = new JTextField();

        add(new JLabel("Employee ID:"));
        add(idField);

        add(new JLabel("Full Name:"));
        add(nameField);

        add(new JLabel("Age:"));
        add(ageField);

        add(new JLabel("Department:"));
        add(departmentCombo);

        add(new JLabel("Position:"));
        add(positionField);

        add(new JLabel("Employee Type:"));
        add(typeCombo);

        add(firstSalaryLabel);
        add(firstSalaryField);

        add(secondSalaryLabel);
        add(secondSalaryField);

        typeCombo.addActionListener(e -> onTypeChanged());

        updateSalaryLabels();
    }

    private void onTypeChanged() {

        firstSalaryField.setText("");
        secondSalaryField.setText("");

        updateSalaryLabels();
    }

    private void updateSalaryLabels() {

        EmployeeType type = (EmployeeType) typeCombo.getSelectedItem();

        if (type == EmployeeType.FULL_TIME) {
            firstSalaryLabel.setText("Basic Salary (EGP):");
            secondSalaryLabel.setText("Bonus (EGP):");
        } else {
            firstSalaryLabel.setText("Hourly Rate (EGP):");
            secondSalaryLabel.setText("Hours Worked:");
        }
    }

    public void refreshDepartments() {

        Department selected = (Department) departmentCombo.getSelectedItem();

        departmentCombo.removeAllItems();

        for (Department department : departmentManager.getDepartments()) {
            departmentCombo.addItem(department);
        }

        if (selected != null) {
            selectDepartment(selected.getId());
        }
    }

    private void selectDepartment(int departmentId) {

        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).getId() == departmentId) {
                departmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    public void setEmployeeId(int id) {
        idField.setText(String.valueOf(id));
    }

    public void loadEmployee(Employee employee) {

        idField.setText(String.valueOf(employee.getId()));
        nameField.setText(employee.getFullName());
        ageField.setText(String.valueOf(employee.getAge()));
        selectDepartment(employee.getDepartment().getId());
        positionField.setText(employee.getPosition());
        typeCombo.setSelectedItem(employee.getEmployeeType());

        if (employee instanceof FullTimeEmployee) {

            FullTimeEmployee fullTime = (FullTimeEmployee) employee;

            firstSalaryField.setText(
                    String.valueOf(fullTime.getBasicSalary()));

            secondSalaryField.setText(
                    String.valueOf(fullTime.getBonus()));

        } else if (employee instanceof PartTimeEmployee) {

            PartTimeEmployee partTime = (PartTimeEmployee) employee;

            firstSalaryField.setText(
                    String.valueOf(partTime.getHourlyRate()));

            secondSalaryField.setText(
                    String.valueOf(partTime.getHoursWorked()));
        }
    }

    public void clearForm() {

        nameField.setText("");
        ageField.setText("");
        positionField.setText("");
        typeCombo.setSelectedItem(EmployeeType.FULL_TIME);
        firstSalaryField.setText("");
        secondSalaryField.setText("");

        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
    }

    public boolean hasDepartments() {
        return departmentCombo.getItemCount() > 0;
    }

    public String getIdText() {
        return idField.getText();
    }

    public String getNameText() {
        return nameField.getText();
    }

    public String getAgeText() {
        return ageField.getText();
    }

    public String getDepartmentIdText() {

        Department department = (Department) departmentCombo.getSelectedItem();

        if (department == null) {
            return "";
        }

        return String.valueOf(department.getId());
    }

    public String getPositionText() {
        return positionField.getText();
    }

    public String getTypeText() {

        EmployeeType type = (EmployeeType) typeCombo.getSelectedItem();

        return type.name();
    }

    public String getBasicSalaryText() {
        return isFullTimeSelected() ? firstSalaryField.getText() : "";
    }

    public String getBonusText() {
        return isFullTimeSelected() ? secondSalaryField.getText() : "";
    }

    public String getHourlyRateText() {
        return isFullTimeSelected() ? "" : firstSalaryField.getText();
    }

    public String getHoursWorkedText() {
        return isFullTimeSelected() ? "" : secondSalaryField.getText();
    }

    private boolean isFullTimeSelected() {
        return typeCombo.getSelectedItem() == EmployeeType.FULL_TIME;
    }
}
