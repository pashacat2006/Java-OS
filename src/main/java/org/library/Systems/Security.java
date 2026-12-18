package org.library.Systems;

import org.library.FileTypes.FileType;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

public class Security {
    protected static final FileSystem SFS = new FileSystem("Security");

    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password, String base64Salt) throws Exception {
        byte[] salt = Base64.getDecoder().decode(base64Salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        return Base64.getEncoder().encodeToString(hash);
    }

    protected static void createSF(String[] userNames, String[] passwords, FileType type) {
        if (userNames == null || passwords == null) return;

        StringBuilder buffer = new StringBuilder();
        int length = Math.min(userNames.length, passwords.length);

        for (int i = 0; i < length; i++) {
            String un = userNames[i];
            String ps = passwords[i];
            if (un == null || ps == null) continue;

            try {
                String userSalt = generateSalt();
                String hash = hashPassword(ps, userSalt);
                buffer.append(un).append(":").append(userSalt).append(":").append(hash).append("\n");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (buffer.isEmpty()) return;

        try {
            String content = buffer.toString().stripTrailing();
            Path filePath = Path.of("Security", "PSD", "ps" + type.formatFile());

            if (Files.notExists(filePath)) {
                SFS.writeFile("~/PSD/ps", type, content, false);
            } else {
                SFS.appendFile("~/PSD/ps" + type.formatFile(), content);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected static boolean checkPassword(String userName, String inputPassword, FileType type) {
        Path filePath = Path.of("Security", "PSD", "ps" + type.formatFile());
        if (Files.notExists(filePath)) return false;

        try {
            List<String> lines = Files.readAllLines(filePath);
            for (String line : lines) {
                String[] parts = line.split(":");
                if (parts.length == 3 && parts[0].equals(userName)) {
                    String savedSalt = parts[1];
                    String savedHash = parts[2];
                    String inputHash = hashPassword(inputPassword, savedSalt);

                    // Безопасное сравнение хешей (защита от атаки по времени)
                    return MessageDigest.isEqual(savedHash.getBytes(), inputHash.getBytes());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return false;
    }
}
