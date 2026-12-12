package org.example;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests assignment scores, averages and grade ranges. */
class AssignmentTest {
    /** Checks assignment IDs and the required string fields. */
    @Test
    void testAssignmentDetails() {
        int next = Assignment.getNextId();
        Assignment quiz = new Assignment("Quiz 1", 25);
        Assignment exam = new Assignment("Exam", 75);
        assertEquals(String.format("A%02d", next), quiz.getAssignmentId());
        assertEquals(String.format("A%02d", next + 1), exam.getAssignmentId());
        quiz.addStudentSlot();
        quiz.setScore(0, 57);
        quiz.setAssignmentName("Quiz 2");
        quiz.setWeight(30);
        String expected = "Assignment{assignmentId=" + quiz.getAssignmentId()
                + ", assignmentName=Quiz 2, weight=30.0}";
        assertEquals(expected, quiz.toString());
    }

    /** Checks averages with empty positions and an earned zero. */
    @Test
    void testAssignmentAverage() {
        Assignment quiz = new Assignment("Quiz", 100);
        assertEquals(0.0, quiz.calcAssignmentAvg());
        assertEquals(null, quiz.averageOfEnteredScores());
        for (int index = 0; index < 3; index++) {
            quiz.addStudentSlot();
        }
        assertEquals(Arrays.asList(null, null, null), quiz.getScores());
        quiz.setScore(0, 0);
        quiz.setScore(2, 81);
        assertEquals(40.5, quiz.calcAssignmentAvg());
        quiz.removeStudentSlot(1);
        assertEquals(Arrays.asList(0, 81), quiz.getScores());
        quiz.setScore(1, null);
        assertEquals(Arrays.asList(0, null), quiz.getScores());
    }

    /** Checks that invalid scores and positions leave the scores unchanged. */
    @Test
    void testScoreValidation() {
        Assignment quiz = new Assignment("Quiz", 100);
        quiz.addStudentSlot();
        quiz.setScore(0, 100);
        quiz.setScore(0, -1);
        quiz.setScore(0, 101);
        quiz.setScore(-1, 80);
        quiz.setScore(1, 80);
        quiz.removeStudentSlot(-1);
        quiz.removeStudentSlot(1);
        assertEquals(Arrays.asList(100), quiz.getScores());
        assertEquals(100, (int) quiz.scoreAt(0));
        assertEquals(null, quiz.scoreAt(-1));
        assertEquals(null, quiz.scoreAt(1));
    }

    /** Checks that changes to a returned score list do not change the assignment. */
    @Test
    void testScoreCopy() {
        Assignment quiz = new Assignment("Quiz", 100);
        quiz.addStudentSlot();
        quiz.setScore(0, 75);
        List<Integer> copy = quiz.getScores();
        copy.set(0, 10);
        copy.add(43);
        assertEquals(Arrays.asList(75), quiz.getScores());
    }

    /** Checks the specified minimum and maximum for all eleven buckets. */
    @Test
    void testScoreRanges() {
        int[] minimum = {0, 60, 60, 70, 70, 80, 80, 80, 80, 90, 90};
        int[] maximum = {59, 69, 69, 79, 79, 89, 89, 89, 89, 100, 100};
        for (int bucket = 0; bucket < minimum.length; bucket++) {
            int[] range = Assignment.scoreRange(bucket);
            assertEquals(minimum[bucket], range[0]);
            assertEquals(maximum[bucket], range[1]);
        }
    }

    /** Checks that random generation fills the existing student positions. */
    @Test
    void testRandomScores() {
        Assignment exam = new Assignment("Exam", 100);
        exam.generateRandomScore();
        assertEquals(0, exam.getScores().size());
        for (int index = 0; index < 12; index++) {
            exam.addStudentSlot();
        }
        exam.generateRandomScore();
        assertEquals(12, exam.getScores().size());
        for (int score : exam.getScores()) {
            assertEquals(true, score >= 0 && score <= 100);
        }
    }
}
