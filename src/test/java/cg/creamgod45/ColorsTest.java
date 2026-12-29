package cg.creamgod45;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorsTest {
    @Test
    void translatesKnownCodes() {
        assertEquals("\u00A75\u00A7lHi \u00A7r!", Colors.translate("&5&LHi &r!"));
    }

    @Test
    void leavesOtherAmpersandsAlone() {
        assertEquals("A & B &z &", Colors.translate("A & B &z &"));
    }

    @Test
    void nullBecomesEmpty() {
        assertEquals("", Colors.translate(null));
    }
}
