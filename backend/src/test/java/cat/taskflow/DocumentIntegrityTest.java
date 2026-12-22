package cat.taskflow;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DocumentIntegrityTest {
    // Claus de test públiques; mai no s'utilitzen a l'entorn real.
    private static final String KEY = "000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f";
    private static final String EXPECTED = "42cefb64f785365f7be57b2fa5dc2164029b702d49c58b2e694f122243dc2288";
    private static byte[] bytes(String s) { return s.getBytes(StandardCharsets.UTF_8); }
    private final DocumentIntegrity integrity = new DocumentIntegrity(KEY);

    @Test void knownVectorAndValidDocument() {
        assertEquals(EXPECTED, integrity.tag(bytes("TaskFlow F4")));
        assertTrue(integrity.verifies(bytes("TaskFlow F4"), EXPECTED));
    }
    @Test void alteredBytesAndWrongTag() {
        assertFalse(integrity.verifies(bytes("TaskFlow F5"), EXPECTED));
        assertFalse(integrity.verifies(bytes("TaskFlow F4"), "00".repeat(32)));
    }
    @Test void wrongKeyFails() {
        assertFalse(new DocumentIntegrity("ff".repeat(32)).verifies(bytes("TaskFlow F4"), EXPECTED));
    }
    @Test void rejectLegacyAndMalformedTags() {
        for (String tag : new String[]{null, "", "PENDENT_F4", "gg".repeat(32), "00"}) {
            assertFalse(integrity.verifies(bytes("TaskFlow F4"), tag));
        }
    }
    @Test void rejectMissingAndInvalidKeys() {
        for (String key : new String[]{null, "", "00", "gg".repeat(32)}) {
            assertThrows(IllegalStateException.class, () -> new DocumentIntegrity(key));
        }
    }
}
