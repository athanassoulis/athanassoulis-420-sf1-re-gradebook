package org.example;

import lombok.Getter;
import lombok.Setter;
import org.example.util.Util;

import java.util.ArrayList;
import java.util.List;

/** Stores a course, its assignments and its registered students. */
@Getter
public class Course {
    private static final int MAX_COURSE_NUMBER = 99;
    private static final double TOTAL_ASSIGNMENT_WEIGHT = 100.0;
    private static final double WEIGHT_TOLERANCE = 0.0000001;
    private static final int MIN_NAME_WIDTH = 14;
    private static final int FIRST_SCORE_COLUMN_WIDTH = 14;
    private static final int SCORE_COLUMN_WIDTH = 15;
    private static final int HEADING_PADDING = 2;
    @Getter
    private static int nextId = 1;
    private final int courseNumber;
    private String courseId;
    private String courseName;
    @Setter
    private double credits;
    private Department department;
    private final List<Assignment> assignments = new ArrayList<>();
    private final List<Student> registeredStudents = new ArrayList<>();
    private final List<Integer> finalScores = new ArrayList<>();

    /**
     * Creates a course when the department has an ID.
     * @param courseName the course name
     * @param credits the number of course credits
     * @param department the department offering the course
     */
    public Course(String courseName, double credits, Department department) {
        if (department == null || department.getDepartmentId() == null || nextId > MAX_COURSE_NUMBER) {
            courseNumber = 0;
            return;
        }
        courseNumber = nextId++;
        setDepartment(department);
        setCourseName(courseName);
        this.credits = credits;
    }

    /**
     * Stores the course name in title case.
     * @param courseName the new course name
     */
    public void setCourseName(String courseName) {
        this.courseName = Util.toTitleCase(courseName);
    }

    /**
     * Updates the department and the department part of the course ID.
     * @param department the new department
     */
    public void setDepartment(Department department) {
        if (department != null && department.getDepartmentId() != null && courseNumber != 0) {
            this.department = department;
            courseId = String.format("C-%s-%02d", department.getDepartmentId(), courseNumber);
        }
    }

    /**
     * Copies the assignment list.
     * @return a separate list containing the course assignments
     */
    public List<Assignment> getAssignments() {
        List<Assignment> copy = new ArrayList<>();
        for (Assignment assignment : assignments) {
            copy.add(assignment);
        }
        return copy;
    }

    /**
     * Copies the registered student list in score order.
     * @return a separate list containing the registered students
     */
    public List<Student> getRegisteredStudents() {
        List<Student> copy = new ArrayList<>();
        for (Student student : registeredStudents) {
            copy.add(student);
        }
        return copy;
    }

    /**
     * Calculates and copies the final scores.
     * @return a separate list containing the final scores and pending null values
     */
    public List<Integer> getFinalScores() {
        calcStudentsAverage();
        List<Integer> copy = new ArrayList<>();
        for (Integer score : finalScores) {
            copy.add(score);
        }
        return copy;
    }

