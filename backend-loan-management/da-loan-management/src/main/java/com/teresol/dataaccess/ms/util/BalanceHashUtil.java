package com.teresol.dataaccess.ms.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Backend HMAC-SHA256 integrity hash utility for customer account ledger balances
 * and GL account balances. Prevents direct-DB tampering because forging a valid
 * hash_balance requires the backend secret (app.security.balance-hmac-secret).
 */
@ApplicationScoped
public class BalanceHashUtil {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final HexFormat HEX = HexFormat.of();

    @ConfigProperty(
            name = "app.security.balance-hmac-secret",
            defaultValue = "ahbs-dev-balance-hmac-secret-2026")
    String hmacSecret;

    public String computeAccountHash(
            String branchCode,
            String accountType,
            String customerNo,
            String runNumber,
            String checkDigit,
            BigDecimal ledgerBalance) {
        String payload = String.join(
                "|",
                requirePart(branchCode, "branchCode"),
                requirePart(accountType, "accountType"),
                requirePart(customerNo, "customerNo"),
                requirePart(runNumber, "runNumber"),
                requirePart(checkDigit, "checkDigit"),
                formatBalance(ledgerBalance));
        return hmacSha256Hex(payload);
    }

    public boolean verifyAccountHash(
            String branchCode,
            String accountType,
            String customerNo,
            String runNumber,
            String checkDigit,
            BigDecimal ledgerBalance,
            String storedHash) {
        if (storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String expected = computeAccountHash(
                branchCode, accountType, customerNo, runNumber, checkDigit, ledgerBalance);
        return constantTimeEquals(expected, storedHash.trim().toLowerCase());
    }

    public String computeGlHash(
            String branchCode,
            String iden,
            String mainHead,
            String subHead1,
            String subHead2,
            String runNumber,
            String checkDigit,
            BigDecimal balance) {
        String payload = String.join(
                "|",
                requirePart(branchCode, "branchCode"),
                requirePart(iden, "iden"),
                requirePart(mainHead, "mainHead"),
                requirePart(subHead1, "subHead1"),
                requirePart(subHead2, "subHead2"),
                requirePart(runNumber, "runNumber"),
                requirePart(checkDigit, "checkDigit"),
                formatBalance(balance));
        return hmacSha256Hex(payload);
    }

    public boolean verifyGlHash(
            String branchCode,
            String iden,
            String mainHead,
            String subHead1,
            String subHead2,
            String runNumber,
            String checkDigit,
            BigDecimal balance,
            String storedHash) {
        if (storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String expected = computeGlHash(
                branchCode, iden, mainHead, subHead1, subHead2, runNumber, checkDigit, balance);
        return constantTimeEquals(expected, storedHash.trim().toLowerCase());
    }

    public String hmacSha256Hex(String payload) {
        Objects.requireNonNull(payload, "payload is required");
        if (hmacSecret == null || hmacSecret.isBlank()) {
            throw new IllegalStateException("app.security.balance-hmac-secret is not configured");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(
                    hmacSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HEX.formatHex(digest);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to compute HMAC-SHA256 balance hash", e);
        }
    }

    private static String formatBalance(BigDecimal balance) {
        BigDecimal safe = balance == null ? BigDecimal.ZERO : balance;
        return safe.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String requirePart(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required for balance hash");
        }
        return value.trim();
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8));
    }
}
