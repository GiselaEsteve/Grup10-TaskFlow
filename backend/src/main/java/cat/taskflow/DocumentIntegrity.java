package cat.taskflow;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** HMAC dels bytes exactes del document; no autentica les metadades. */
final class DocumentIntegrity {
    private static final String ALGORITHM = "HmacSHA256";
    private static final HexFormat HEX = HexFormat.of();
    private final SecretKeySpec key;

    DocumentIntegrity(String hexKey) {
        if (hexKey == null || !hexKey.matches("[0-9a-fA-F]{64}")) {
            throw new IllegalStateException("TASKFLOW_HMAC_KEY requereix 32 bytes en hexadecimal");
        }
        key = new SecretKeySpec(HEX.parseHex(hexKey), ALGORITHM);
    }

    private byte[] mac(byte[] bytes) {
        try {
            // Mac no és thread-safe: instància nova per operació.
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return mac.doFinal(bytes);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Control criptogràfic no disponible", ex);
        }
    }

    String tag(byte[] bytes) {
        return HEX.formatHex(mac(bytes));
    }

    boolean verifies(byte[] bytes, String storedTag) {
        // També rebutja etiquetes provisionals de F3, buides o malformades.
        if (storedTag == null || !storedTag.matches("[0-9a-f]{64}")) return false;
        return MessageDigest.isEqual(mac(bytes), HEX.parseHex(storedTag));
    }
}
