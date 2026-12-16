package org.example;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** Stores a street address and a postal code. */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class Address {
    private static final int POSTAL_CODE_LENGTH = 6;
    private int streetNo;
    private String street;
    private String city;
    private Province province;
    private String postalCode;

    /**
     * Creates an address when the postal code is valid.
     * @param streetNo the street number
     * @param street the street name
     * @param city the city name
     * @param province the province
     * @param postalCode the postal code
     */
    public Address(int streetNo, String street, String city, Province province, String postalCode) {
        if (isPostalCodeValid(postalCode)) {
            this.streetNo = streetNo;
            this.street = street;
            this.city = city;
            this.province = province;
            this.postalCode = postalCode.toUpperCase();
        }
    }

    /**
     * Checks the letter and digit positions in a postal code.
     * @param postalCode the postal code to check
     * @return true if the code contains three letter and digit pairs
     */
    public static boolean isPostalCodeValid(String postalCode) {
        if (postalCode == null || postalCode.length() != POSTAL_CODE_LENGTH) {
            return false;
        }
        for (int index = 0; index < postalCode.length(); index += 2) {
            char letter = postalCode.charAt(index);
            char digit = postalCode.charAt(index + 1);
            boolean isLetter = (letter >= 'A' && letter <= 'Z')
                    || (letter >= 'a' && letter <= 'z');
            if (!isLetter || digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    /**
     * Stores a valid postal code in uppercase.
     * @param postalCode the new postal code
     */
    public void setPostalCode(String postalCode) {
        if (isPostalCodeValid(postalCode)) {
            this.postalCode = postalCode.toUpperCase();
        }
    }
}
