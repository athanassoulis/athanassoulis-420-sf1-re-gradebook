package org.example;

import org.example.util.Util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests validation at each character position. */
class ValidationTest {
    /** Checks all three letter positions and all three digit positions. */
    @Test
    void testEveryPostalCodePosition() {
        String valid = "A1B2C3";
        for (int index = 0; index < valid.length(); index++) {
            String invalid = valid.substring(0, index) + "!" + valid.substring(index + 1);
            assertEquals(false, Address.isPostalCodeValid(invalid));
        }
        assertEquals(true, Address.isPostalCodeValid("Z0Y9X0"));
        assertEquals(false, Address.isPostalCodeValid("É1B2C3"));
    }

    /** Checks English and French letters separately from punctuation and digits. */
    @Test
    void testDepartmentNameBoundaries() {
        assertEquals(true, Department.isDepartmentNameValid("ÉTUDES FRANÇAISES"));
        assertEquals(true, Department.isDepartmentNameValid("Œuvres Et Arts"));
        String[] invalid = {"Science1", "Sc1ence", "1Science", "Science!", " Science\n", "A_B"};
        for (String name : invalid) {
            assertEquals(false, Department.isDepartmentNameValid(name));
        }
    }

    /** Checks one-letter words and spaces at the ends of names. */
    @Test
    void testTitleCaseBoundaries() {
        assertEquals("A B C", Util.toTitleCase("  a   B c  "));
        assertEquals("É", Util.toTitleCase("é"));
        assertEquals("", Util.toTitleCase("     "));
    }
}
