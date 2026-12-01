package com.portable_workstations.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public enum WorkstationType {
    FURNACE("furnace", "minecraft:furnace", false),
    CRAFTING_TABLE("crafting_table", "minecraft:crafting_table", false),
    ANVIL("anvil", "minecraft:anvil", false),
    ENCHANTING_TABLE("enchanting_table", "minecraft:enchanting_table", false),
    STONECUTTER("stonecutter", "minecraft:stonecutter", false),
    BLAST_FURNACE("blast_furnace", "minecraft:blast_furnace", false),
    SMOKER("smoker", "minecraft:smoker", false),
    BREWING_STAND("brewing_stand", "minecraft:brewing_stand", false),
    ENDER_CHEST("ender_chest", "minecraft:ender_chest", false),
    LOOM("loom", "minecraft:loom", false),
    GRINDSTONE("grindstone", "minecraft:grindstone", false),
    SMITHING_TABLE("smithing_table", "minecraft:smithing_table", false),
    CARTOGRAPHY_TABLE("cartography_table", "minecraft:cartography_table", false),
    APOTHEOSIS_REFORGING_TABLE("apotheosis_reforging_table", "apotheosis:reforging_table", true),
    APOTHEOSIS_SALVAGING_TABLE("apotheosis_salvaging_table", "apotheosis:salvaging_table", true),
    APOTHEOSIS_GEM_CUTTING_TABLE("apotheosis_gem_cutting_table", "apotheosis:gem_cutting_table", false),
    APOTHEOSIS_SIMPLE_REFORGING_TABLE("apotheosis_simple_reforging_table", "apotheosis:simple_reforging_table", true),
    APOTHEOSIS_AUGMENTING_TABLE("apotheosis_augmenting_table", "apotheosis:augmenting_table", true),
    APOTHEOSIS_GEM_CASE("apotheosis_gem_case", "apotheosis:gem_case", true),
    APOTHEOSIS_ENDER_GEM_CASE("apotheosis_ender_gem_case", "apotheosis:ender_gem_case", true),
    APOTHIC_ENCHANTING_LIBRARY("apothic_enchanting_library", "apothic_enchanting:library", true),
    APOTHIC_ENCHANTING_ENDER_LIBRARY("apothic_enchanting_ender_library", "apothic_enchanting:ender_library", true),
    CATACLYSM_MECHANICAL_FUSION_ANVIL("cataclysm_mechanical_fusion_anvil", "cataclysm:mechanical_fusion_anvil", false),
    IRONS_SPELLBOOKS_INSCRIPTION_TABLE("irons_spellbooks_inscription_table", "irons_spellbooks:inscription_table", false),
    IRONS_SPELLBOOKS_SCROLL_FORGE("irons_spellbooks_scroll_forge", "irons_spellbooks:scroll_forge", true),
    IRONS_SPELLBOOKS_ARCANE_ANVIL("irons_spellbooks_arcane_anvil", "irons_spellbooks:arcane_anvil", false),
    AETHER_ALTAR("aether_altar", "aether:altar", false),
    AETHER_FREEZER("aether_freezer", "aether:freezer", false),
    AETHER_INCUBATOR("aether_incubator", "aether:incubator", false),
    AETHER_SUN_ALTAR("aether_sun_altar", "aether:sun_altar", false);

    private final String id;
    private final String blockId;
    private final boolean blockEntityBacked;

    WorkstationType(String id, String blockId, boolean blockEntityBacked) {
        this.id = id;
        this.blockId = blockId;
        this.blockEntityBacked = blockEntityBacked;
    }

    public String id() {
        return id;
    }

    public Block defaultBlock() {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockId));
    }

    public ItemStack defaultStack() {
        return new ItemStack(defaultBlock().asItem());
    }

    public boolean isAvailable() {
        return !defaultStack().isEmpty();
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

    public boolean isBlockEntityBacked() {
        return blockEntityBacked;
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

    public boolean isIronsSpellbooks() {
        return blockId.startsWith("irons_spellbooks:");
    }

    public boolean isAether() {
        return blockId.startsWith("aether:");
    }

    public boolean isAetherTicking() {
        return this == AETHER_ALTAR || this == AETHER_FREEZER || this == AETHER_INCUBATOR;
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
