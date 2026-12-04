package com.lulan.shincolle.handler;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrudgeConsumptionConfigTest {
    @TempDir
    Path directory;

    @Test
    void newCommonConfigWritesHalfScaleByDefault() throws Exception {
        Path path = directory.resolve("common.toml");
        try (CommentedFileConfig config = CommentedFileConfig.builder(path).sync().build()) {
            config.load();
            ConfigHandler.COMMON_SPEC.setConfig(config);
            assertEquals(0.5D, ConfigHandler.COMMON.grudgeConsumptionScale.get());
            config.save();
            assertTrue(Files.readString(path).contains("grudgeConsumptionScale = 0.5"));
        } finally {
            ConfigHandler.COMMON_SPEC.setConfig(null);
        }
    }
}
