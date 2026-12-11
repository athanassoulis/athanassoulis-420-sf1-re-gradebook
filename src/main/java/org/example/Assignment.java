package org.example;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Getter
@ToString(onlyExplicitlyIncluded = true)
public class Assignment {
    private static final Random RANDOM = new Random();

    @Getter
    private static int nextId = 1;

    @ToString.Include
    private final String assignmentId;

    @ToString.Include
    @Setter
    private String assignmentName;

    @ToString.Include
    @Setter
    private double weight;
    private final List<Integer> scores = new ArrayList<>();

    public Assignment(String assignmentName, double weight) {
        this.assignmentId = String.format(Locale.ROOT, "A%02d", nextId++);
        this.assignmentName = assignmentName;
        this.weight = weight;
    }

    /**
     * Returns the assignment scores in course roster order.
     *
     * @return a read-only list that can contain ungraded null entries
     */
    public List<Integer> getScores() {
        return Collections.unmodifiableList(scores);
    }

    void addStudentSlot() {
        scores.add(null);
    }

    void removeStudentSlot(int index) {
        scores.remove(index);
    }

    /**
     * Records or clears a grade at the given roster position.
     *
     * @param studentIndex the zero-based roster position
     * @param score the grade, or null to clear it
     * @throws IllegalArgumentException if a non-null score lies outside 0 through 100
     * @throws IndexOutOfBoundsException if the roster position does not exist
     */
    public void setScore(int studentIndex, Integer score) {
        if (score != null && (score < 0 || score > 100)) {
            throw new IllegalArgumentException("A score must be between 0 and 100.");
        }
        scores.set(studentIndex, score);
    }

    /**
     * Calculates the mean of the entered grades.
     *
     * @return the mean, or 0.0 when all grades are missing
     */
    public double calcAssignmentAvg() {
        Double average = averageOfEnteredScores();
        return average == null ? 0.0 : average;
    }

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

    /** Replaces each roster slot with a randomly drawn grade. */
    public void generateRandomScore() {
        for (int i = 0; i < scores.size(); i++) {
            scores.set(i, drawScore(RANDOM));
        }
    }

    static int drawScore(Random random) {
        int bucket = random.nextInt(11);
        int[] range = scoreRange(bucket);
        return random.nextInt(range[0], range[1] + 1);
    }

    /** Returns the inclusive minimum and maximum for a bucket from 0 through 10. */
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
}
