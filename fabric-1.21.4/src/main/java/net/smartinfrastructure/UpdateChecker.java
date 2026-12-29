package net.smartinfrastructure;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client-side update check against GitHub Releases. Best-effort, asynchronous,
 * never blocks game startup and never crashes the client on network failure.
 */
public final class UpdateChecker {
    private static final String CURRENT_VERSION = "1.5.0";
    private static final String RELEASES_URL =
            "https://api.github.com/repos/MrLoLf/SmartInfrastructure/releases/latest";
    private static final Pattern TAG_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"");

    private UpdateChecker() { }

    public static void check() {
        Thread thread = new Thread(() -> {
            try {
                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(10)).build();
                HttpRequest request = HttpRequest.newBuilder(URI.create(RELEASES_URL))
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "SmartInfrastructure/" + CURRENT_VERSION)
                        .timeout(Duration.ofSeconds(15)).build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) {
                    SmartInfrastructure.LOGGER.warn("Update check failed (HTTP " + response.statusCode() + ")");
                    return;
                }
                Matcher m = TAG_PATTERN.matcher(response.body());
                if (m.find()) {
                    String latest = m.group(1).replaceFirst("^v", "");
                    if (isNewer(latest, CURRENT_VERSION)) {
                        SmartInfrastructure.LOGGER.warn(
                                "SmartInfrastructure " + latest + " available (you have " + CURRENT_VERSION
                                + "). Download: https://github.com/MrLoLf/SmartInfrastructure/releases/latest");
                    }
                }
            } catch (IOException | InterruptedException e) {
                SmartInfrastructure.LOGGER.warn("Update check skipped: " + e.getMessage());
            }
        }, "smartinfrastructure-update-check");
        thread.setDaemon(true);
        thread.start();
    }

    static boolean isNewer(String latest, String current) {
        String[] a = latest.split("\\."), b = current.split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int av = i < a.length ? parse(a[i]) : 0;
            int bv = i < b.length ? parse(b[i]) : 0;
            if (av != bv) return av > bv;
        }
        return false;
    }

    private static int parse(String part) {
        try { return Integer.parseInt(part.replaceAll("[^0-9].*", "")); }
        catch (NumberFormatException e) { return 0; }
    }
}
