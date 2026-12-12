package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests address validation and updates. */
class AddressTest {
    /** Checks valid postal codes and invalid formats. */
    @Test
    void testPostalCodeValidation() {
        assertEquals(true, Address.isPostalCodeValid("A1B2C3"));
        assertEquals(true, Address.isPostalCodeValid("h4l3X9"));
        assertEquals(false, Address.isPostalCodeValid(null));
        String[] invalid = {"", "H4L 3X9", "1A2B3C", "H4L3X", "H4L3X90", "H4L3X!"};
        for (String code : invalid) {
            assertEquals(false, Address.isPostalCodeValid(code));
        }
    }

    /** Checks the default fields after an invalid postal code. */
    @Test
    void testInvalidConstructor() {
        Address address = new Address(821, "Main", "Montréal", Province.QC, "bad");
        assertEquals(0, address.getStreetNo());
        assertEquals(null, address.getStreet());
        assertEquals(null, address.getCity());
        assertEquals(null, address.getProvince());
        assertEquals(null, address.getPostalCode());
    }

    /** Checks uppercase storage and invalid updates. */
    @Test
    void testPostalCodeSetter() {
        Address address = new Address(821, "Main", "Montréal", Province.QC, "h4l3x9");
        assertEquals("H4L3X9", address.getPostalCode());
        address.setPostalCode("a1b2c3");
        address.setPostalCode("A1B 2C3");
        address.setPostalCode(null);
        assertEquals("A1B2C3", address.getPostalCode());
    }

    /** Checks address accessors, comparison and province values. */
    @Test
    void testAddressFields() {
        Address address = new Address(1, "Main", "Laval", Province.QC, "a1b2c3");
        address.setStreetNo(2);
        address.setStreet("King");
        address.setCity("Kingston");
        address.setProvince(Province.ON);
        Address copy = new Address(2, "King", "Kingston", Province.ON, "A1B2C3");
        assertEquals(copy, address);
        assertEquals(true, address.toString().contains("Kingston"));
        assertEquals(10, Province.values().length);
        assertEquals(2, Gender.values().length);
    }
}
