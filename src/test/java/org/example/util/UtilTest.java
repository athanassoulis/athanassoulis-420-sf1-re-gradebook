package org.example.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {
    @Test
    void convertsEverySpaceSeparatedWord() {
        assertEquals("Computer Science And Math", Util.toTitleCase("cOMpUter sciENCE aND MATH"));
        assertEquals("Yi Wang", Util.toTitleCase("  yI   wANG  "));
        assertEquals("Émilie A 1", Util.toTitleCase("éMILIE a 1"));
    }

    @Test
    void handlesMissingAndBlankNames() {
        assertNull(Util.toTitleCase(null));
        assertEquals("", Util.toTitleCase(""));
        assertEquals("", Util.toTitleCase("   "));
    }
}
