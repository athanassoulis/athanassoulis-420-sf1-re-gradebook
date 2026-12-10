package org.example;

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
public class Student {
    @Getter private static int nextId = 1;

    @EqualsAndHashCode.Include private final String studentId;
    private String studentName;
    @Setter private Gender gender;
    @Setter private Address address;
    @Setter private Department department;
    private final List<Course> registeredCourses = new ArrayList<>();

    public Student(String studentName, Gender gender, Address address, Department department) {
        if (nextId > 999999) {
            throw new IllegalStateException("All six-digit student IDs have been used.");
        }
        this.studentId = String.format(Locale.ROOT, "S%06d", nextId++);
        setStudentName(studentName);
        this.gender = gender;
        this.address = address;
        this.department = department;
    }

    public void setStudentName(String studentName) {
        this.studentName = Util.toTitleCase(studentName);
    }

    public List<Course> getRegisteredCourses() {
        return Collections.unmodifiableList(registeredCourses);
    }

    public boolean registerCourse(Course course) {
        return course != null && course.registerStudent(this);
    }

    public boolean dropCourse(Course course) {
        return course != null && course.removeStudent(this);
    }

    // Course updates both sides of enrollment in the same operation.
    void addRegisteredCourse(Course course) {
        registeredCourses.add(course);
    }

    void removeRegisteredCourse(Course course) {
        registeredCourses.remove(course);
    }

    public String toSimplifiedString() {
        String departmentName = department == null ? null : department.getDepartmentName();
        return studentId + " | " + studentName + " | " + departmentName;
    }

    @Override
    public String toString() {
        StringJoiner courses = new StringJoiner(", ", "[", "]");
        for (Course course : registeredCourses) {
            courses.add(course.registrationSummary());
        }
        return "Student{studentId=" + studentId + ", studentName=" + studentName
                + ", gender=" + gender + ", address=" + address + ", department=" + department
                + ", registeredCourses=" + courses + "}";
    }
}
