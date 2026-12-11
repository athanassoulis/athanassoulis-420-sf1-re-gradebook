package org.example;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CourseTest {
    private final Department science = new Department("science");
    private final Course course = new Course("programming 1", 2.5, science);

    private void addStudent(String name) {
        course.registerStudent(new Student(name, Gender.MALE, null, science));
    }

    @Test
    void assignsGlobalCourseNumbersAndValidatesDepartmentChanges() {
        assertTrue(course.getCourseId().matches("C-" + science.getDepartmentId() + "-[0-9]{2}"));
        int next = Course.getNextId();
        assertThrows(IllegalArgumentException.class, () -> new Course("Art", 3, null));
        assertEquals(next, Course.getNextId());
        Department arts = new Department("arts");
        Course other = new Course("art history", 1.5, arts);
        assertEquals(next, Integer.parseInt(other.getCourseId().substring(6)));
        assertNotEquals(course, other);

        String number = course.getCourseId().substring(6);
        int hash = course.hashCode();
        course.setDepartment(arts);
        assertEquals("C-" + arts.getDepartmentId() + "-" + number, course.getCourseId());
        assertEquals(hash, course.hashCode());
        assertThrows(IllegalArgumentException.class, () -> course.setDepartment(new Department("123")));
        assertSame(arts, course.getDepartment());
        course.setCourseName("intro TO programming");
        course.setCredits(3.5);
        assertEquals("Intro To Programming", course.getCourseName());
        assertEquals(3.5, course.getCredits());
    }

    @Test
    void testsWeightsAsAPercentageAndAllowsAssignmentsToBeAddedInStages() {
        assertFalse(course.isAssignmentWeightValid());
        assertTrue(course.addAssignment("Lab", 25.1));
        assertFalse(course.isAssignmentWeightValid());
        assertTrue(course.addAssignment("Exam", 74.9));
        assertTrue(course.isAssignmentWeightValid());
        assertTrue(course.addAssignment("Extra", 10));
        assertFalse(course.isAssignmentWeightValid());
        course.getAssignments().get(0).setWeight(-5);
        course.getAssignments().get(1).setWeight(95);
        assertFalse(course.isAssignmentWeightValid());
        course.getAssignments().get(0).setWeight(Double.NaN);
        assertFalse(course.isAssignmentWeightValid());
    }

    @Test
    void handlesAnEmptyCourse() {
        assertArrayEquals(new int[0], course.calcStudentsAverage());
        course.generateScores();
        assertEquals(List.of(), course.getFinalScores());
        addStudent("alex");
        assertArrayEquals(new int[]{-1}, course.calcStudentsAverage());
        assertNull(course.getFinalScores().get(0));
    }

    @Test
    void weightsEachGradeAndRoundsOnlyTheFinalResult() {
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
        // 92(.20) + 73(.80) = 76.8 and 51(.20) + 99(.80) = 89.4.
        assertArrayEquals(new int[]{77, 89}, course.calcStudentsAverage());
        assertEquals(List.of(77, 89), course.getFinalScores());
        exam.setScore(0, 0);
        assertEquals(List.of(18, 89), course.getFinalScores());
    }

    @Test
    void distinguishesZeroMissingGradesAndIncompleteWeights() {
        addStudent("alex");
        addStudent("sam");
        course.addAssignment("Lab", 50);
        course.getAssignments().get(0).setScore(0, 0);
        assertArrayEquals(new int[]{-1, -1}, course.calcStudentsAverage());
        course.addAssignment("Exam", 50);
        course.getAssignments().get(1).setScore(0, 0);
        course.getAssignments().get(1).setScore(1, 99);
        assertArrayEquals(new int[]{0, -1}, course.calcStudentsAverage());
        assertEquals(Arrays.asList(0, null), course.getFinalScores());
        course.getAssignments().get(0).setScore(1, 100);
        assertEquals(List.of(0, 100), course.getFinalScores());
        course.addAssignment("New quiz", 10);
        assertEquals(Arrays.asList(null, null), course.getFinalScores());
    }

    @Test
    void generatesAllScoresAndRecomputesFinalsFromTheSameDraws() {
        addStudent("alex");
        addStudent("sam");
        course.addAssignment("Lab", 30);
        course.addAssignment("Exam", 70);
        course.generateScores();
        List<Integer> lab = course.getAssignments().get(0).getScores();
        List<Integer> exam = course.getAssignments().get(1).getScores();
        for (int i = 0; i < 2; i++) {
            assertTrue(lab.get(i) >= 0 && lab.get(i) <= 100);
            assertTrue(exam.get(i) >= 0 && exam.get(i) <= 100);
            int expected = (int) Math.round((lab.get(i) * 30 + exam.get(i) * 70) / 100.0);
            assertEquals(expected, course.getFinalScores().get(i));
        }
    }

    @Test
    void simplifiedAndFullDescriptionsStopAtTheRequiredFields() {
        Student mike = new Student("MIKE", Gender.MALE, null, null);
        assertTrue(mike.toSimplifiedString().contains("Mike"));
        mike.setDepartment(science);
        Address address = new Address(12, "Main", "Montréal", Province.QC, "h4l3x9");
        mike.setAddress(address);
        mike.setGender(Gender.FEMALE);
        assertSame(address, mike.getAddress());
        assertEquals(Gender.FEMALE, mike.getGender());
        assertSame(science, mike.getDepartment());
        mike.registerCourse(course);
        course.addAssignment("Midterm", 40);

        String studentSummary = mike.getStudentId() + " | Mike | Science";
        String courseSummary = course.getCourseId() + " | Programming 1 | Science";
        assertEquals(studentSummary, mike.toSimplifiedString());
        assertEquals(courseSummary + " | 2.5 credits", course.toSimplifiedString());
        assertTrue(mike.toString().contains("registeredCourses=[" + courseSummary + "]"));
        assertTrue(mike.toString().contains("H4L3X9"));
        assertFalse(mike.toString().contains("credits"));
        String details = course.toString();
        assertTrue(details.contains("registeredStudents=[" + studentSummary + "]"));
        assertTrue(details.contains("Midterm"));
        assertTrue(details.contains("Assignment weights valid: false"));
        assertFalse(details.contains("H4L3X9"));
        course.addAssignment("Final", 60);
        assertTrue(course.toString().contains("Assignment weights valid: true"));
    }
}
