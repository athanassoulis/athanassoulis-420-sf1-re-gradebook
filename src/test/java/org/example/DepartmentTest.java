package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests department names and generated IDs. */
class DepartmentTest {
    /** Checks letters, spaces and invalid name characters. */
    @Test
    void testNameValidation() {
        assertEquals(true, Department.isDepartmentNameValid("Études Françaises"));
        assertEquals(true, Department.isDepartmentNameValid(" computer   science "));
        assertEquals(false, Department.isDepartmentNameValid(null));
        String[] invalid = {"", "   ", "Math 101", "Arts-Sciences", "A\tB"};
        for (String name : invalid) {
            assertEquals(false, Department.isDepartmentNameValid(name));
        }
    }

    /** Checks that valid departments receive consecutive IDs. */
    @Test
    void testDepartmentIds() {
        int next = Department.getNextId();
        Department invalid = new Department("Math!");
        assertEquals(null, invalid.getDepartmentId());
        assertEquals(null, invalid.getDepartmentName());
        assertEquals(next, Department.getNextId());
        Department first = new Department("computer SCIENCE");
        Department second = new Department("MATH");
        assertEquals(String.format("D%02d", next), first.getDepartmentId());
        assertEquals(String.format("D%02d", next + 1), second.getDepartmentId());
        assertEquals("Computer Science", first.getDepartmentName());
        assertEquals(false, first.equals(second));
    }

    /** Checks name updates without changing an existing ID. */
    @Test
    void testDepartmentSetter() {
        Department department = new Department("123");
        department.setDepartmentName("  ARTS   and   Sciences ");
        String id = department.getDepartmentId();
        assertEquals(false, id == null);
        assertEquals("Arts And Sciences", department.getDepartmentName());
        department.setDepartmentName("Arts & Sciences");
        assertEquals("Arts And Sciences", department.getDepartmentName());
        department.setDepartmentName("Fine Arts");
        assertEquals(id, department.getDepartmentId());
        assertEquals(true, department.toString().contains("Fine Arts"));
    }
}
