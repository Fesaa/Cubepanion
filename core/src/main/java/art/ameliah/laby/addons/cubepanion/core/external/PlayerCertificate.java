package art.ameliah.laby.addons.cubepanion.core.external;

import java.security.PrivateKey;
import java.security.PublicKey;

public record PlayerCertificate(PrivateKey privateKey, PublicKey publicKey, long expiresAt, byte[] keySignature) {
}
