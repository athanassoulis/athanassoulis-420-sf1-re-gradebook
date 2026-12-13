# Programming 1 gradebook

**Student name** Alexi Thanassoulis

**Student number** 2687736

A Java console gradebook for 420-SF1-RE. The program stores students, departments, courses and assignments. It registers students in courses, generates assignment scores, calculates weighted final scores and displays a score table.

## Run

Open the project with JDK 21 and Maven 3.9 or later. From the directory containing pom.xml, run:

```sh
mvn clean test
java -cp target/classes org.example.Main
```

In IntelliJ IDEA, open pom.xml as a Maven project and run Main.main. The project uses Lombok for ordinary accessors and basic object methods, and JUnit Jupiter for testing.

## Scores

The example uses three assignments worth 10 percent each and two exams worth 30 and 40 percent.

| Student | Assignment01 | Assignment02 | Assignment03 | Exam01 | Exam02 | Final score |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Ethan Collins | 82 | 82 | 76 | 85 | 80 | 82 |
| Lucas Bennett | 97 | 92 | 84 | 67 | 90 | 83 |
| Ava Harrington | 91 | 68 | 82 | 83 | 83 | 82 |
| Average | 90 | 81 | 81 | 78 | 84 | |

Ethan's final score is 82(.10) + 82(.10) + 76(.10) + 85(.30) + 80(.40) = 81.5, rounded to 82. The first assignment average is (82 + 97 + 91) / 3 = 90.

- Registration from Student or Course updates both course lists and adds empty score positions. Registering twice returns false.
- Dropping a course removes the student's score positions. Registering again adds new empty positions at the end.
- Assignment.setScore records an integer score from 0 to 100, or null for a missing score. Invalid positions and invalid scores leave the list unchanged.
- Assignment averages count entered zeros and skip missing scores. A missing table entry is shown as a dash.
- Final scores require assignment weights totaling 100 percent and all assignment scores. The final is rounded after the weighted sum. A pending final is null in the final-score list and -1 in calcStudentsAverage.
- List getters use loops to return separate lists. Adding or removing an element in a returned list does not change enrollment or score positions. The student, course and assignment objects in those lists remain the same objects.

## Classes

[Class diagram](docs/class-diagram.png)

The diagram lists every handwritten production method, including constructors and private and package helpers. Static fields and methods are underlined. Ordinary Lombok-generated accessors and object methods are not listed.

Names are stored in title case. Department names accept English letters, the French accented letters listed by the validator, and spaces. Digits and punctuation are rejected. An invalid department constructor leaves the ID and name null.

Postal codes contain six alternating English letters and digits. Valid codes are stored in uppercase. An invalid address constructor leaves reference fields null and the int street number at 0. An invalid update keeps the previous postal code.

Department, student, assignment and course counters start at one. The first IDs are D01, S000001, A01 and C-D01-01. Course numbers increase across departments. Department and course numbers use 01 through 99. Creating a course with an invalid department or after the course numbers are used leaves its descriptive fields at their default values and does not consume an ID.

Student and Course use the typed equals methods shown in the object-oriented programming lesson to compare their generated identifiers. Enrollment uses the original student and course objects. The lists store those same objects.

## Tests

Tests cover validation, ID generation, summaries, registration, dropping courses, list copies, missing scores, weighted calculations, random score ranges and the score table. Test methods use assertEquals with ordinary calls, arrays and loops.
