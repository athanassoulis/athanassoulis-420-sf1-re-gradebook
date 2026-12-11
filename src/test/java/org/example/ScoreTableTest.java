package org.example;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScoreTableTest {
    private static List<String> cells(String line) {
        return Arrays.asList(line.trim().split("\\s{2,}"));
    }

    @Test
    void printsScoreColumnsAndTheAssignmentAveragesFromTheBrief() {
        Department department = new Department("computer science");
        Course course = new Course("programming 1", 3, department);
        String[] names = {"Ethan Collins", "Lucas Bennett", "Ava Harrington"};
        for (String name : names) {
            course.registerStudent(new Student(name, null, null, department));
        }
        String[] labels = {"Assignment01", "Assignment02", "Assignment03", "Exam01", "Exam02"};
        int[] weights = {10, 10, 10, 30, 40};
        int[][] grades = {{82, 82, 76, 85, 80}, {97, 92, 84, 67, 90}, {91, 68, 82, 83, 83}};
        for (int column = 0; column < labels.length; column++) {
            course.addAssignment(labels[column], weights[column]);
            for (int row = 0; row < names.length; row++) {
                course.getAssignments().get(column).setScore(row, grades[row][column]);
            }
        }
        String expected = """
                Course: Programming 1(%s)
                                        Assignment01   Assignment02   Assignment03         Exam01         Exam02    Final Score
                        Ethan Collins             82             82             76             85             80             82
                        Lucas Bennett             97             92             84             67             90             83
                        Ava Harrington            91             68             82             83             83             82
                        Average                   90             81             81             78             84
                """.formatted(course.getCourseId());
        assertEquals(expected.replace("\n", System.lineSeparator()), course.formatScoreTable());
    }

    @Test
    void displaysMissingScoresSeparatelyFromEarnedZeros() {
        Department department = new Department("music");
        Course course = new Course("audio", 3, department);
        course.addAssignment("Long Assignment Heading", 40);
        course.addAssignment("B", 60);
        course.registerStudent(new Student("aLEX", null, null, department));
        course.getAssignments().get(0).setScore(0, 0);
        List<String> lines = Arrays.asList(course.formatScoreTable().split(System.lineSeparator()));
        assertEquals(List.of("Alex", "0", "-", "-"), cells(lines.get(2)));
        assertEquals(List.of("Average", "0", "-"), cells(lines.get(3)));
    }

    @Test
    void displaysAnEmptyCourse() {
        Department department = new Department("music");
        Course course = new Course("audio", 3, department);
        String[] lines = course.formatScoreTable().split(System.lineSeparator());

        assertEquals(3, lines.length);
        assertEquals("Course: Audio(" + course.getCourseId() + ")", lines[0]);
        assertEquals("Final Score", lines[1].trim());
        assertEquals("Average", lines[2].trim());
    }
}
