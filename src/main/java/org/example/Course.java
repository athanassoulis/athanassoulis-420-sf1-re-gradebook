package org.example;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.example.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Course {
    @Getter private static int nextId = 1;

    @EqualsAndHashCode.Include @Getter(AccessLevel.NONE)
    private final int courseNumber;
    private String courseId;
    private String courseName;
    @Setter private double credits;
    private Department department;
    private final List<Assignment> assignments = new ArrayList<>();
    private final List<Student> registeredStudents = new ArrayList<>();
    private final List<Integer> finalScores = new ArrayList<>();

    public Course(String courseName, double credits, Department department) {
        if (nextId > 99) {
            throw new IllegalStateException("All two-digit course numbers have been used.");
        }
        this.courseNumber = nextId;
        setDepartment(department);
        nextId++;
        setCourseName(courseName);
        this.credits = credits;
    }

    public void setCourseName(String courseName) {
        this.courseName = Util.toTitleCase(courseName);
    }

    public void setDepartment(Department department) {
        if (department == null || department.getDepartmentId() == null) {
            throw new IllegalArgumentException("A course requires a department with an ID.");
        }
        this.department = department;
        this.courseId = String.format(Locale.ROOT, "C-%s-%02d", department.getDepartmentId(), courseNumber);
    }

    public List<Assignment> getAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    public List<Student> getRegisteredStudents() {
        return Collections.unmodifiableList(registeredStudents);
    }

    public List<Integer> getFinalScores() {
        calcStudentsAverage();
        return Collections.unmodifiableList(new ArrayList<>(finalScores));
    }

    public boolean registerStudent(Student student) {
        if (student == null || registeredStudents.contains(student)) {
            return false;
        }
        registeredStudents.add(student);
        student.addRegisteredCourse(this);
        for (Assignment assignment : assignments) {
            assignment.addStudentSlot();
        }
        finalScores.add(null);
        return true;
    }

    boolean removeStudent(Student student) {
        int index = registeredStudents.indexOf(student);
        if (index < 0) {
            return false;
        }
        registeredStudents.remove(index);
        student.removeRegisteredCourse(this);
        for (Assignment assignment : assignments) {
            assignment.removeStudentSlot(index);
        }
        finalScores.remove(index);
        return true;
    }

    public boolean addAssignment(String assignmentName, double weight) {
        Assignment assignment = new Assignment(assignmentName, weight);
        for (int i = 0; i < registeredStudents.size(); i++) {
            assignment.addStudentSlot();
        }
        assignments.add(assignment);
        return true;
    }

    public boolean isAssignmentWeightValid() {
        double total = 0.0;
        for (Assignment assignment : assignments) {
            double weight = assignment.getWeight();
            if (weight < 0 || weight > 100) {
                return false;
            }
            total += weight;
        }
        return Math.abs(total - 100.0) < 0.0000001;
    }

    public int[] calcStudentsAverage() {
        int[] averages = new int[registeredStudents.size()];
        boolean weightsValid = isAssignmentWeightValid();
        for (int i = 0; i < averages.length; i++) {
            Integer score = weightsValid ? weightedScoreFor(i) : null;
            finalScores.set(i, score);
            averages[i] = score == null ? -1 : score;
        }
        return averages;
    }

    private Integer weightedScoreFor(int studentIndex) {
        double weightedTotal = 0.0;
        for (Assignment assignment : assignments) {
            Integer score = assignment.getScores().get(studentIndex);
            if (score == null) {
                return null;
            }
            weightedTotal += score * assignment.getWeight();
        }
        return (int) Math.round(weightedTotal / 100.0);
    }

    public void generateScores() {
        for (Assignment assignment : assignments) {
            assignment.generateRandomScore();
        }
        calcStudentsAverage();
    }

    String registrationSummary() {
        return courseId + " | " + courseName + " | " + department.getDepartmentName();
    }

    public String toSimplifiedString() {
        return registrationSummary() + " | " + credits + " credits";
    }

    @Override
    public String toString() {
        StringJoiner students = new StringJoiner(", ", "[", "]");
        for (Student student : registeredStudents) {
            students.add(student.toSimplifiedString());
        }
        return "Course{courseId=" + courseId + ", courseName=" + courseName + ", credits=" + credits
                + ", departmentName=" + department.getDepartmentName() + ", assignments=" + assignments
                + ", registeredStudents=" + students + "}" + System.lineSeparator()
                + "Assignment weights valid: " + isAssignmentWeightValid();
    }
}
