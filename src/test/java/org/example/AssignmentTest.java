package org.example;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest {
    @Test
    void allocatesIdsAndPrintsOnlyAssignmentDetails() {
        int next = Assignment.getNextId();
        Assignment quiz = new Assignment("Quiz 1", 25);
        Assignment exam = new Assignment("Exam", 75);
        assertEquals(next, Integer.parseInt(quiz.getAssignmentId().substring(1)));
        assertEquals(next + 1, Integer.parseInt(exam.getAssignmentId().substring(1)));
        quiz.addStudentSlot();
        quiz.setScore(0, 57);
        quiz.setAssignmentName("Quiz 2");
        quiz.setWeight(30);
        String text = quiz.toString();
        assertTrue(text.contains(quiz.getAssignmentId()));
        assertTrue(text.contains("Quiz 2"));
        assertTrue(text.contains("30.0"));
        assertFalse(text.contains("scores"));
        assertFalse(text.contains("57]"));
    }

    @Test
    void averagesOnlyEnteredScoresAndIncludesZero() {
        Assignment quiz = new Assignment("Quiz", 100);
        assertEquals(0.0, quiz.calcAssignmentAvg());
        quiz.addStudentSlot();
        quiz.addStudentSlot();
        quiz.addStudentSlot();
        assertEquals(Arrays.asList(null, null, null), quiz.getScores());
        quiz.setScore(0, 0);
        quiz.setScore(2, 81);
        assertEquals(40.5, quiz.calcAssignmentAvg());
        quiz.removeStudentSlot(1);
        assertEquals(List.of(0, 81), quiz.getScores());
        quiz.setScore(1, null);
        assertEquals(Arrays.asList(0, null), quiz.getScores());
    }

    @Test
    void checksManualScoresAndProtectsTheRosterSize() {
        Assignment quiz = new Assignment("Quiz", 100);
        quiz.addStudentSlot();
        quiz.setScore(0, 100);
        assertThrows(IllegalArgumentException.class, () -> quiz.setScore(0, -1));
        assertThrows(IllegalArgumentException.class, () -> quiz.setScore(0, 101));
        assertThrows(IndexOutOfBoundsException.class, () -> quiz.setScore(1, 80));
        assertThrows(UnsupportedOperationException.class, () -> quiz.getScores().add(43));
        assertEquals(List.of(100), quiz.getScores());
    }

    @Test
    void everyBucketCanReachBothEndsOfItsRequiredRange() {
        int[] minimum = {0, 60, 60, 70, 70, 80, 80, 80, 80, 90, 90};
        int[] maximum = {59, 69, 69, 79, 79, 89, 89, 89, 89, 100, 100};
        for (int bucket = 0; bucket <= 10; bucket++) {
            assertEquals(minimum[bucket], Assignment.drawScore(endpointDraw(bucket, false)));
            assertEquals(maximum[bucket], Assignment.drawScore(endpointDraw(bucket, true)));
        }
    }

    private Random endpointDraw(int bucket, boolean upper) {
        return new Random() {
            private boolean first = true;

            @Override
            public int nextInt(int bound) {
                if (first) {
                    first = false;
                    assertEquals(11, bound);
                    return bucket;
                }
                return upper ? bound - 1 : 0;
            }
        };
    }

    @Test
    void fillsExactlyOneScorePerRegisteredStudent() {
        Assignment exam = new Assignment("Exam", 100);
        exam.generateRandomScore();
        assertTrue(exam.getScores().isEmpty());
        for (int i = 0; i < 12; i++) {
            exam.addStudentSlot();
        }
        exam.generateRandomScore();
        assertEquals(12, exam.getScores().size());
        for (int score : exam.getScores()) {
            assertTrue(score >= 0 && score <= 100);
        }
    }
}
