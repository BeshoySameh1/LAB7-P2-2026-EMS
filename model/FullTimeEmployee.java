package model;

public class FullTimeEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    private double basicSalary;
    private double bonus;

    public FullTimeEmployee(int id, String fullName, int age,
                            Department department, String position,
                            double basicSalary, double bonus) {
        super(id, fullName, age, department, position);
        setBasicSalary(basicSalary);
        setBonus(bonus);
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        if (!Double.isFinite(basicSalary) || basicSalary < 0) {
            throw new IllegalArgumentException("Basic salary must be a non-negative number.");
        }
        this.basicSalary = basicSalary;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        if (!Double.isFinite(bonus) || bonus < 0) {
            throw new IllegalArgumentException("Bonus must be a non-negative number.");
        }
        this.bonus = bonus;
    }

    @Override
    public double calculateSalary() {
        return basicSalary + bonus;
    }

    @Override
    public EmployeeType getEmployeeType() {
        return EmployeeType.FULL_TIME;
    }

    @Override
    public String getSalaryDetails() {
        return "Basic: " + basicSalary + " EGP, Bonus: " + bonus + " EGP";
    }

}
