import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;

public final class WrapperDownloader {
    private static final URI WRAPPER_URI = URI.create(
            "https://raw.githubusercontent.com/gradle/gradle/v9.3.1/gradle/wrapper/gradle-wrapper.jar"
    );
    private static final String EXPECTED_SHA256 =
            "b3a875ddc1f044746e1b1a55f645584505f4a10438c1afea9f15e92a7c42ec13";
    private static final int MAX_WRAPPER_BYTES = 1_000_000;

    private WrapperDownloader() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected target gradle-wrapper.jar path");
        }

        Path target = Path.of(args[0]).toAbsolutePath().normalize();
        if (Files.isRegularFile(target)) {
            verify(target);
            return;
        }

        Files.createDirectories(target.getParent());
        System.out.println("gradle-wrapper.jar is missing; restoring verified Gradle 9.3.1 wrapper...");

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        HttpRequest request = HttpRequest.newBuilder(WRAPPER_URI)
                .timeout(Duration.ofSeconds(60))
                .header("User-Agent", "trendid-gradle-wrapper-bootstrap")
                .GET()
                .build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() != 200) {
            throw new IOException("Wrapper download failed with HTTP " + response.statusCode());
        }
        byte[] body = response.body();
        if (body.length == 0 || body.length > MAX_WRAPPER_BYTES) {
            throw new IOException("Unexpected wrapper JAR size: " + body.length);
        }

        String actualSha256 = sha256(body);
        if (!EXPECTED_SHA256.equals(actualSha256)) {
            throw new SecurityException(
                    "Wrapper checksum mismatch: expected " + EXPECTED_SHA256 + ", got " + actualSha256
            );
        }

        Path temporary = Files.createTempFile(target.getParent(), "gradle-wrapper-", ".jar.tmp");
        try {
            Files.write(temporary, body);
            moveAtomically(temporary, target);
        } finally {
            Files.deleteIfExists(temporary);
        }

        verify(target);
        System.out.println("Restored verified Gradle wrapper: " + target);
    }

    private static void verify(Path path) throws Exception {
        String actualSha256 = sha256(Files.readAllBytes(path));
        if (!EXPECTED_SHA256.equals(actualSha256)) {
            throw new SecurityException(
                    "Existing gradle-wrapper.jar checksum mismatch: expected "
                            + EXPECTED_SHA256 + ", got " + actualSha256
            );
        }
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
