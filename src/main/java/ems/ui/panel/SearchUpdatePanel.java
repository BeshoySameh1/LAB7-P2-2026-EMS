package ems.ui.panel;

import ems.manager.DepartmentManager;
import ems.manager.EmployeeManager;
import ems.ui.table.EmployeeTableModel;
import ems.validation.ValidationException;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import java.util.List;
import model.Employee;

public class SearchUpdatePanel extends BasePanel{

    private JComboBox<String> searchTypeCombo;
    private JTextField searchField;
    private JButton searchButton;
    private JButton showAllButton;

    private JTable resultsTable;
    private EmployeeTableModel tableModel;

    private EmployeeFormPanel form;
    private JButton updateButton;

    private Integer selectedEmployeeId;

    public SearchUpdatePanel(
            EmployeeManager employeeManager,
            DepartmentManager departmentManager,
            Runnable onDataChanged) {

        super(employeeManager, departmentManager, onDataChanged);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Search & Update");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchTypeCombo = new JComboBox<>(
            new String[]{"ID", "Name", "Department"}
        );

        searchField = new JTextField(20);

        searchButton = new JButton("Search");
        showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new EmployeeTableModel();

        resultsTable = new JTable(tableModel);

        resultsTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(resultsTable), BorderLayout.CENTER);

        form = new EmployeeFormPanel(departmentManager);

        updateButton = new JButton("Update Employee");

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        bottomPanel.add(form, BorderLayout.CENTER);
        bottomPanel.add(updateButton, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        form.setVisible(false);
        updateButton.setEnabled(false);

        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelected();
            }
        });

        updateButton.addActionListener(e -> handleUpdate());
        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        showAllButton.addActionListener(e -> refresh());

        refresh();
    }

    private void handleSearch() {

        String searchType = (String) searchTypeCombo.getSelectedItem();
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            showError("Please enter a value to search for.");
            return;
        }

        List<Employee> results;
        results = new ArrayList<>();

        try {

        switch (searchType) {

            case "ID":

                Employee employee = employeeManager.searchById(searchText);

                if (employee != null) {
                    results.add(employee);
                }
                break;

                case "Name":

                    results = searchByName(searchText);

                    break;

                case "Department":

                    results = employeeManager.filterByDepartment(searchText);

                    break;
            }

            tableModel.setEmployees(results);

            if (results.isEmpty()) {
                showInfo("No matching employee found.");
            }

        } catch (ValidationException e) {

            showError(e.getMessage());
        }
    }

    private List<Employee> searchByName(String name) {

        List<Employee> results = new ArrayList<>();
        String text = name.toLowerCase();

        for (Employee employee : employeeManager.getEmployees()) {
            if (employee.getFullName().toLowerCase().contains(text)) {
                results.add(employee);
            }
        }

        return results;
    }

    private void handleRowSelected() {

        int selectedRow = resultsTable.getSelectedRow();

        if (selectedRow == -1) {
            selectedEmployeeId = null;
            form.setVisible(false);
            updateButton.setEnabled(false);
            return;
        }

        int modelRow = resultsTable.convertRowIndexToModel(selectedRow);

        Employee employee = tableModel.getEmployeeAt(modelRow);

        selectedEmployeeId = employee.getId();

        form.refreshDepartments();
        form.loadEmployee(employee);

        form.setVisible(true);
        updateButton.setEnabled(true);

        revalidate();
        repaint();
    }

    private void handleUpdate() {

        if (selectedEmployeeId == null) {
            showError("Please select an employee first.");
            return;
        }

        try {

            Employee selectedEmployee = employeeManager.searchById(
                    String.valueOf(selectedEmployeeId));

            employeeManager.updateEmployee(
                    selectedEmployee,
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

            showInfo("Employee updated successfully.");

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

        tableModel.setEmployees(employeeManager.getEmployees());

        selectedEmployeeId = null;

        form.refreshDepartments();
        form.setVisible(false);
        updateButton.setEnabled(false);

        resultsTable.clearSelection();
     }
}
