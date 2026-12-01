package test.controller;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import javax.imageio.ImageIO;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/** Génère et range un QR PNG par patient enregistré dans la base. */
public final class PatientQrGenerator {
    private static final int QR_SIZE = 400;
    private static final String OUTPUT_PROPERTY = "qr.output-directory";

    private PatientQrGenerator() { }

    /** Génère le QR d'un seul patient à l'emplacement configuré. */
    public static Path generate(Patient patient) throws WriterException, IOException {
        if (patient == null || patient.getId() < 1) {
            throw new IllegalArgumentException("Le patient doit avoir un identifiant valide.");
        }
        Path directory = outputDirectory().resolve(String.valueOf(patient.getId()));
        Files.createDirectories(directory);
        makeApacheReadable(directory, true);
        Path destination = directory.resolve("qr-code.png");
        writeQr(jsonFor(patient), destination);
        makeApacheReadable(destination, false);
        return destination;
    }

    /** Supprime le QR d'un patient effacé de la base. */
    public static void delete(long patientId) throws IOException {
        Path directory = outputDirectory().resolve(String.valueOf(patientId));
        Files.deleteIfExists(directory.resolve("qr-code.png"));
        try (java.util.stream.Stream<Path> remaining = Files.list(directory)) {
            if (!remaining.findAny().isPresent()) Files.deleteIfExists(directory);
        } catch (java.nio.file.NoSuchFileException ignored) {
            // Aucun dossier QR n'avait encore été créé pour ce patient.
        }
    }

    /** URL publique de l'image servie par le VirtualHost Apache. */
    public static String publicUrl(long patientId) {
        Properties properties = loadProperties();
        String baseUrl = properties.getProperty("qr.public-base-url", "http://localhost/patients").trim();
        while (baseUrl.endsWith("/")) baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        return baseUrl + "/" + patientId + "/qr-code.png";
    }

    /**
     * Usage : java ... test.controller.PatientQrGenerator
     * Régénère les QR de tous les patients, y compris ceux créés avant cette fonctionnalité.
     */
    public static void main(String[] args) {
        try {
            List<Patient> patients = new PatientRepository().findAll();
            Set<Long> currentIds = new HashSet<>();
            for (Patient patient : patients) {
                Path qr = generate(patient);
                currentIds.add(patient.getId());
                System.out.println("QR créé : " + qr);
            }
            removeQrForDeletedPatients(currentIds);
            System.out.println(patients.size() + " QR code(s) généré(s) sous "
                    + outputDirectory().toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Échec de génération des QR : " + e.getMessage());
            System.exit(1);
        }
    }

    private static Path outputDirectory() {
        Properties properties = loadProperties();
        String configured = properties.getProperty(OUTPUT_PROPERTY, "/usr/apache/cdn/patients").trim();
        return Paths.get(configured);
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream in = PatientQrGenerator.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire application.properties", e);
        }
        return properties;
    }

    private static void makeApacheReadable(Path path, boolean directory) throws IOException {
        Set<PosixFilePermission> permissions = new HashSet<>();
        permissions.add(PosixFilePermission.OWNER_READ);
        permissions.add(PosixFilePermission.OWNER_WRITE);
        permissions.add(PosixFilePermission.GROUP_READ);
        permissions.add(PosixFilePermission.OTHERS_READ);
        if (directory) {
            permissions.add(PosixFilePermission.OWNER_EXECUTE);
            permissions.add(PosixFilePermission.GROUP_EXECUTE);
            permissions.add(PosixFilePermission.OTHERS_EXECUTE);
        }
        try {
            Files.setPosixFilePermissions(path, permissions);
        } catch (UnsupportedOperationException ignored) {
            // Non-POSIX filesystems keep their default permissions.
        }
    }

    private static void removeQrForDeletedPatients(Set<Long> currentIds) throws IOException {
        Path root = outputDirectory();
        if (!Files.isDirectory(root)) return;
        try (java.util.stream.Stream<Path> directories = Files.list(root)) {
            directories.filter(Files::isDirectory)
                    .filter(path -> path.getFileName().toString().matches("[0-9]+"))
                    .filter(path -> !currentIds.contains(Long.parseLong(path.getFileName().toString())))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path.resolve("qr-code.png"));
                            try (java.util.stream.Stream<Path> remaining = Files.list(path)) {
                                if (!remaining.findAny().isPresent()) Files.deleteIfExists(path);
                            }
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    });
        } catch (java.io.UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private static String jsonFor(Patient p) {
        return "{\"id\":" + p.getId()
                + ",\"nom\":\"" + jsonEscape(p.getNom())
                + "\",\"prenom\":\"" + jsonEscape(p.getPrenom())
                + "\",\"email\":\"" + jsonEscape(p.getEmail())
                + "\",\"dateNaissance\":\"" + jsonEscape(p.getDateNaissance()) + "\"}";
    }

    private static String jsonEscape(String value) {
        if (value == null) return "";
        StringBuilder escaped = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (ch < 0x20) escaped.append(String.format("\\u%04x", (int) ch));
                    else escaped.append(ch);
            }
        }
        return escaped.toString();
    }

    private static void writeQr(String content, Path destination) throws WriterException, IOException {
        java.util.Map<EncodeHintType, Object> hints = new java.util.HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE,
                QR_SIZE, QR_SIZE, hints);
        BufferedImage image = new BufferedImage(QR_SIZE, QR_SIZE, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < QR_SIZE; y++) {
            for (int x = 0; x < QR_SIZE; x++) {
                image.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }
        if (!ImageIO.write(image, "PNG", destination.toFile())) {
            throw new IOException("Aucun encodeur PNG disponible.");
        }
    }
}
