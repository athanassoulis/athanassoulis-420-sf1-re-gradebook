package org.example;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the links between students, courses and score positions. */
class EnrollmentTest {
    private final Department department = new Department("computer SCIENCE");
    private final Course course = new Course("pROgramming 1", 3, department);

    /**
     * Creates a student in the test department.
     * @param name the student name
     * @return the student
     */
    private Student student(String name) {
        return new Student(name, Gender.FEMALE, null, department);
    }

    /** Checks both registration methods and duplicate registration. */
    @Test
    void testRegistration() {
        Student alex = student("alex");
        Student sam = student("sam");
        course.addAssignment("Lab", 100);
        assertEquals(true, alex.registerCourse(course));
        assertEquals(true, course.registerStudent(sam));
        assertEquals(false, course.registerStudent(alex));
        assertEquals(false, sam.registerCourse(course));
        assertEquals(false, course.registerStudent(null));
        assertEquals(false, alex.registerCourse(null));
        assertEquals(Arrays.asList(alex, sam), course.getRegisteredStudents());
        assertEquals(Arrays.asList(course), alex.getRegisteredCourses());
        assertEquals(Arrays.asList(course), sam.getRegisteredCourses());
        assertEquals(Arrays.asList(null, null), course.getAssignments().get(0).getScores());
        assertEquals(Arrays.asList(null, null), course.getFinalScores());
    }

    /** Checks score ownership after dropping and registering a middle student. */
    @Test
    void testDropAndRegister() {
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
        for (int index = 0; index < labs.length; index++) {
            lab.setScore(index, labs[index]);
            exam.setScore(index, exams[index]);
        }
        assertEquals(true, sam.dropCourse(course));
        assertEquals(false, sam.dropCourse(course));
        assertEquals(false, sam.dropCourse(null));
        assertEquals(true, sam.getRegisteredCourses().isEmpty());
        assertEquals(Arrays.asList(alex, kim), course.getRegisteredStudents());
        assertEquals(Arrays.asList(12, 91), lab.getScores());
        assertEquals(Arrays.asList(20, 99), exam.getScores());
        assertEquals(true, Arrays.equals(new int[]{16, 95}, course.calcStudentsAverage()));
        assertEquals(true, sam.registerCourse(course));
        assertEquals(Arrays.asList(16, 95, null), course.getFinalScores());
        assertEquals(Arrays.asList(12, 91, null), lab.getScores());
    }

    /** Checks that a student's two courses keep separate score lists. */
    @Test
    void testSeparateCourses() {
        Course math = new Course("math", 2, department);
        Student alex = student("alex");
        alex.registerCourse(course);
        alex.registerCourse(math);
        assertEquals(true, math.addAssignment("Exam", 100));
        math.getAssignments().get(0).setScore(0, 79);
        assertEquals(true, course.addAssignment("Project", 100));
        assertEquals(null, course.getAssignments().get(0).getScores().get(0));
        assertEquals(true, alex.dropCourse(course));
        assertEquals(Arrays.asList(math), alex.getRegisteredCourses());
        assertEquals(Arrays.asList(79), math.getFinalScores());
        assertEquals(true, course.getFinalScores().isEmpty());
    }

    /** Checks student IDs and name-based updates. */
    @Test
    void testStudentIdentity() {
        int next = Student.getNextId();
        Student first = student("mIke");
        Student second = student("MIKE");
        assertEquals(String.format("S%06d", next), first.getStudentId());
        assertEquals(String.format("S%06d", next + 1), second.getStudentId());
        assertEquals(false, first.equals(second));
        assertEquals(true, first.equals(first));
        assertEquals(false, first.equals(null));
        assertEquals(true, course.registerStudent(first));
        assertEquals(true, course.registerStudent(second));
        first.setStudentName("MIKE chen");
        assertEquals("Mike Chen", first.getStudentName());
        assertEquals(Arrays.asList(first, second), course.getRegisteredStudents());
    }

    /** Checks that returned lists cannot change enrollment or score positions. */
    @Test
    void testListCopies() {
        Student alex = student("alex");
        course.addAssignment("Exam", 100);
        course.registerStudent(alex);
        List<Student> students = course.getRegisteredStudents();
        List<Course> courses = alex.getRegisteredCourses();
        List<Assignment> assignments = course.getAssignments();
        List<Integer> finals = course.getFinalScores();
        students.remove(0);
        courses.remove(0);
        assignments.remove(0);
        finals.remove(0);
        assertEquals(1, course.getRegisteredStudents().size());
        assertEquals(1, alex.getRegisteredCourses().size());
        assertEquals(1, course.getAssignments().size());
        assertEquals(1, course.getFinalScores().size());
    }
}
