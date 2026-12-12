package org.example;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Stores an assignment and its scores in course roster order. */
@Getter
public class Assignment {
    private static final Random RANDOM = new Random();
    @Getter
    private static int nextId = 1;
    private final String assignmentId;
    @Setter
    private String assignmentName;
    @Setter
    private double weight;
    private final List<Integer> scores = new ArrayList<>();

    /**
     * Creates an assignment with an empty score list.
     * @param assignmentName the assignment name
     * @param weight the assignment weight as a percentage
     */
    public Assignment(String assignmentName, double weight) {
        assignmentId = String.format("A%02d", nextId++);
        this.assignmentName = assignmentName;
        this.weight = weight;
    }

    /**
     * Copies the scores in course roster order.
     * @return a separate list containing the scores
     */
    public List<Integer> getScores() {
        List<Integer> copy = new ArrayList<>();
        for (Integer score : scores) {
            copy.add(score);
        }
        return copy;
    }

    /**
     * Reads the score at a roster position.
     * @param index the roster position
     * @return the score, or null if the position is empty or does not exist
     */
    Integer scoreAt(int index) {
        if (index >= 0 && index < scores.size()) {
            return scores.get(index);
        }
        return null;
    }

    /** Adds an empty score for a new student. */
    void addStudentSlot() {
        scores.add(null);
    }

    /**
     * Removes the score at a roster position.
     * @param index the roster position to remove
     */
    void removeStudentSlot(int index) {
        if (index >= 0 && index < scores.size()) {
            scores.remove(index);
        }
    }

    /**
     * Stores a score at a valid roster position.
     * @param studentIndex the roster position
     * @param score the score from 0 to 100, or null to clear the score
     */
    public void setScore(int studentIndex, Integer score) {
        if (studentIndex < 0 || studentIndex >= scores.size()) {
            return;
        }
        if (score == null || (score >= 0 && score <= 100)) {
            scores.set(studentIndex, score);
        }
    }

    /**
     * Calculates the average of the entered scores.
     * @return the average, or 0.0 if no score has been entered
     */
    public double calcAssignmentAvg() {
        Double average = averageOfEnteredScores();
        return average == null ? 0.0 : average;
    }

    /**
     * Calculates the average without counting empty score positions.
     * @return the average, or null if no score has been entered
     */
    Double averageOfEnteredScores() {
        int sum = 0;
        int count = 0;
        for (Integer score : scores) {
            if (score != null) {
                sum += score;
                count++;
            }
        }
        return count == 0 ? null : (double) sum / count;
    }

    /** Generates a score for every student position. */
    public void generateRandomScore() {
        for (int index = 0; index < scores.size(); index++) {
            scores.set(index, drawScore(RANDOM));
        }
    }

    /**
     * Generates a score from one of the eleven grade buckets.
     * @param random the random number generator
     * @return the generated score
     */
    static int drawScore(Random random) {
        int bucket = random.nextInt(0, 11);
        int[] range = scoreRange(bucket);
        return random.nextInt(range[0], range[1] + 1);
    }

    /**
     * Selects the minimum and maximum score for a grade bucket.
     * @param bucket the bucket number from 0 to 10
     * @return an array containing the inclusive minimum and maximum score
     */
    static int[] scoreRange(int bucket) {
        if (bucket == 0) {
            return new int[]{0, 59};
        }
        if (bucket <= 2) {
            return new int[]{60, 69};
        }
        if (bucket <= 4) {
            return new int[]{70, 79};
        }
        if (bucket <= 8) {
            return new int[]{80, 89};
        }
        return new int[]{90, 100};
    }

    /**
     * Converts the assignment ID, name and weight to a string.
     * @return the assignment details
     */
    @Override
    public String toString() {
        return "Assignment{assignmentId=" + assignmentId + ", assignmentName=" + assignmentName
                + ", weight=" + weight + "}";
    }
}
