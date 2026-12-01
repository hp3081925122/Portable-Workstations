package com.portable_workstations.common;

import com.portable_workstations.Portable_workstations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

public final class PortableWorkstationsConfig {
    private static final Path PATH = Path.of("config", "portable_workstations.properties");
    private static final String KEY_BLACKLISTED_BLOCKS = "blacklisted_blocks";
    private static Set<String> blacklistedBlocks = Set.of();

    private PortableWorkstationsConfig() {
    }

    public static void load() {
        try {
            Files.createDirectories(PATH.getParent());
            if (!Files.exists(PATH)) {
                writeConfig(Set.of());
                blacklistedBlocks = Set.of();
                return;
            }
            Properties properties = new Properties();
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            String configuredBlacklist = properties.getProperty(KEY_BLACKLISTED_BLOCKS);
            if (configuredBlacklist != null) {
                blacklistedBlocks = parseBlocks(configuredBlacklist);
                return;
            }
            writeConfig(Set.of());
            blacklistedBlocks = Set.of();
        } catch (IOException exception) {
            blacklistedBlocks = Set.of();
            Portable_workstations.LOGGER.warn("Failed to load portable workstations config; using an empty blacklist.", exception);
        }
    }

    public static boolean isBlacklisted(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Block block = Block.byItem(stack.getItem());
        return blacklistedBlocks.contains(BuiltInRegistries.BLOCK.getKey(block).toString());
    }

    private static Set<String> parseBlocks(String configuredBlocks) {
        return Arrays.stream(configuredBlocks.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    private static void writeConfig(Set<String> blocks) throws IOException {
        String configuredBlocks = blocks.stream().sorted().collect(Collectors.joining(","));
        Files.writeString(PATH, KEY_BLACKLISTED_BLOCKS + "=" + configuredBlocks + System.lineSeparator(), StandardCharsets.UTF_8);
    }
}
