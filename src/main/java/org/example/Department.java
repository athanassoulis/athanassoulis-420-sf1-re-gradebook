package org.example;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.util.Util;

import java.util.Locale;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Department {
    @Getter private static int nextId = 1;
    @EqualsAndHashCode.Include private String departmentId;
    private String departmentName;

    public Department(String departmentName) {
        setDepartmentName(departmentName);
    }

    public static boolean isDepartmentNameValid(String departmentName) {
        return departmentName != null && !departmentName.isBlank()
                && departmentName.matches("[\\p{L} ]+");
    }

    public void setDepartmentName(String departmentName) {
        if (!isDepartmentNameValid(departmentName)) {
            return;
        }
        if (departmentId == null) {
            if (nextId > 99) {
                throw new IllegalStateException("All two-digit department IDs have been used.");
            }
            departmentId = String.format(Locale.ROOT, "D%02d", nextId++);
        }
        this.departmentName = Util.toTitleCase(departmentName);
    }
}
