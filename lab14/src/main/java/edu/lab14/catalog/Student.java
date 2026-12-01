package edu.lab14.catalog;

/** Запись каталога студентов. */
public class Student {
    private final int id;
    private final String fullName;
    private final String group;
    private final double gpa;

    public Student(int id, String fullName, String group, double gpa) {
        this.id = id;
        this.fullName = fullName;
        this.group = group;
        this.gpa = gpa;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getGroup() { return group; }
    public double getGpa() { return gpa; }

    @Override
    public String toString() {
        return fullName + " (" + group + ", " + gpa + ")";
    }
}
