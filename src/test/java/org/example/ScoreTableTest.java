package org.example;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the formatted course score table. */
class ScoreTableTest {
    /**
     * Collects the nonempty space-separated cells in a table row.
     * @param line the table row
     * @return the cell text in column order
     */
    private List<String> cells(String line) {
        List<String> result = new ArrayList<>();
        String[] words = line.strip().split(" ");
        for (String word : words) {
            if (!word.isEmpty()) {
                result.add(word);
            }
        }
        return result;
    }

    /** Checks the example scores, final scores and assignment averages. */
    @Test
    void testExampleTable() {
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
        String newLine = String.format("%n");
        String expected = "Course: Programming 1(" + course.getCourseId() + ")" + newLine
                + "                        Assignment01   Assignment02   Assignment03         Exam01         Exam02    Final Score" + newLine
                + "        Ethan Collins             82             82             76             85             80             82" + newLine
                + "        Lucas Bennett             97             92             84             67             90             83" + newLine
                + "        Ava Harrington            91             68             82             83             83             82" + newLine
                + "        Average                   90             81             81             78             84" + newLine;
        assertEquals(expected, course.formatScoreTable());
    }

    /** Checks a missing score separately from an earned zero. */
    @Test
    void testMissingScores() {
        Department department = new Department("music");
        Course course = new Course("audio", 3, department);
        course.addAssignment("Long Assignment Heading", 40);
        course.addAssignment("B", 60);
        course.registerStudent(new Student("aLEX", null, null, department));
        course.getAssignments().get(0).setScore(0, 0);
        String[] lines = course.formatScoreTable().split(String.format("%n"));
        assertEquals(Arrays.asList("Alex", "0", "-", "-"), cells(lines[2]));
        assertEquals(Arrays.asList("Average", "0", "-"), cells(lines[3]));
    }

    /** Checks the heading and average row of an empty course. */
    @Test
    void testEmptyTable() {
        Department department = new Department("music");
        Course course = new Course("audio", 3, department);
        String[] lines = course.formatScoreTable().split(String.format("%n"));
        assertEquals(3, lines.length);
        assertEquals("Course: Audio(" + course.getCourseId() + ")", lines[0]);
        assertEquals("Final Score", lines[1].strip());
        assertEquals("Average", lines[2].strip());
    }
}
