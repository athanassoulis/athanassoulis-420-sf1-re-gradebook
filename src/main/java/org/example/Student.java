package org.example;

import lombok.Getter;
import lombok.Setter;
import org.example.util.Util;

import java.util.ArrayList;
import java.util.List;

/** Stores a student and the student's registered courses. */
@Getter
public class Student {
    @Getter
    private static int nextId = 1;
    private final String studentId;
    private String studentName;
    @Setter
    private Gender gender;
    @Setter
    private Address address;
    @Setter
    private Department department;
    private final List<Course> registeredCourses = new ArrayList<>();

    /**
     * Creates a student with a generated ID and no registered courses.
     * @param studentName the student name
     * @param gender the student gender
     * @param address the student address
     * @param department the student department
     */
    public Student(String studentName, Gender gender, Address address, Department department) {
        studentId = String.format("S%06d", nextId++);
        setStudentName(studentName);
        this.gender = gender;
        this.address = address;
        this.department = department;
    }

    /**
     * Stores the student name in title case.
     * @param studentName the new student name
     */
    public void setStudentName(String studentName) {
        this.studentName = Util.toTitleCase(studentName);
    }

    /**
     * Copies the registered course list.
     * @return a separate list containing the registered courses
     */
    public List<Course> getRegisteredCourses() {
        List<Course> copy = new ArrayList<>();
        for (Course course : registeredCourses) {
            copy.add(course);
        }
        return copy;
    }

    /**
     * Registers the student through the course.
     * @param course the course to register
     * @return true if the course was added
     */
    public boolean registerCourse(Course course) {
        return course != null && course.registerStudent(this);
    }

    /**
     * Removes the course and the student's scores for that course.
     * @param course the course to drop
     * @return true if the course was removed
     */
    public boolean dropCourse(Course course) {
        return course != null && course.removeStudent(this);
    }

    /**
     * Adds a course after the course registers the student.
     * @param course the course to add
     */
    void addRegisteredCourse(Course course) {
        registeredCourses.add(course);
    }

    /**
     * Removes a course after the course removes the student.
     * @param course the course to remove
     */
    void removeRegisteredCourse(Course course) {
        registeredCourses.remove(course);
    }

    /**
     * Compares the generated student IDs.
     * @param student the student to compare
     * @return true if both references identify the same student
     */
    public boolean equals(Student student) {
        return student != null && studentId.equals(student.studentId);
    }

    /**
     * Converts the student ID, name and department name to a string.
     * @return the student summary
     */
    public String toSimplifiedString() {
        String departmentName = department == null ? null : department.getDepartmentName();
        return studentId + " | " + studentName + " | " + departmentName;
    }

    /**
     * Converts the student details and course summaries to a string.
     * @return the student details
     */
    @Override
    public String toString() {
        String courses = "[";
        for (int index = 0; index < registeredCourses.size(); index++) {
            if (index > 0) {
                courses += ", ";
            }
            courses += registeredCourses.get(index).registrationSummary();
        }
        courses += "]";
        return "Student{studentId=" + studentId + ", studentName=" + studentName
                + ", gender=" + gender + ", address=" + address + ", department=" + department
                + ", registeredCourses=" + courses + "}";
    }
}