    /**
     * Adds a student and an empty score for each assignment.
     * @param student the student to register
     * @return true if the student was added
     */
    public boolean registerStudent(Student student) {
        if (student == null || courseId == null || registeredStudents.contains(student)) {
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
     * Removes a student and the student's assignment and final scores.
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

    /**
     * Adds an assignment with an empty score for each registered student.
     * @param assignmentName the assignment name
     * @param weight the assignment weight as a percentage
     * @return true after the assignment is added
     */
    public boolean addAssignment(String assignmentName, double weight) {
        Assignment assignment = new Assignment(assignmentName, weight);
        for (int index = 0; index < registeredStudents.size(); index++) {
            assignment.addStudentSlot();
        }
        assignments.add(assignment);
        return true;
    }

    /**
     * Checks that the assignment weights total 100 percent.
     * @return true if the weights are valid and total 100 percent
     */
    public boolean isAssignmentWeightValid() {
        double total = 0;
        for (Assignment assignment : assignments) {
            double weight = assignment.getWeight();
            if (weight < 0 || weight > TOTAL_ASSIGNMENT_WEIGHT) {
                return false;
            }
            total += weight;
        }
        return Math.abs(total - TOTAL_ASSIGNMENT_WEIGHT) < WEIGHT_TOLERANCE;
    }

    /**
     * Calculates the rounded weighted score of each registered student.
     * @return the final scores in roster order, using -1 for pending scores
     */
    public int[] calcStudentsAverage() {
        int[] averages = new int[registeredStudents.size()];
        boolean valid = isAssignmentWeightValid();
        for (int index = 0; index < averages.length; index++) {
            Integer score = valid ? weightedScoreFor(index) : null;
            finalScores.set(index, score);
            averages[index] = score == null ? -1 : score;
        }
        return averages;
    }

    /**
     * Calculates a weighted final when all assignment scores are entered.
     * @param studentIndex the student's roster position
     * @return the rounded final score, or null if a score is missing
     */
    private Integer weightedScoreFor(int studentIndex) {
        double total = 0;
        for (Assignment assignment : assignments) {
            Integer score = assignment.scoreAt(studentIndex);
            if (score == null) {
                return null;
            }
            total += score * assignment.getWeight();
        }
        return (int) Math.round(total / TOTAL_ASSIGNMENT_WEIGHT);
    }

    /** Generates assignment scores and calculates the final scores. */
    public void generateScores() {
        for (Assignment assignment : assignments) {
            assignment.generateRandomScore();
        }
        calcStudentsAverage();
    }

    /** Prints the course score table. */
    public void displayScores() {
        System.out.print(formatScoreTable());
    }

    /**
     * Formats the assignment scores, final scores and assignment averages.
     * @return the course score table
     */
    String formatScoreTable() {
        calcStudentsAverage();
        String newLine = String.format("%n");
        String table = String.format("Course: %s(%s)%n", courseName, courseId);
        int nameWidth = MIN_NAME_WIDTH;
        for (Student student : registeredStudents) {
            nameWidth = Math.max(nameWidth, String.valueOf(student.getStudentName()).length());
        }
        String nameFormat = "        %-" + nameWidth + "s";
        int[] widths = new int[assignments.size()];
        int finalWidth = assignments.isEmpty() ? FIRST_SCORE_COLUMN_WIDTH : SCORE_COLUMN_WIDTH;
        table += String.format(nameFormat, "");
        for (int column = 0; column < assignments.size(); column++) {
            String heading = String.valueOf(assignments.get(column).getAssignmentName());
            int minWidth = column == 0 ? FIRST_SCORE_COLUMN_WIDTH : SCORE_COLUMN_WIDTH;
            widths[column] = Math.max(minWidth, heading.length() + HEADING_PADDING);
            table += formatCell(heading, widths[column]);
        }
        table += formatCell("Final Score", finalWidth) + newLine;
        for (int row = 0; row < registeredStudents.size(); row++) {
            table += String.format(nameFormat, registeredStudents.get(row).getStudentName());
            for (int column = 0; column < assignments.size(); column++) {
                Integer score = assignments.get(column).scoreAt(row);
                table += formatCell(score == null ? null : String.valueOf(score), widths[column]);
            }
            Integer score = finalScores.get(row);
            table += formatCell(score == null ? null : String.valueOf(score), finalWidth) + newLine;
        }
        if (assignments.isEmpty()) {
            return table + "        Average" + newLine;
        }
        table += String.format(nameFormat, "Average");
        for (int column = 0; column < assignments.size(); column++) {
            Double average = assignments.get(column).averageOfEnteredScores();
            String value = average == null ? null : String.valueOf(Math.round(average));
            table += formatCell(value, widths[column]);
        }
        return table + newLine;
    }

    /**
     * Formats one table cell at the given width.
     * @param value the cell value, or null for an empty score
     * @param width the cell width
     * @return the right-aligned cell text
     */
    private static String formatCell(String value, int width) {
        return String.format("%" + width + "s", value == null ? "-" : value);
    }

    /**
     * Compares the generated course numbers.
     * @param course the course to compare
     * @return true if both references identify the same course
     */
    public boolean equals(Course course) {
        return this == course || (course != null && courseNumber != 0 && courseNumber == course.courseNumber);
    }

    /**
     * Converts the course ID, name and department name to a string.
     * @return the course registration summary
     */
    String registrationSummary() {
        String name = department == null ? null : department.getDepartmentName();
        return courseId + " | " + courseName + " | " + name;
    }

    /**
     * Converts the course ID, name, credits and department name to a string.
     * @return the course summary
     */
    public String toSimplifiedString() {
        return registrationSummary() + " | " + credits + " credits";
    }

    /**
     * Converts the course details and student summaries to a string.
     * @return the course details and assignment weight status
     */
    @Override
    public String toString() {
        String students = "[";
        String separator = "";
        for (Student student : registeredStudents) {
            students += separator + student.toSimplifiedString();
            separator = ", ";
        }
        students += "]";
        String name = department == null ? null : department.getDepartmentName();
        return "Course{courseId=" + courseId + ", courseName=" + courseName + ", credits=" + credits
                + ", departmentName=" + name + ", assignments=" + assignments
                + ", registeredStudents=" + students + "}" + String.format("%n")
                + "Assignment weights valid: " + isAssignmentWeightValid();
    }
}
