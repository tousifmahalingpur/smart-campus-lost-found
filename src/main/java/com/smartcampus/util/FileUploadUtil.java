package com.smartcampus.util;

import com.smartcampus.exception.ValidationException;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Handles secure image upload validation (extension, size, magic-byte inspection)
 * and stores files with randomized server-side UUID filenames.
 */
public final class FileUploadUtil {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    private FileUploadUtil() {
    }

    /**
     * Validates and saves an optional uploaded image Part.
     * Returns the safe relative filename (e.g. "uuid.jpg") or null if no file was uploaded.
     */
    public static String saveItemImage(Part filePart) throws IOException {
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        if (filePart.getSize() > Constants.MAX_UPLOAD_SIZE_BYTES) {
            throw new ValidationException("Uploaded image exceeds maximum allowed size of 5 MB.");
        }

        String submittedName = filePart.getSubmittedFileName();
        if (submittedName == null || submittedName.isBlank()) {
            return null;
        }

        String extension = extractExtension(submittedName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("Invalid image format. Only JPG, JPEG, PNG, and WEBP images are allowed.");
        }

        // Verify magic bytes so non-image payloads cannot be disguised with an image extension
        byte[] header = new byte[12];
        try (InputStream is = filePart.getInputStream()) {
            int bytesRead = is.read(header);
            if (bytesRead < 4 || !matchesImageSignature(header, bytesRead, extension)) {
                throw new ValidationException("The uploaded file does not appear to be a valid image.");
            }
        }

        Path uploadDir = AppConfig.getUploadDirectory();
        Files.createDirectories(uploadDir);

        String safeFileName = UUID.randomUUID().toString() + extension;
        Path targetPath = uploadDir.resolve(safeFileName).normalize();
        if (!targetPath.startsWith(uploadDir)) {
            throw new ValidationException("Invalid upload file path.");
        }

        try (InputStream is = filePart.getInputStream()) {
            Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return safeFileName;
    }

    public static void deleteItemImage(String fileName) throws IOException {
        if (fileName == null || fileName.isBlank()) {
            return;
        }

        Path uploadDir = AppConfig.getUploadDirectory();
        Path imagePath = uploadDir.resolve(fileName).normalize();
        if (!uploadDir.equals(imagePath.getParent())) {
            throw new IOException("Invalid stored image path.");
        }
        Files.deleteIfExists(imagePath);
    }

    private static String extractExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0) {
            return "";
        }
        return fileName.substring(lastDot).toLowerCase(Locale.ROOT);
    }

    private static boolean matchesImageSignature(byte[] b, int len, String ext) {
        if (".jpg".equals(ext) || ".jpeg".equals(ext)) {
            return len >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        }
        if (".png".equals(ext)) {
            return len >= 8
                    && (b[0] & 0xFF) == 0x89
                    && b[1] == 0x50
                    && b[2] == 0x4E
                    && b[3] == 0x47
                    && b[4] == 0x0D
                    && b[5] == 0x0A
                    && b[6] == 0x1A
                    && b[7] == 0x0A;
        }
        if (".webp".equals(ext)) {
            return len >= 12
                    && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
        }
        return false;
    }
}
