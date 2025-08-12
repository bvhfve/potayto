package com.bvhfve.potayto.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple debug configuration for Potayto.
 * Reads a JSON file at <game>/config/potayto-debug.json with the following shape:
 * {
 *   "debugEnabled": true,
 *   "debugLevel": "TRACE"
 * }
 * If the file is missing or malformed, sensible defaults are used and a default file is written.
 */
public class PotaytoConfig {
    private static final String FILE_NAME = "potayto-debug.json";

    private static boolean debugEnabled = false;
    private static String debugLevel = "INFO"; // INFO, WARN, ERROR, TRACE
    private static boolean mixinSelfCheck = true; // enable/disable mixin self-check logs
    private static int maxFloataterBlocks = 256; // default 16x16 blocks, max 64x64 (4096)

    public static void load() {
        try {
            Path cfgDir = FabricLoader.getInstance().getConfigDir();
            Path file = cfgDir.resolve(FILE_NAME);
            if (!Files.exists(file)) {
                writeDefault(file);
            }
            String text = Files.readString(file, StandardCharsets.UTF_8);
            // Ultra-lightweight parsing to avoid external JSON libs
            debugEnabled = containsBoolean(text, "debugEnabled", false);
            String lvl = extractString(text, "debugLevel");
            if (lvl != null && !lvl.isBlank()) {
                debugLevel = lvl.trim().toUpperCase();
            }
            mixinSelfCheck = containsBoolean(text, "mixinSelfCheck", true);
            maxFloataterBlocks = extractInt(text, "maxFloataterBlocks", 256, 1, 4096);
        } catch (Exception e) {
            // Fallback to defaults
            debugEnabled = false;
            debugLevel = "INFO";
        }
    }

    private static void writeDefault(Path file) throws IOException {
        String content = "{\n" +
                "  \"debugEnabled\": false,\n" +
                "  \"debugLevel\": \"INFO\",\n" +
                "  \"mixinSelfCheck\": true,\n" +
                "  \"maxFloataterBlocks\": 256\n" +
                "}\n";
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    private static boolean containsBoolean(String json, String key, boolean def) {
        try {
            int idx = json.indexOf('"' + key + '"');
            if (idx < 0) return def;
            int colon = json.indexOf(':', idx);
            if (colon < 0) return def;
            String tail = json.substring(colon + 1).trim();
            if (tail.startsWith("true")) return true;
            if (tail.startsWith("false")) return false;
            return def;
        } catch (Exception e) {
            return def;
        }
    }

    private static String extractString(String json, String key) {
        try {
            int idx = json.indexOf('"' + key + '"');
            if (idx < 0) return null;
            int colon = json.indexOf(':', idx);
            if (colon < 0) return null;
            int firstQuote = json.indexOf('"', colon + 1);
            if (firstQuote < 0) return null;
            int secondQuote = json.indexOf('"', firstQuote + 1);
            if (secondQuote < 0) return null;
            return json.substring(firstQuote + 1, secondQuote);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isDebugEnabled() {
        return debugEnabled;
    }

    public static String getDebugLevel() {
        return debugLevel;
    }

    public static boolean isMixinSelfCheckEnabled() {
        return mixinSelfCheck;
    }

    public static int getMaxFloataterBlocks() {
        return maxFloataterBlocks;
    }

    private static int extractInt(String json, String key, int defaultValue, int min, int max) {
        try {
            int idx = json.indexOf('"' + key + '"');
            if (idx < 0) return defaultValue;
            int colon = json.indexOf(':', idx);
            if (colon < 0) return defaultValue;
            String tail = json.substring(colon + 1).trim();
            // Find the number (could be followed by comma, whitespace, or closing brace)
            StringBuilder numStr = new StringBuilder();
            for (char c : tail.toCharArray()) {
                if (Character.isDigit(c)) {
                    numStr.append(c);
                } else if (numStr.length() > 0) {
                    break; // End of number
                }
            }
            if (numStr.length() == 0) return defaultValue;
            int value = Integer.parseInt(numStr.toString());
            return Math.max(min, Math.min(max, value)); // Clamp to bounds
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
