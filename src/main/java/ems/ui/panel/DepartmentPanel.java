package ems.ui.panel;

import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import ems.validation.ValidationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Department;

public class DepartmentPanel extends BasePanel{

    private JTextField idField;
    private JTextField nameField;
    private JButton addButton;
    private JButton removeButton;

    private JTable departmentTable;
    private DefaultTableModel tableModel;

    public DepartmentPanel(
            EmployeeManager employeeManager,
            DepartmentManager departmentManager,
            Runnable onDataChanged) {

        super(employeeManager, departmentManager, onDataChanged);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Departments");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        idField = new JTextField(6);
        nameField = new JTextField(18);
        addButton = new JButton("Add Department");

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Department ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(addButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Employees"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        departmentTable = new JTable(tableModel);
        departmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(departmentTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        removeButton = new JButton("Remove Selected Department");
        buttonPanel.add(removeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> handleAdd());
        nameField.addActionListener(e -> handleAdd());
        removeButton.addActionListener(e -> handleRemove());

        refresh();
    }

    private void handleAdd() {

        try {

            departmentManager.addDepartment(idField.getText(), nameField.getText());

            showInfo("Department added successfully.");

            idField.setText("");
            nameField.setText("");

            if (onDataChanged != null) {
                onDataChanged.run();
            } else {
                refresh();
            }

        } catch (ValidationException e) {

            showError(e.getMessage());
        }
    }

    private void handleRemove() {

        int selectedRow = departmentTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a department to remove.");
            return;
        }

        String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        String name = String.valueOf(tableModel.getValueAt(selectedRow, 1));

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove the " + name + " department?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            departmentManager.removeDepartment(id);

            showInfo("Department removed successfully.");

            if (onDataChanged != null) {
                onDataChanged.run();
            } else {
                refresh();
            }

        } catch (ValidationException e) {

            showError(e.getMessage());
        }
    }

    @Override
    public void refresh() {

        tableModel.setRowCount(0);

        for (Department department : departmentManager.getDepartments()) {

            int employeeCount =
                    employeeManager.filterByDepartment(department.getId()).size();

            tableModel.addRow(new Object[]{
                department.getId(),
                department.getName(),
                employeeCount
            });
        }
    }
}
