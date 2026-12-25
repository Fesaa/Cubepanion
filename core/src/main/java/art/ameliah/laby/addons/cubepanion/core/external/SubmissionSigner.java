package art.ameliah.laby.addons.cubepanion.core.external;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SubmissionSigner {

  private static final String CONTEXT = "cubepanion-leaderboard-v1";

  private SubmissionSigner() {
  }

  public static Map<String, String> sign(PlayerCertificate certificate, byte[] body, long timestamp)
      throws GeneralSecurityException {
    Signature signature = Signature.getInstance("SHA256withRSA");
    signature.initSign(certificate.privateKey());
    signature.update((CONTEXT + "\n" + timestamp + "\n").getBytes(StandardCharsets.UTF_8));
    signature.update(body);

    Base64.Encoder encoder = Base64.getEncoder();
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("X-Player-Key", encoder.encodeToString(certificate.publicKey().getEncoded()));
    headers.put("X-Player-Key-Expires", Long.toString(certificate.expiresAt()));
    headers.put("X-Player-Key-Signature", encoder.encodeToString(certificate.keySignature()));
    headers.put("X-Signature-Timestamp", Long.toString(timestamp));
    headers.put("X-Signature", encoder.encodeToString(signature.sign()));
    return headers;
  }
}
