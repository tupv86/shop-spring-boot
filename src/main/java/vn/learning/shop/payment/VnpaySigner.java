package vn.learning.shop.payment;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tao va kiem tra chu ky vnp_SecureHash theo dac ta VNPAY 2.1.x:
 *  1. Bo cac tham so rong, bo vnp_SecureHash / vnp_SecureHashType.
 *  2. Sap xep ten tham so theo bang chu cai.
 *  3. Ghep "ten=giatri" bang "&", trong do GIA TRI DA URL-ENCODE (US-ASCII) - giong code demo chinh thuc.
 *  4. HMAC-SHA512 voi Hash Secret, ra chuoi hex.
 * Luu y: code mau Java trong file PDF (MD5, gia tri chua encode) da cu, khong dung.
 */
public final class VnpaySigner {

    public static final String SECURE_HASH = "vnp_SecureHash";
    public static final String SECURE_HASH_TYPE = "vnp_SecureHashType";

    private VnpaySigner() {
    }

    /** Chuoi query da sap xep va encode, KHONG kem vnp_SecureHash. Dung chung cho ca ky lan query URL. */
    public static String canonicalQuery(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : new TreeMap<>(params).entrySet()) {
            String key = e.getKey();
            String value = e.getValue();
            if (value == null || value.isEmpty() || SECURE_HASH.equals(key) || SECURE_HASH_TYPE.equals(key)) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(encode(key)).append('=').append(encode(value));
        }
        return sb.toString();
    }

    public static String sign(Map<String, String> params, String secret) {
        return hmacSha512(secret, canonicalQuery(params));
    }

    /** Kiem tra chu ky VNPAY gui ve. So sanh thoi gian hang so de tranh tan cong do thoi gian. */
    public static boolean verify(Map<String, String> params, String secret) {
        String received = params.get(SECURE_HASH);
        if (received == null || received.isBlank()) {
            return false;
        }
        String expected = sign(params, secret);
        return MessageDigest.isEqual(
                expected.toLowerCase().getBytes(StandardCharsets.US_ASCII),
                received.trim().toLowerCase().getBytes(StandardCharsets.US_ASCII));
    }

    public static String hmacSha512(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Khong tao duoc HMAC-SHA512", e);
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.US_ASCII);
    }
}