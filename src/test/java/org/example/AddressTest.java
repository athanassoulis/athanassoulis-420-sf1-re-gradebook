package org.example;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {
    @Test
    void acceptsExactlyThreeLetterDigitPairs() {
        assertTrue(Address.isPostalCodeValid("A1B2C3"));
        assertTrue(Address.isPostalCodeValid("h4l3X9"));
        assertFalse(Address.isPostalCodeValid(null));
        for (String invalid : new String[]{"", "H4L 3X9", "1A2B3C", "H4L3X", "H4L3X90", "H4L3X!"}) {
            assertFalse(Address.isPostalCodeValid(invalid), invalid);
        }
    }

    @Test
    void invalidConstructorLeavesAllFieldsAtTheirDefaults() {
        Address address = new Address(821, "Main", "Montréal", Province.QC, "bad");
        assertEquals(0, address.getStreetNo());
        assertNull(address.getStreet());
        assertNull(address.getCity());
        assertNull(address.getProvince());
        assertNull(address.getPostalCode());
    }

    @Test
    void normalizesCodesAndKeepsTheLastValidValue() {
        Address address = new Address(821, "Main", "Montréal", Province.QC, "h4l3x9");
        assertEquals("H4L3X9", address.getPostalCode());
        address.setPostalCode("a1b2c3");
        address.setPostalCode("A1B 2C3");
        address.setPostalCode(null);
        assertEquals("A1B2C3", address.getPostalCode());
    }

    @Test
    void comparesAndPrintsTheCurrentAddressFields() {
        Address address = new Address(1, "Main", "Laval", Province.QC, "a1b2c3");
        address.setStreetNo(2);
        address.setStreet("King");
        address.setCity("Kingston");
        address.setProvince(Province.ON);
        Address copy = new Address(2, "King", "Kingston", Province.ON, "A1B2C3");
        assertEquals(copy, address);
        assertEquals(copy.hashCode(), address.hashCode());
        assertTrue(address.toString().contains("Kingston"));
        assertEquals(Set.of(Province.AB, Province.BC, Province.MB, Province.NB, Province.NL,
                Province.NS, Province.ON, Province.PE, Province.QC, Province.SK), Set.of(Province.values()));
    }
}
