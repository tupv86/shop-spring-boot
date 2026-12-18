package vn.learning.shop.payment;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VnpaySignerTest {

    @Test
    void canonicalQuerySortsEncodesAndSkipsEmptyAndHashFields() {
        Map<String, String> p = new HashMap<>();
        p.put("vnp_TxnRef", "5T120000");
        p.put("vnp_OrderInfo", "Thanh toan don hang 5");
        p.put("vnp_Amount", "10000000");
        p.put("vnp_BankCode", "");
        p.put("vnp_SecureHash", "abc");
        p.put("vnp_SecureHashType", "HmacSHA512");
        assertEquals("vnp_Amount=10000000&vnp_OrderInfo=Thanh+toan+don+hang+5&vnp_TxnRef=5T120000",
                VnpaySigner.canonicalQuery(p));
    }

    @Test
    void hmacMatchesIndependentImplementation() {
        // Gia tri tham chieu tinh bang System.Security.Cryptography.HMACSHA512 cua .NET
        assertEquals("685447a3fa2d5d6fa0350ee9d8ec08bfe2470e2fe6953ecbde1e4abd1860a536"
                        + "670e7548ec70596c5a03e76926aabc1dd389a7dc36b0c019bca0a9b2c4c18470",
                VnpaySigner.hmacSha512("SECRET123",
                        "vnp_Amount=10000000&vnp_OrderInfo=Thanh+toan+don+hang+5&vnp_TxnRef=5T120000"));
    }

    @Test
    void verifyAcceptsValidAndRejectsTampered() {
        Map<String, String> p = new HashMap<>(Map.of("vnp_Amount", "10000000", "vnp_TxnRef", "5T120000",
                "vnp_ResponseCode", "00"));
        p.put("vnp_SecureHash", VnpaySigner.sign(p, "SECRET123").toUpperCase());
        assertTrue(VnpaySigner.verify(p, "SECRET123"), "chu ky viet hoa van hop le");
        assertFalse(VnpaySigner.verify(p, "SAI_SECRET"));
        p.put("vnp_Amount", "1");
        assertFalse(VnpaySigner.verify(p, "SECRET123"), "sua so tien thi chu ky phai sai");
        p.remove("vnp_SecureHash");
        assertFalse(VnpaySigner.verify(p, "SECRET123"));
    }
}