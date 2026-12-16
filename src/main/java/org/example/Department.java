package org.example;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.util.Util;

/** Stores a department name and its generated ID. */
@Getter
@ToString
@EqualsAndHashCode
public class Department {
    private static final int MAX_DEPARTMENT_NUMBER = 99;
    @Getter
    private static int nextId = 1;
    private String departmentId;
    private String departmentName;

    /**
     * Creates a department when the name is valid.
     * @param departmentName the department name
     */
    public Department(String departmentName) {
        setDepartmentName(departmentName);
    }

    /**
     * Checks a department name for letters and spaces.
     * @param departmentName the department name to check
     * @return true if the name contains supported letters and spaces only
     */
    public static boolean isDepartmentNameValid(String departmentName) {
        if (departmentName == null || departmentName.isBlank()) {
            return false;
        }
        String letters = "abcdefghijklmnopqrstuvwxyzàâäçéèêëîïôöùûüÿæœ";
        String name = departmentName.toLowerCase();
        for (int index = 0; index < name.length(); index++) {
            char character = name.charAt(index);
            if (character != ' ' && letters.indexOf(character) == -1) {
                return false;
            }
        }
        return true;
    }

    /**
     * Stores a valid name and assigns an ID on the first valid update.
     * @param departmentName the new department name
     */
    public void setDepartmentName(String departmentName) {
        if (!isDepartmentNameValid(departmentName)) {
            return;
        }
        if (departmentId == null) {
            if (nextId > MAX_DEPARTMENT_NUMBER) {
                return;
            }
            departmentId = String.format("D%02d", nextId++);
        }
        this.departmentName = Util.toTitleCase(departmentName);
    }
}
