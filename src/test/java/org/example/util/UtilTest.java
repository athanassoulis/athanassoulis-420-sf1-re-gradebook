package org.example.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests title case conversion. */
class UtilTest {
    /** Checks each word and repeated spaces. */
    @Test
    void testTitleCase() {
        assertEquals("Computer Science And Math", Util.toTitleCase("cOMpUter sciENCE aND MATH"));
        assertEquals("Yi Wang", Util.toTitleCase("  yI   wANG  "));
        assertEquals("Émilie A 1", Util.toTitleCase("éMILIE a 1"));
    }

    /** Checks null, empty and space-only input. */
    @Test
    void testMissingNames() {
        assertEquals(null, Util.toTitleCase(null));
        assertEquals("", Util.toTitleCase(""));
        assertEquals("", Util.toTitleCase("   "));
    }
}
