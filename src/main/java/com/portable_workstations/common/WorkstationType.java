package com.portable_workstations.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum WorkstationType {
    FURNACE("furnace", "minecraft:furnace", Blocks.FURNACE),
    CRAFTING_TABLE("crafting_table", "minecraft:crafting_table", Blocks.CRAFTING_TABLE),
    ANVIL("anvil", "minecraft:anvil", Blocks.ANVIL),
    ENCHANTING_TABLE("enchanting_table", "minecraft:enchanting_table", Blocks.ENCHANTING_TABLE),
    STONECUTTER("stonecutter", "minecraft:stonecutter", Blocks.STONECUTTER),
    BLAST_FURNACE("blast_furnace", "minecraft:blast_furnace", Blocks.BLAST_FURNACE),
    SMOKER("smoker", "minecraft:smoker", Blocks.SMOKER),
    BREWING_STAND("brewing_stand", "minecraft:brewing_stand", Blocks.BREWING_STAND),
    ENDER_CHEST("ender_chest", "minecraft:ender_chest", Blocks.ENDER_CHEST),
    LOOM("loom", "minecraft:loom", Blocks.LOOM),
    GRINDSTONE("grindstone", "minecraft:grindstone", Blocks.GRINDSTONE),
    SMITHING_TABLE("smithing_table", "minecraft:smithing_table", Blocks.SMITHING_TABLE),
    CARTOGRAPHY_TABLE("cartography_table", "minecraft:cartography_table", Blocks.CARTOGRAPHY_TABLE),
    APOTHEOSIS_SIMPLE_REFORGING_TABLE("apotheosis_simple_reforging_table", "apotheosis:simple_reforging_table"),
    APOTHEOSIS_REFORGING_TABLE("apotheosis_reforging_table", "apotheosis:reforging_table"),
    APOTHEOSIS_SALVAGING_TABLE("apotheosis_salvaging_table", "apotheosis:salvaging_table"),
    APOTHEOSIS_GEM_CUTTING_TABLE("apotheosis_gem_cutting_table", "apotheosis:gem_cutting_table"),
    APOTHEOSIS_AUGMENTING_TABLE("apotheosis_augmenting_table", "apotheosis:augmenting_table"),
    APOTHEOSIS_GEM_CASE("apotheosis_gem_case", "apotheosis:gem_case"),
    APOTHEOSIS_ENDER_GEM_CASE("apotheosis_ender_gem_case", "apotheosis:ender_gem_case"),
    APOTHIC_ENCHANTING_LIBRARY("apothic_enchanting_library", "apothic_enchanting:library"),
    APOTHIC_ENCHANTING_ENDER_LIBRARY("apothic_enchanting_ender_library", "apothic_enchanting:ender_library");

    private final String id;
    private final String blockId;
    private final Block defaultBlock;

    WorkstationType(String id, String blockId, Block defaultBlock) {
        this.id = id;
        this.blockId = blockId;
        this.defaultBlock = defaultBlock;
    }

    WorkstationType(String id, String blockId) {
        this(id, blockId, null);
    }

    public String id() {
        return id;
    }

    public Block defaultBlock() {
        if (defaultBlock != null) {
            return defaultBlock;
        }
        int separator = blockId.indexOf(':');
        return BuiltInRegistries.BLOCK.get(Identifier.fromNamespaceAndPath(blockId.substring(0, separator), blockId.substring(separator + 1)))
                .map(reference -> reference.value())
                .orElse(Blocks.AIR);
    }

    public ItemStack defaultStack() {
        return new ItemStack(defaultBlock().asItem());
    }

    public boolean isApotheosis() {
        return blockId.startsWith("apotheosis:") || blockId.startsWith("apothic_enchanting:");
    }

    public boolean isApotheosisCore() {
        return blockId.startsWith("apotheosis:");
    }

    public boolean isApothicEnchanting() {
        return blockId.startsWith("apothic_enchanting:");
    }

    public boolean isAvailable() {
        return !defaultStack().isEmpty();
    }

    public String blockId() {
        return blockId;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        Block block = Block.byItem(stack.getItem());
        if (this == ANVIL) {
            return block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL || block == Blocks.DAMAGED_ANVIL;
        }
        return blockId.equals(BuiltInRegistries.BLOCK.getKey(block).toString());
    }

    public static WorkstationType fromStack(ItemStack stack) {
        for (WorkstationType type : values()) {
            if (type.matches(stack)) {
                return type;
            }
        }
        return null;
    }

    public static WorkstationType byId(String id) {
        for (WorkstationType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
