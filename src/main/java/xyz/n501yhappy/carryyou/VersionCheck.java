package xyz.n501yhappy.carryyou;

import org.bukkit.plugin.Plugin;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.utils.CarryLogger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class VersionCheck {
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final String VERSION_URL = "https://pluginversion.n501yhappy.top/carryyou/latest";
    private final Plugin plugin;
    private final MessageService messageService;

    /**
     * Creates the version checker.
     *
     * @param plugin         owning plugin, used to read the current version
     * @param messageService localized message resolver
     */
    public VersionCheck(Plugin plugin, MessageService messageService) {
        this.plugin = plugin;
        this.messageService = messageService;
    }

    private boolean compare(String a, String b) {
        if (a == null || b == null) return false;
        String[] result_A = a.split("\\.");
        String[] result_B = b.split("\\.");
        int maxLength = Math.max(result_A.length, result_B.length);

        for (int i = 0; i < maxLength; i++) {
            int numA = i < result_A.length ? Integer.parseInt(result_A[i]) : 0;
            int numB = i < result_B.length ? Integer.parseInt(result_B[i]) : 0;

            if (numA > numB) {
                return true;
            } else if (numA < numB) {
                return false;
            }
        }
        return false;
    }

    private String getLastVer() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(VERSION_URL))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                CarryLogger.warn(messageService.getMessage("Update.check-request-error", response.statusCode()));
                return null;
            }
            String body = response.body();

            int key_idx = body.indexOf("\"latest_version\"");
            if (key_idx == -1) return null;
            int point_idx = body.indexOf(':', key_idx);
            int st = body.indexOf('"', point_idx);
            int ed = body.indexOf('"', st + 1);
            return body.substring(st + 1, ed);

        } catch (Exception e) {
            CarryLogger.error(messageService.getMessage("Update.check-error", e.getMessage()),e);
            return null;
        }
    }

    public void checkVersion() {
        String currentVer = plugin.getDescription().getVersion();
        String latestVer = getLastVer();
        if (latestVer == null) {
            CarryLogger.info(messageService.getMessage("Update.check-skipped"));
            return;
        }
        if (compare(latestVer, currentVer)) {
            CarryLogger.warn(messageService.getMessage("Update.update-available", latestVer));
        } else {
            CarryLogger.info(messageService.getMessage("Update.up-to-date", currentVer));
        }
    }
}
