package org.example;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests course details and weighted scores. */
class CourseTest {
    private final Department science = new Department("science");
    private final Course course = new Course("programming 1", 2.5, science);

    /**
     * Adds a student to the test course.
     * @param name the student name
     */
    private void addStudent(String name) {
        course.registerStudent(new Student(name, Gender.MALE, null, science));
    }

    /** Checks generated course numbers and department changes. */
    @Test
    void testCourseIds() {
        int next = Course.getNextId();
        Course invalid = new Course("Art", 3, null);
        assertEquals(null, invalid.getCourseId());
        assertEquals(next, Course.getNextId());
        assertEquals(false, invalid.registerStudent(new Student("Alex", null, null, science)));
        Department arts = new Department("arts");
        Course other = new Course("art history", 1.5, arts);
        assertEquals(String.format("C-%s-%02d", arts.getDepartmentId(), next), other.getCourseId());
        assertEquals(false, course.equals(other));
        assertEquals(true, course.equals(course));
        assertEquals(false, course.equals(null));
        String number = course.getCourseId().substring(6);
        course.setDepartment(arts);
        assertEquals("C-" + arts.getDepartmentId() + "-" + number, course.getCourseId());
        course.setDepartment(new Department("123"));
        course.setDepartment(null);
        assertEquals(arts, course.getDepartment());
        course.setCourseName("intro TO programming");
        course.setCredits(3.5);
        assertEquals("Intro To Programming", course.getCourseName());
        assertEquals(3.5, course.getCredits());
    }

    /** Checks incomplete, valid and invalid assignment weight totals. */
    @Test
    void testAssignmentWeights() {
        assertEquals(false, course.isAssignmentWeightValid());
        assertEquals(true, course.addAssignment("Lab", 25.1));
        assertEquals(false, course.isAssignmentWeightValid());
        assertEquals(true, course.addAssignment("Exam", 74.9));
        assertEquals(true, course.isAssignmentWeightValid());
        assertEquals(true, course.addAssignment("Extra", 10));
        assertEquals(false, course.isAssignmentWeightValid());
        course.getAssignments().get(0).setWeight(-5);
        course.getAssignments().get(1).setWeight(95);
        assertEquals(false, course.isAssignmentWeightValid());
        course.getAssignments().get(0).setWeight(Double.NaN);
        assertEquals(false, course.isAssignmentWeightValid());
    }

    /** Checks a course with no assignments and no entered scores. */
    @Test
    void testEmptyCourse() {
        assertEquals(0, course.calcStudentsAverage().length);
        course.generateScores();
        assertEquals(true, course.getFinalScores().isEmpty());
        addStudent("alex");
        assertEquals(-1, course.calcStudentsAverage()[0]);
        assertEquals(null, course.getFinalScores().get(0));
    }

    /** Checks weighted calculations and rounding after the final sum. */
    @Test
    void testWeightedAverages() {
        addStudent("alex");
        addStudent("sam");
        course.addAssignment("Lab", 20);
        course.addAssignment("Exam", 80);
        Assignment lab = course.getAssignments().get(0);
        Assignment exam = course.getAssignments().get(1);
        lab.setScore(0, 92);
        exam.setScore(0, 73);
        lab.setScore(1, 51);
        exam.setScore(1, 99);
        assertEquals(true, Arrays.equals(new int[]{77, 89}, course.calcStudentsAverage()));
        assertEquals(Arrays.asList(77, 89), course.getFinalScores());
        exam.setScore(0, 0);
        assertEquals(Arrays.asList(18, 89), course.getFinalScores());
    }

    /** Checks zero scores separately from missing scores and invalid totals. */
    @Test
    void testPendingFinals() {
        addStudent("alex");
        addStudent("sam");
        course.addAssignment("Lab", 50);
        course.getAssignments().get(0).setScore(0, 0);
        assertEquals(true, Arrays.equals(new int[]{-1, -1}, course.calcStudentsAverage()));
        course.addAssignment("Exam", 50);
        course.getAssignments().get(1).setScore(0, 0);
        course.getAssignments().get(1).setScore(1, 99);
        assertEquals(true, Arrays.equals(new int[]{0, -1}, course.calcStudentsAverage()));
        assertEquals(Arrays.asList(0, null), course.getFinalScores());
        course.getAssignments().get(0).setScore(1, 100);
        assertEquals(Arrays.asList(0, 100), course.getFinalScores());
        course.addAssignment("New quiz", 10);
        assertEquals(Arrays.asList(null, null), course.getFinalScores());
    }

    /** Checks generated assignment scores against the calculated finals. */
    @Test
    void testGeneratedScores() {
        addStudent("alex");
        addStudent("sam");
        course.addAssignment("Lab", 30);
        course.addAssignment("Exam", 70);
        course.generateScores();
        List<Integer> lab = course.getAssignments().get(0).getScores();
        List<Integer> exam = course.getAssignments().get(1).getScores();
        for (int index = 0; index < 2; index++) {
            assertEquals(true, lab.get(index) >= 0 && lab.get(index) <= 100);
            assertEquals(true, exam.get(index) >= 0 && exam.get(index) <= 100);
            int expected = (int) Math.round((lab.get(index) * 30 + exam.get(index) * 70) / 100.0);
            assertEquals(expected, (int) course.getFinalScores().get(index));
        }
    }

    /** Checks student and course summaries without repeated nested details. */
    @Test
    void testSummaryStrings() {
        Student mike = new Student("MIKE", Gender.MALE, null, null);
        assertEquals(true, mike.toSimplifiedString().contains("Mike"));
        mike.setDepartment(science);
        Address address = new Address(12, "Main", "Montréal", Province.QC, "h4l3x9");
        mike.setAddress(address);
        mike.setGender(Gender.FEMALE);
        assertEquals(address, mike.getAddress());
        assertEquals(Gender.FEMALE, mike.getGender());
        assertEquals(science, mike.getDepartment());
        mike.registerCourse(course);
        course.addAssignment("Midterm", 40);
        String studentSummary = mike.getStudentId() + " | Mike | Science";
        String courseSummary = course.getCourseId() + " | Programming 1 | Science";
        assertEquals(studentSummary, mike.toSimplifiedString());
        assertEquals(courseSummary + " | 2.5 credits", course.toSimplifiedString());
        assertEquals(true, mike.toString().contains("registeredCourses=[" + courseSummary + "]"));
        assertEquals(true, mike.toString().contains("H4L3X9"));
        assertEquals(false, mike.toString().contains("credits"));
        String details = course.toString();
        assertEquals(true, details.contains("registeredStudents=[" + studentSummary + "]"));
        assertEquals(true, details.contains("Midterm"));
        assertEquals(true, details.contains("Assignment weights valid: false"));
        assertEquals(false, details.contains("H4L3X9"));
        course.addAssignment("Final", 60);
        assertEquals(true, course.toString().contains("Assignment weights valid: true"));
    }
}
