package cg.creamgod45;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.Plugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 更新檢查。舊版在 onEnable 主執行緒上同步連線（網站沒回應時會卡住開服），
 * 這裡改用 Folia 的 AsyncScheduler 在背景執行，並設定 5 秒逾時；失敗只記一行警告。
 */
final class UpdateChecker {
    private static final String URL = "https://www.creamgod45.lionfree.net/CGInvisibleItemFrame_version.txt";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private UpdateChecker() {
    }

    static void checkAsync(Plugin plugin) {
        Bukkit.getAsyncScheduler().runNow(plugin, task -> check(plugin));
    }

    private static void check(Plugin plugin) {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT)
                    .followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL)).timeout(TIMEOUT).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                plugin.getLogger().warning("更新檢查失敗：HTTP " + response.statusCode());
                return;
            }
            report(JsonParser.parseString(response.body()).getAsJsonObject());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            plugin.getLogger().warning("更新檢查失敗：" + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void report(JsonObject json) {
        ConsoleCommandSender console = Bukkit.getConsoleSender();
        int current = UpdateNotes.versionCode(ConfigReader.version);
        String latestRaw = json.has("version") ? json.get("version").getAsString() : "";
        int latest = UpdateNotes.versionCode(latestRaw);

        console.sendMessage(Colors.translate("&b==============[" + ConfigReader.updatachecker_title + "]&b================"));
        if (latest > current) {
            console.sendMessage(Colors.translate("&f⇒ " + ConfigReader.updatachecker_nowversion + " : " + ConfigReader.version));
            console.sendMessage(Colors.translate("&f⇒ " + ConfigReader.updatachecker_newversion + " : " + latestRaw));
            String section = ConfigReader.using_custom_message ? "custom" : "default";
            for (String note : UpdateNotes.notesNewerThan(notes(json, section), current)) {
                console.sendMessage(Colors.translate("&f⇒ &e" + ConfigReader.updatachecker_update_suggestion + " : " + note));
            }
        } else {
            console.sendMessage(Colors.translate("&f⇒ " + ConfigReader.updatachecker_done));
        }
        console.sendMessage(Colors.translate("&b============[" + ConfigReader.updatachecker_endtitle + "]&b=============="));
    }

    private static Map<String, String> notes(JsonObject json, String section) {
        Map<String, String> out = new LinkedHashMap<>();
        if (!json.has("update-suggestion") || !json.get("update-suggestion").isJsonObject()) {
            return out;
        }
        JsonObject suggestions = json.getAsJsonObject("update-suggestion");
        if (!suggestions.has(section) || !suggestions.get(section).isJsonObject()) {
            return out;
        }
        for (Map.Entry<String, JsonElement> e : suggestions.getAsJsonObject(section).entrySet()) {
            if (e.getValue().isJsonPrimitive()) {
                out.put(e.getKey(), e.getValue().getAsString());
            }
        }
        return out;
    }

    // 給測試用
    static List<String> notesFor(JsonObject json, String section, int current) {
        return UpdateNotes.notesNewerThan(notes(json, section), current);
    }
}
