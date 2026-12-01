package com.portable_workstations.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum WorkstationType {
    FURNACE("furnace", "minecraft:furnace", Blocks.FURNACE, false),
    CRAFTING_TABLE("crafting_table", "minecraft:crafting_table", Blocks.CRAFTING_TABLE, false),
    ANVIL("anvil", "minecraft:anvil", Blocks.ANVIL, true),
    ENCHANTING_TABLE("enchanting_table", "minecraft:enchanting_table", Blocks.ENCHANTING_TABLE, false),
    STONECUTTER("stonecutter", "minecraft:stonecutter", Blocks.STONECUTTER, false),
    BLAST_FURNACE("blast_furnace", "minecraft:blast_furnace", Blocks.BLAST_FURNACE, false),
    SMOKER("smoker", "minecraft:smoker", Blocks.SMOKER, false),
    BREWING_STAND("brewing_stand", "minecraft:brewing_stand", Blocks.BREWING_STAND, false),
    ENDER_CHEST("ender_chest", "minecraft:ender_chest", Blocks.ENDER_CHEST, false),
    LOOM("loom", "minecraft:loom", Blocks.LOOM, false),
    GRINDSTONE("grindstone", "minecraft:grindstone", Blocks.GRINDSTONE, false),
    SMITHING_TABLE("smithing_table", "minecraft:smithing_table", Blocks.SMITHING_TABLE, false),
    CARTOGRAPHY_TABLE("cartography_table", "minecraft:cartography_table", Blocks.CARTOGRAPHY_TABLE, false),
    APOTHEOSIS_SIMPLE_REFORGING_TABLE("apotheosis:simple_reforging_table", "apotheosis:simple_reforging_table", null, true),
    APOTHEOSIS_REFORGING_TABLE("apotheosis:reforging_table", "apotheosis:reforging_table", null, true),
    APOTHEOSIS_SALVAGING_TABLE("apotheosis:salvaging_table", "apotheosis:salvaging_table", null, true),
    APOTHEOSIS_GEM_CUTTING_TABLE("apotheosis:gem_cutting_table", "apotheosis:gem_cutting_table", null, true),
    APOTHEOSIS_AUGMENTING_TABLE("apotheosis:augmenting_table", "apotheosis:augmenting_table", null, true),
    APOTHEOSIS_LIBRARY("apotheosis:library", "apotheosis:library", null, true),
    APOTHEOSIS_ENDER_LIBRARY("apotheosis:ender_library", "apotheosis:ender_library", null, true),
    CATACLYSM_MECHANICAL_FUSION_ANVIL("cataclysm_mechanical_fusion_anvil", "cataclysm:mechanical_fusion_anvil", null, false),
    TCONSTRUCT_CRAFTING_STATION("tconstruct_crafting_station", "tconstruct:crafting_station", null, true),
    TCONSTRUCT_TINKER_STATION("tconstruct_tinker_station", "tconstruct:tinker_station", null, true),
    TCONSTRUCT_PART_BUILDER("tconstruct_part_builder", "tconstruct:part_builder", null, true),
    TCONSTRUCT_MODIFIER_WORKTABLE("tconstruct_modifier_worktable", "tconstruct:modifier_worktable", null, true),
    TCONSTRUCT_TINKERS_ANVIL("tconstruct_tinkers_anvil", "tconstruct:tinkers_anvil", null, true),
    TCONSTRUCT_SCORCHED_ANVIL("tconstruct_scorched_anvil", "tconstruct:scorched_anvil", null, true),
    TCONSTRUCT_TINKERS_CHEST("tconstruct_tinkers_chest", "tconstruct:tinkers_chest", null, true),
    TCONSTRUCT_PART_CHEST("tconstruct_part_chest", "tconstruct:part_chest", null, true),
    TCONSTRUCT_CAST_CHEST("tconstruct_cast_chest", "tconstruct:cast_chest", null, true),
    TETRA_BASIC_WORKBENCH("tetra_basic_workbench", "tetra:basic_workbench", null, true),
    TETRA_FORGED_WORKBENCH("tetra_forged_workbench", "tetra:forged_workbench", null, true),
    IRONS_SPELLBOOKS_INSCRIPTION_TABLE("irons_spellbooks_inscription_table", "irons_spellbooks:inscription_table", null, false),
    IRONS_SPELLBOOKS_SCROLL_FORGE("irons_spellbooks_scroll_forge", "irons_spellbooks:scroll_forge", null, true),
    IRONS_SPELLBOOKS_ARCANE_ANVIL("irons_spellbooks_arcane_anvil", "irons_spellbooks:arcane_anvil", null, false),
    AETHER_ALTAR("aether_altar", "aether:altar", null, true),
    AETHER_FREEZER("aether_freezer", "aether:freezer", null, true),
    AETHER_INCUBATOR("aether_incubator", "aether:incubator", null, true),
    AETHER_SUN_ALTAR("aether_sun_altar", "aether:sun_altar", null, true);

    private final String id;
    private final String registryId;
    private final Block defaultBlock;
    private final boolean preserveSourceStack;

    WorkstationType(String id, String registryId, Block defaultBlock, boolean preserveSourceStack) {
        this.id = id;
        this.registryId = registryId;
        this.defaultBlock = defaultBlock;
        this.preserveSourceStack = preserveSourceStack;
    }

    public String id() {
        return id;
    }

    public Block defaultBlock() {
        if (defaultBlock != null) {
            return defaultBlock;
        }
        ResourceLocation location = ResourceLocation.tryParse(registryId);
        return location == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(location);
    }

    public ItemStack defaultStack() {
        Block block = defaultBlock();
        return block == Blocks.AIR ? ItemStack.EMPTY : new ItemStack(block.asItem());
    }

    public String registryId() {
        return registryId;
    }

    public boolean preserveSourceStack() {
        return preserveSourceStack;
    }

    public boolean isApotheosis() {
        return registryId.startsWith("apotheosis:");
    }

    public boolean isTinkersConstruct() {
        return registryId.startsWith("tconstruct:");
    }

    public boolean isTetra() {
        return registryId.startsWith("tetra:");
    }

    public boolean isIronsSpellbooks() {
        return registryId.startsWith("irons_spellbooks:");
    }

    public boolean isAether() {
        return registryId.startsWith("aether:");
    }

    public boolean isAetherTicking() {
        return this == AETHER_ALTAR || this == AETHER_FREEZER || this == AETHER_INCUBATOR;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        Block block = Block.byItem(stack.getItem());
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
        if (blockId == null || !registryId.equals(blockId.toString())) {
            if (this != ANVIL) {
                return false;
            }
        }
        if (this == ANVIL) {
            return block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL || block == Blocks.DAMAGED_ANVIL;
        }
        return true;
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
