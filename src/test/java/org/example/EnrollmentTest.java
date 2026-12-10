package org.example;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentTest {
    private final Department department = new Department("computer SCIENCE");
    private final Course course = new Course("pROgramming 1", 3, department);

    private Student student(String name) {
        return new Student(name, Gender.FEMALE, null, department);
    }

    @Test
    void eitherEntryPointUpdatesBothSidesExactlyOnce() {
        Student alex = student("alex");
        Student sam = student("sam");
        course.addAssignment("Lab", 100);
        assertTrue(alex.registerCourse(course));
        assertTrue(course.registerStudent(sam));
        assertFalse(course.registerStudent(alex));
        assertFalse(sam.registerCourse(course));
        assertFalse(course.registerStudent(null));
        assertFalse(alex.registerCourse(null));
        assertEquals(List.of(alex, sam), course.getRegisteredStudents());
        assertEquals(List.of(course), alex.getRegisteredCourses());
        assertEquals(List.of(course), sam.getRegisteredCourses());
        assertEquals(Arrays.asList(null, null), course.getAssignments().get(0).getScores());
        assertEquals(Arrays.asList(null, null), course.getFinalScores());
    }

    @Test
    void droppingTheMiddleStudentKeepsEveryOtherGradeWithItsOwner() {
        Student alex = student("alex");
        Student sam = student("sam");
        Student kim = student("kim");
        alex.registerCourse(course);
        sam.registerCourse(course);
        kim.registerCourse(course);
        course.addAssignment("Lab", 50);
        course.addAssignment("Exam", 50);
        Assignment lab = course.getAssignments().get(0);
        Assignment exam = course.getAssignments().get(1);
        int[] labs = {12, 83, 91};
        int[] exams = {20, 65, 99};
        for (int i = 0; i < labs.length; i++) {
            lab.setScore(i, labs[i]);
            exam.setScore(i, exams[i]);
        }
        assertTrue(sam.dropCourse(course));
        assertFalse(sam.dropCourse(course));
        assertFalse(sam.dropCourse(null));
        assertTrue(sam.getRegisteredCourses().isEmpty());
        assertEquals(List.of(alex, kim), course.getRegisteredStudents());
        assertEquals(List.of(12, 91), lab.getScores());
        assertEquals(List.of(20, 99), exam.getScores());
        assertArrayEquals(new int[]{16, 95}, course.calcStudentsAverage());
        assertTrue(sam.registerCourse(course));
        assertEquals(Arrays.asList(16, 95, null), course.getFinalScores());
        assertEquals(Arrays.asList(12, 91, null), lab.getScores());
    }

    @Test
    void addingAssignmentsAndDroppingCoursesKeepsEachRosterIndependent() {
        Course math = new Course("math", 2, department);
        Student alex = student("alex");
        alex.registerCourse(course);
        alex.registerCourse(math);
        assertTrue(math.addAssignment("Exam", 100));
        math.getAssignments().get(0).setScore(0, 79);
        assertTrue(course.addAssignment("Project", 100));
        assertNull(course.getAssignments().get(0).getScores().get(0));
        assertTrue(alex.dropCourse(course));
        assertEquals(List.of(math), alex.getRegisteredCourses());
        assertEquals(List.of(79), math.getFinalScores());
        assertTrue(course.getFinalScores().isEmpty());
    }

    @Test
    void studentsWithTheSameNameHaveDifferentIdentities() {
        int next = Student.getNextId();
        Student first = student("mIke");
        Student second = student("MIKE");
        assertTrue(first.getStudentId().matches("S[0-9]{6}"));
        assertEquals(next, Integer.parseInt(first.getStudentId().substring(1)));
        assertEquals(next + 1, Integer.parseInt(second.getStudentId().substring(1)));
        assertNotEquals(first, second);
        assertTrue(course.registerStudent(first));
        assertTrue(course.registerStudent(second));
        int hash = first.hashCode();
        first.setStudentName("MIKE chen");
        assertEquals(hash, first.hashCode());
        assertEquals("Mike Chen", first.getStudentName());
        assertEquals(List.of(first, second), course.getRegisteredStudents());
    }

    @Test
    void rosterAndAssignmentListsCanOnlyBeResizedByEnrollmentMethods() {
        Student alex = student("alex");
        course.registerStudent(alex);
        assertThrows(UnsupportedOperationException.class, () -> course.getRegisteredStudents().clear());
        assertThrows(UnsupportedOperationException.class, () -> alex.getRegisteredCourses().clear());
        assertThrows(UnsupportedOperationException.class, () -> course.getAssignments().clear());
        assertThrows(UnsupportedOperationException.class, () -> course.getFinalScores().clear());
    }
}
