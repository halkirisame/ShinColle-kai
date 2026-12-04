package com.lulan.shincolle.client.gui;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormationHelpTranslationsTest {
    @Test
    void labelAndAllThirteenTooltipLinesExistInEverySupportedLanguage() throws IOException {
        String prefix = "gui.shincolle_kai.formation.help";
        List<String> keys = new ArrayList<>(List.of(prefix, prefix + ".title"));
        for (int i = 1; i <= 12; i++) {
            keys.add(prefix + "." + i);
        }
        Path lang = Path.of("src/main/resources/assets/shincolle_kai/lang");
        for (String language : List.of("en_us", "ja_jp", "zh_cn", "zh_tw")) {
            var translations = JsonParser.parseString(Files.readString(lang.resolve(language + ".json")))
                    .getAsJsonObject();
            for (String key : keys) {
                assertTrue(translations.has(key), language + ": " + key);
                String text = translations.get(key).getAsString();
                assertFalse(text.isBlank(), language + ": " + key);
                assertFalse(text.contains("§"), language + ": " + key);
            }
        }
    }
}
