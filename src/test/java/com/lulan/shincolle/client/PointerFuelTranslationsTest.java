package com.lulan.shincolle.client;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PointerFuelTranslationsTest {
    @Test
    void outOfFuelReasonExistsInEverySupportedLanguage() throws IOException {
        Path lang = Path.of("src/main/resources/assets/shincolle_kai/lang");
        String key = "chat.shincolle_kai.pointer.command.reason.no_fuel";
        for (String language : List.of("en_us", "ja_jp", "zh_cn", "zh_tw")) {
            var translations = JsonParser.parseString(Files.readString(lang.resolve(language + ".json")))
                    .getAsJsonObject();
            assertTrue(translations.has(key), language);
            String text = translations.get(key).getAsString();
            assertFalse(text.isBlank(), language);
            assertTrue(text.contains("%s"), language);
        }
    }
}
