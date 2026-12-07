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
    @Getter private static int nextId = 1;

    @ToString.Include private final String assignmentId;
    @ToString.Include @Setter private String assignmentName;
    @ToString.Include @Setter private double weight;
    private final List<Integer> scores = new ArrayList<>();

    public Assignment(String assignmentName, double weight) {
        this.assignmentId = String.format(Locale.ROOT, "A%02d", nextId++);
        this.assignmentName = assignmentName;
        this.weight = weight;
    }

    public List<Integer> getScores() {
        return Collections.unmodifiableList(scores);
    }

    // Only Course changes the number or order of rows.
    void addStudentSlot() {
        scores.add(null);
    }

    void removeStudentSlot(int index) {
        scores.remove(index);
    }

    public void setScore(int studentIndex, Integer score) {
        if (score != null && (score < 0 || score > 100)) {
            throw new IllegalArgumentException("A score must be between 0 and 100.");
        }
        scores.set(studentIndex, score);
    }

    public double calcAssignmentAvg() {
        int sum = 0;
        int count = 0;
        for (Integer score : scores) {
            if (score != null) {
                sum += score;
                count++;
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public void generateRandomScore() {
        for (int i = 0; i < scores.size(); i++) {
            scores.set(i, drawScore(RANDOM));
        }
    }

    static int drawScore(Random random) {
        int bucket = random.nextInt(11);
        if (bucket == 0) {
            return random.nextInt(60);
        }
        if (bucket <= 2) {
            return 60 + random.nextInt(10);
        }
        if (bucket <= 4) {
            return 70 + random.nextInt(10);
        }
        if (bucket <= 8) {
            return 80 + random.nextInt(10);
        }
        return 90 + random.nextInt(11);
    }
}
