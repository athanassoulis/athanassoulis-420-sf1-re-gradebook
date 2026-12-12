package org.example;

/** Runs the gradebook example. */
public class Main {
    /**
     * Creates the sample course and prints generated scores.
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        Department department = new Department("computer science");
        Course programming = new Course("programming 1", 3, department);
        Address address = new Address(100, "College Street", "Montréal", Province.QC, "h4l3x9");
        Student ethan = new Student("ethan collins", Gender.MALE, address, department);
        Student lucas = new Student("lucas bennett", Gender.MALE, address, department);
        Student ava = new Student("ava harrington", Gender.FEMALE, address, department);
        programming.addAssignment("Assignment01", 10);
        programming.addAssignment("Assignment02", 10);
        programming.addAssignment("Assignment03", 10);
        programming.addAssignment("Exam01", 30);
        programming.addAssignment("Exam02", 40);
        ethan.registerCourse(programming);
        programming.registerStudent(lucas);
        ava.registerCourse(programming);
        programming.generateScores();
        programming.displayScores();
    }
}
