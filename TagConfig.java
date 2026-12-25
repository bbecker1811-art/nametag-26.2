package de.buntername;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TagConfig {
    public enum Shape {
        KEINE("", ""), STERNE("★ ", " ★"), HERZEN("❤ ", " ❤"), DIAMANTEN("♦ ", " ♦"),
        PFEILE("» ", " «"), KLAMMERN("[", "]"), KRONE("♛ ", " ♛"), SCHWERTER("⚔ ", " ⚔");

        public final String left, right;

        Shape(String left, String right) {
            this.left = left;
            this.right = right;
        }
    }

    public enum Animation { STATISCH, VERLAUF, REGENBOGEN, WELLE, PULSIEREN, BLINKEN, SCHREIBMASCHINE }

    public boolean enabled = true;
    public int color1 = 0x55FFFF;
    public int color2 = 0xFF55FF;
    public Shape shape = Shape.STERNE;
    public Animation animation = Animation.WELLE;
    public int speed = 2;
    public boolean bold, italic, underline;

    public static TagConfig INSTANCE = new TagConfig();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("buntername.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                TagConfig c = new Gson().fromJson(Files.readString(file()), TagConfig.class);
                if (c != null && c.shape != null && c.animation != null) INSTANCE = c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[BunterName] Konfiguration nicht lesbar: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[BunterName] Speichern fehlgeschlagen: " + e.getMessage());
        }
    }
}
