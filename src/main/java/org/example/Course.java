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

    @Getter
    private static int nextId = 1;

    @EqualsAndHashCode.Include
    @Getter(AccessLevel.NONE)
    private final int courseNumber;
    private String courseId;
    private String courseName;

    @Setter
    private double credits;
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

    /**
     * Returns the roster in score-slot order.
     *
     * @return a read-only view of the roster
     */
    public List<Student> getRegisteredStudents() {
        return Collections.unmodifiableList(registeredStudents);
    }

    /**
     * Recalculates the finals and returns a snapshot.
     *
     * @return a read-only list with null for each pending final
     */
    public List<Integer> getFinalScores() {
        calcStudentsAverage();
        return Collections.unmodifiableList(new ArrayList<>(finalScores));
    }

    /**
     * Adds the student, links the course to them and appends their score slots.
     *
     * @param student the student to enroll
     * @return true if the student was added
     */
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

    /**
     * Removes the student and the matching score slot from every assessment.
     *
     * @param student the student to remove
     * @return true if the student was removed
     */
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
        for (Student student : registeredStudents) {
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

    /**
     * Updates the final grades in roster order.
     *
     * @return the rounded weighted finals, using -1 for pending grades
     */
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

    /** Prints assignment scores, student finals and assignment averages. */
    public void displayScores() {
        System.out.print(formatScoreTable());
    }

    /** Builds the grade table for the current roster. */
    String formatScoreTable() {
        calcStudentsAverage();
        StringBuilder table = new StringBuilder();
        String newLine = System.lineSeparator();
        int nameWidth = 14;
        for (Student student : registeredStudents) {
            nameWidth = Math.max(nameWidth, String.valueOf(student.getStudentName()).length());
        }
        String nameFormat = "        %-" + nameWidth + "s";
        int[] columnWidths = new int[assignments.size()];
        int finalWidth = assignments.isEmpty() ? 14 : 15;

        table.append(String.format("Course: %s(%s)%n", courseName, courseId));
        table.append(String.format(nameFormat, ""));
        for (int columnIndex = 0; columnIndex < assignments.size(); columnIndex++) {
            String heading = String.valueOf(assignments.get(columnIndex).getAssignmentName());
            int minimumWidth = columnIndex == 0 ? 14 : 15;
            columnWidths[columnIndex] = Math.max(minimumWidth, heading.length() + 2);
            table.append(formatCell(heading, columnWidths[columnIndex]));
        }
        table.append(formatCell("Final Score", finalWidth));
        table.append(newLine);

        for (int studentIndex = 0; studentIndex < registeredStudents.size(); studentIndex++) {
            table.append(String.format(nameFormat, registeredStudents.get(studentIndex).getStudentName()));
            int columnIndex = 0;
            for (Assignment assignment : assignments) {
                table.append(formatCell(assignment.getScores().get(studentIndex), columnWidths[columnIndex]));
                columnIndex++;
            }
            table.append(formatCell(finalScores.get(studentIndex), finalWidth));
            table.append(newLine);
        }

        if (assignments.isEmpty()) {
            table.append("        Average").append(newLine);
            return table.toString();
        }
        table.append(String.format(nameFormat, "Average"));
        int columnIndex = 0;
        for (Assignment assignment : assignments) {
            Double average = assignment.averageOfEnteredScores();
            table.append(formatCell(average == null ? null : Math.round(average), columnWidths[columnIndex]));
            columnIndex++;
        }
        table.append(newLine);
        return table.toString();
    }

    private static String formatCell(Object value, int width) {
        return String.format(Locale.ROOT, "%" + width + "s", value == null ? "-" : value);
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
