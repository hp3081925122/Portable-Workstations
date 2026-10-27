package com.portable_workstations.common;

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
    private static final Set<String> DEFAULT_BLACKLISTED_BLOCKS = Set.of();
    private static Set<String> blacklistedBlocks = DEFAULT_BLACKLISTED_BLOCKS;

    private PortableWorkstationsConfig() {
    }

    public static void load() {
        try {
            Files.createDirectories(PATH.getParent());
            if (!Files.exists(PATH)) {
                Files.writeString(PATH, KEY_BLACKLISTED_BLOCKS + "=" + System.lineSeparator(), StandardCharsets.UTF_8);
                blacklistedBlocks = DEFAULT_BLACKLISTED_BLOCKS;
                return;
            }
            Properties properties = new Properties();
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            String configuredBlocks = properties.getProperty(KEY_BLACKLISTED_BLOCKS);
            if (configuredBlocks == null) {
                blacklistedBlocks = DEFAULT_BLACKLISTED_BLOCKS;
                Files.writeString(PATH, KEY_BLACKLISTED_BLOCKS + "=" + System.lineSeparator(), StandardCharsets.UTF_8);
                return;
            }
            blacklistedBlocks = Arrays.stream(configuredBlocks.split(","))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .collect(Collectors.toUnmodifiableSet());
            if (properties.size() != 1) {
                Files.writeString(PATH, KEY_BLACKLISTED_BLOCKS + "=" + String.join(",", blacklistedBlocks) + System.lineSeparator(), StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
            blacklistedBlocks = DEFAULT_BLACKLISTED_BLOCKS;
        }
    }

    public static boolean isBlacklisted(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        Block block = Block.byItem(stack.getItem());
        return blacklistedBlocks.contains(BuiltInRegistries.BLOCK.getKey(block).toString());
    }
}
