package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentTest {
    @Test
    void acceptsLettersAndSpacesButRequiresAName() {
        assertTrue(Department.isDepartmentNameValid("Études Françaises"));
        assertTrue(Department.isDepartmentNameValid(" computer   science "));
        assertFalse(Department.isDepartmentNameValid(null));
        for (String invalid : new String[]{"", "   ", "Math 101", "Arts-Sciences", "A\tB"}) {
            assertFalse(Department.isDepartmentNameValid(invalid));
        }
    }

    @Test
    void allocatesSequentialIdsOnlyForValidDepartments() {
        int next = Department.getNextId();
        Department invalid = new Department("Math!");
        assertNull(invalid.getDepartmentId());
        assertNull(invalid.getDepartmentName());
        assertEquals(next, Department.getNextId());

        Department first = new Department("computer SCIENCE");
        Department second = new Department("MATH");
        assertTrue(first.getDepartmentId().matches("D[0-9]{2}"));
        assertEquals(next, Integer.parseInt(first.getDepartmentId().substring(1)));
        assertEquals(next + 1, Integer.parseInt(second.getDepartmentId().substring(1)));
        assertNotEquals(first, second);
        assertEquals("Computer Science", first.getDepartmentName());
    }

    @Test
    void validatesRenamesAndAssignsAnIdOnce() {
        Department department = new Department("123");
        department.setDepartmentName("  ARTS   and   Sciences ");
        String id = department.getDepartmentId();
        int hash = department.hashCode();
        assertNotNull(id);
        assertEquals("Arts And Sciences", department.getDepartmentName());
        department.setDepartmentName("Arts & Sciences");
        assertEquals("Arts And Sciences", department.getDepartmentName());
        department.setDepartmentName("Fine Arts");
        assertEquals(id, department.getDepartmentId());
        assertEquals(hash, department.hashCode());
        assertTrue(department.toString().contains("Fine Arts"));
    }
}
