package uz.qirollik;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class Ai {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    public static CompletableFuture<String> ask(String system, String user) {
        Config c = Config.get();
        if (c.key.isEmpty()) {
            return CompletableFuture.completedFuture("(AI kaliti yo'q. AI Kitobini ochib kalitni kiriting.)");
        }
        try {
            boolean claude = c.key.startsWith("sk-ant-");
            String url;
            String model;
            if (claude) {
                url = "https://api.anthropic.com/v1/messages";
                model = "claude-haiku-5-5";
            } else if (c.key.startsWith("sk-or-")) {
                url = "https://openrouter.ai/api/v1/chat/completions";
                model = "openrouter/auto";
            } else if (c.key.startsWith("gsk_")) {
                url = "https://api.groq.com/openai/v1/chat/completions";
                model = "llama-3.3-70b-versatile";
            } else if (c.key.startsWith("AIza")) {
                url = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
                model = "gemini-flash-latest";
            } else {
                url = "https://api.openai.com/v1/chat/completions";
                model = "gpt-4o-mini";
            }
            if (!c.url.isEmpty()) url = c.url;
            if (!c.model.isEmpty()) model = c.model;

            JsonObject body = new JsonObject();
            body.addProperty("model", model);
            JsonArray messages = new JsonArray();
            if (claude) {
                body.addProperty("system", system);
                body.addProperty("max_tokens", 300);
            } else {
                messages.add(message("system", system));
            }
            messages.add(message("user", user));
            body.add("messages", messages);

            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(40))
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()));
            if (claude) {
                request.header("x-api-key", c.key).header("anthropic-version", "2023-06-01");
            } else {
                request.header("authorization", "Bearer " + c.key);
            }

            return HTTP.sendAsync(request.build(), HttpResponse.BodyHandlers.ofString())
                    .thenApply(r -> read(r, claude))
                    .exceptionally(e -> "(Internetga ulanib bo'lmadi.)");
        } catch (Exception e) {
            return CompletableFuture.completedFuture("(Kalit yoki URL noto'g'ri yozilgan.)");
        }
    }

    private static JsonObject message(String role, String content) {
        JsonObject m = new JsonObject();
        m.addProperty("role", role);
        m.addProperty("content", content);
        return m;
    }

    private static String read(HttpResponse<String> r, boolean claude) {
        if (r.statusCode() != 200) {
            return "(AI xatosi " + r.statusCode() + ". Kalit, model yoki limitni tekshiring.)";
        }
        try {
            JsonObject json = JsonParser.parseString(r.body()).getAsJsonObject();
            if (claude) {
                for (var part : json.getAsJsonArray("content")) {
                    JsonObject o = part.getAsJsonObject();
                    if (o.has("text")) return o.get("text").getAsString();
                }
                return "(Bo'sh javob.)";
            }
            return json.getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString();
        } catch (Exception e) {
            return "(Javobni o'qib bo'lmadi.)";
        }
    }
}
