package mx.ipn.upiicsa.web.contacts.ctrl;

import java.math.BigInteger;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/**
 * Codifica y decodifica referencias de URL amigables y no secuenciales para contactos.
 * Formato: <nombre-apellido>-<token5> (ej. "akira-takahashi-7k2m9")
 * Evita exponer IDs enteros secuenciales en la barra de direcciones sin alterar el esquema de BD.
 */
public final class ContactSlugCodec {
    private static final int MASK = 0xFFFFFF;
    private static final int PRIME = 0x9E3779;
    private static final int INV_PRIME = BigInteger.valueOf(PRIME)
            .modInverse(BigInteger.ONE.shiftLeft(24))
            .intValue();
    private static final int XOR_KEY = 0x5C52A7;
    private static final int TOKEN_LENGTH = 5;

    private ContactSlugCodec() {
    }

    public static String toSlug(Integer id, String fullName) {
        if (id == null || id <= 0) {
            return "";
        }
        String base = slugify(fullName);
        String token = encodeId(id);
        return base.isEmpty() ? token : base + "-" + token;
    }

    public static Optional<Integer> resolveId(String ref) {
        if (ref == null || ref.isBlank()) {
            return Optional.empty();
        }
        String trimmed = ref.trim();
        // Compatibilidad con referencias numéricas directas
        if (trimmed.matches("\\d+")) {
            try {
                int raw = Integer.parseInt(trimmed);
                return raw > 0 ? Optional.of(raw) : Optional.empty();
            } catch (NumberFormatException ex) {
                return Optional.empty();
            }
        }
        int lastDash = trimmed.lastIndexOf('-');
        String token = lastDash >= 0 ? trimmed.substring(lastDash + 1) : trimmed;
        if (token.length() != TOKEN_LENGTH || !token.matches("[0-9a-z]+")) {
            return Optional.empty();
        }
        return decodeToken(token);
    }

    private static String encodeId(int id) {
        int mixed = ((id * PRIME) & MASK) ^ XOR_KEY;
        String base36 = Integer.toString(mixed, 36);
        if (base36.length() >= TOKEN_LENGTH) {
            return base36;
        }
        return "0".repeat(TOKEN_LENGTH - base36.length()) + base36;
    }

    private static Optional<Integer> decodeToken(String token) {
        try {
            int mixed = Integer.parseInt(token, 36);
            if (mixed < 0 || mixed > MASK) {
                return Optional.empty();
            }
            int id = ((mixed ^ XOR_KEY) * INV_PRIME) & MASK;
            return id > 0 ? Optional.of(id) : Optional.empty();
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    private static String slugify(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return normalized.length() > 48 ? normalized.substring(0, 48).replaceAll("-+$", "") : normalized;
    }
}
