package uz.qirollik;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public String key = "";
    public String model = "";
    public String url = "";

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("qirollik.json");
    private static volatile Config current;

    public static Config get() {
        if (current == null) {
            try {
                current = new Gson().fromJson(Files.readString(FILE), Config.class);
            } catch (Exception e) {
                current = null;
            }
            if (current == null) current = new Config();
        }
        return current;
    }

    public static boolean save(String key, String model, String url) {
        Config c = new Config();
        c.key = key.trim();
        c.model = model.trim();
        c.url = url.trim();
        current = c;
        try {
            Files.writeString(FILE, new Gson().toJson(c));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
