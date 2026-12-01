package com.portable_workstations.common;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class PortableWorkstationsData implements INBTSerializable<CompoundTag> {
    private static final String ENTRIES_TAG = "Entries";
    private static final String TYPE_TAG = "Type";
    private static final String STACK_TAG = "Stack";
    private static final String FURNACE_TAG = "Furnace";
    private static final String BREWING_STAND_TAG = "BrewingStand";
    private static final String AETHER_ENTITY_TAG = "AetherBlockEntity";
    private static final String BLOCK_ENTITY_TAG = "BlockEntity";
    private static final String BOOKSHELVES_TAG = "Bookshelves";

    private final Map<WorkstationType, WorkstationEntry> entries = new EnumMap<>(WorkstationType.class);
    private int bookshelves;

    public List<WorkstationEntry> entries() {
        return List.copyOf(entries.values());
    }

    public WorkstationEntry entry(WorkstationType type) {
        return entries.get(type);
    }

    public boolean isUnlocked(WorkstationType type) {
        return entries.containsKey(type);
    }

    public int bookshelves() {
        return bookshelves;
    }

    public boolean addBookshelf() {
        if (bookshelves >= 15 || !isUnlocked(WorkstationType.ENCHANTING_TABLE)) {
            return false;
        }
        bookshelves++;
        return true;
    }

    public boolean unlock(WorkstationType type, ItemStack source, ServerLevel level) {
        if (entries.containsKey(type)) {
            return false;
        }

        ItemStack displayStack = type == WorkstationType.ANVIL || type.isBlockEntityBacked() || type.isAether() ? source.copyWithCount(1) : type.defaultStack();
        if (displayStack.isEmpty() || !type.matches(displayStack)) {
            return false;
        }
        if (type.isAetherTicking()) {
            displayStack.remove(DataComponents.BLOCK_ENTITY_DATA);
            displayStack.remove(DataComponents.CONTAINER);
        }
        WorkstationEntry entry = new WorkstationEntry(type, displayStack);
        if (type.isBlockEntityBacked()) {
            CustomData blockEntityData = source.get(DataComponents.BLOCK_ENTITY_DATA);
            if (blockEntityData != null && !blockEntityData.isEmpty()) {
                entry.blockEntityData = blockEntityData.copyTag();
            }
        }
        if (type == WorkstationType.FURNACE || type == WorkstationType.BLAST_FURNACE || type == WorkstationType.SMOKER) {
            entry.furnace = createFurnace(source, level, type);
        } else if (type == WorkstationType.BREWING_STAND) {
            entry.brewingStand = createBrewingStand(source, level);
        } else if (type.isAetherTicking() && net.neoforged.fml.ModList.get().isLoaded("aether")) {
            entry.aetherBlockEntity = PortableWorkstationsAether.createFromStack(type, source, level);
        }
        entries.put(type, entry);
        return true;
    }

    public ItemStack remove(WorkstationType type, ServerLevel level) {
        WorkstationEntry entry = entries.remove(type);
        if (entry == null) {
            return ItemStack.EMPTY;
        }

        ItemStack result = entry.displayStack.copyWithCount(1);
        if (entry.furnace != null) {
            entry.furnace.furnaceEntity().setLevel(level);
            BlockEntityType<?> blockEntityType = type == WorkstationType.BLAST_FURNACE ? BlockEntityType.BLAST_FURNACE : type == WorkstationType.SMOKER ? BlockEntityType.SMOKER : BlockEntityType.FURNACE;
            BlockItem.setBlockEntityData(result, blockEntityType, entry.furnace.furnaceEntity().saveWithoutMetadata(level.registryAccess()));
        }
        if (entry.brewingStand != null) {
            entry.brewingStand.setLevel(level);
            BlockItem.setBlockEntityData(result, BlockEntityType.BREWING_STAND, entry.brewingStand.saveWithoutMetadata(level.registryAccess()));
        }
        if (type.isAetherTicking() && net.neoforged.fml.ModList.get().isLoaded("aether")) {
            PortableWorkstationsAether.writeToStack(type, entry.aetherBlockEntity, result, level);
        }
        if (type.isBlockEntityBacked()) {
            result.remove(DataComponents.BLOCK_ENTITY_DATA);
            if (entry.blockEntityData != null && !entry.blockEntityData.isEmpty()) {
                Block block = type.defaultBlock();
                if (block instanceof EntityBlock entityBlock) {
                    BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
                    if (blockEntity != null) {
                        blockEntity.setLevel(level);
                        blockEntity.loadWithComponents(entry.blockEntityData, level.registryAccess());
                        blockEntity.saveToItem(result, level.registryAccess());
                    }
                } else {
                    result.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(entry.blockEntityData.copy()));
                }
            }
        }
        return result;
    }

    public boolean damageAnvil() {
        WorkstationEntry entry = entries.get(WorkstationType.ANVIL);
        if (entry == null) {
            return false;
        }

        BlockState state = Block.byItem(entry.displayStack.getItem()).defaultBlockState();
        BlockState damaged = AnvilBlock.damage(state);
        if (damaged == null) {
            entries.remove(WorkstationType.ANVIL);
            return false;
        }
        entry.displayStack = new ItemStack(damaged.getBlock().asItem());
        return true;
    }

    public void tickFurnaces(ServerLevel level) {
        for (WorkstationEntry entry : entries.values()) {
            if (entry.furnace == null) {
                continue;
            }
            entry.furnace.furnaceEntity().setLevel(level);
            if (!entry.furnace.furnaceEntity().getItem(0).isEmpty() || !entry.furnace.furnaceEntity().getItem(1).isEmpty() || entry.furnace.getPortableData(0) > 0 || entry.furnace.getPortableData(2) > 0) {
                PortableFurnaceTicker.tick(level, entry.furnace, entry.type == WorkstationType.BLAST_FURNACE ? net.minecraft.world.item.crafting.RecipeType.BLASTING : entry.type == WorkstationType.SMOKER ? net.minecraft.world.item.crafting.RecipeType.SMOKING : net.minecraft.world.item.crafting.RecipeType.SMELTING);
            }
        }
    }

    public void tickBrewingStands(ServerLevel level, BlockPos soundPos) {
        for (WorkstationEntry entry : entries.values()) {
            if (entry.brewingStand == null) {
                continue;
            }
            entry.brewingStand.setLevel(level);
            BrewingStandBlockEntity.serverTick(level, soundPos, Blocks.BREWING_STAND.defaultBlockState(), entry.brewingStand);
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag root = new CompoundTag();
        root.putInt(BOOKSHELVES_TAG, bookshelves);
        ListTag serializedEntries = new ListTag();
        for (WorkstationEntry entry : entries.values()) {
            CompoundTag serializedEntry = new CompoundTag();
            serializedEntry.putString(TYPE_TAG, entry.type.id());
            serializedEntry.put(STACK_TAG, entry.displayStack.save(provider, new CompoundTag()));
            if (entry.furnace != null) {
                serializedEntry.put(FURNACE_TAG, entry.furnace.furnaceEntity().saveWithoutMetadata(provider));
            }
            if (entry.brewingStand != null) {
                serializedEntry.put(BREWING_STAND_TAG, entry.brewingStand.saveWithoutMetadata(provider));
            }
            if (entry.aetherBlockEntity != null && net.neoforged.fml.ModList.get().isLoaded("aether")) {
                serializedEntry.put(AETHER_ENTITY_TAG, PortableWorkstationsAether.saveEntity(entry.aetherBlockEntity, provider));
            } else if (entry.aetherTag != null && !entry.aetherTag.isEmpty()) {
                serializedEntry.put(AETHER_ENTITY_TAG, entry.aetherTag.copy());
            }
            if (entry.blockEntityData != null && !entry.blockEntityData.isEmpty()) {
                serializedEntry.put(BLOCK_ENTITY_TAG, entry.blockEntityData.copy());
            }
            serializedEntries.add(serializedEntry);
        }
        root.put(ENTRIES_TAG, serializedEntries);
        return root;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag root) {
        entries.clear();
        bookshelves = Math.max(0, Math.min(15, root.getInt(BOOKSHELVES_TAG)));
        ListTag serializedEntries = root.getList(ENTRIES_TAG, 10);
        for (int index = 0; index < serializedEntries.size(); index++) {
            CompoundTag serializedEntry = serializedEntries.getCompound(index);
            WorkstationType type = WorkstationType.byId(serializedEntry.getString(TYPE_TAG));
            if (type == null || entries.containsKey(type)) {
                continue;
            }

            ItemStack stack = ItemStack.parseOptional(provider, serializedEntry.getCompound(STACK_TAG));
            if (!type.matches(stack)) {
                stack = type.defaultStack();
            }
            if (stack.isEmpty() || !type.matches(stack)) {
                continue;
            }
            WorkstationEntry entry = new WorkstationEntry(type, stack.copyWithCount(1));
            if ((type == WorkstationType.FURNACE || type == WorkstationType.BLAST_FURNACE || type == WorkstationType.SMOKER) && serializedEntry.contains(FURNACE_TAG, 10)) {
                entry.furnace = createFurnaceFromTag(serializedEntry.getCompound(FURNACE_TAG), provider, type);
            } else if (type == WorkstationType.BREWING_STAND && serializedEntry.contains(BREWING_STAND_TAG, 10)) {
                entry.brewingStand = createBrewingStandFromTag(serializedEntry.getCompound(BREWING_STAND_TAG), provider);
            } else if (type.isAetherTicking() && serializedEntry.contains(AETHER_ENTITY_TAG, 10)) {
                CompoundTag savedAetherTag = serializedEntry.getCompound(AETHER_ENTITY_TAG).copy();
                if (net.neoforged.fml.ModList.get().isLoaded("aether")) {
                    entry.aetherBlockEntity = PortableWorkstationsAether.createFromTag(type, savedAetherTag, provider);
                } else {
                    entry.aetherTag = savedAetherTag;
                }
            }
            if (type.isBlockEntityBacked() && serializedEntry.contains(BLOCK_ENTITY_TAG, 10)) {
                entry.blockEntityData = serializedEntry.getCompound(BLOCK_ENTITY_TAG).copy();
            }
            entries.put(type, entry);
        }
    }

    private static PortableFurnaceAccess createFurnace(ItemStack source, ServerLevel level, WorkstationType type) {
        PortableFurnaceAccess furnace = type == WorkstationType.BLAST_FURNACE
                ? new PortableBlastFurnaceBlockEntity(BlockPos.ZERO, Blocks.BLAST_FURNACE.defaultBlockState())
                : type == WorkstationType.SMOKER
                ? new PortableSmokerBlockEntity(BlockPos.ZERO, Blocks.SMOKER.defaultBlockState())
                : new PortableFurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        furnace.furnaceEntity().setLevel(level);
        CustomData blockEntityData = source.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockEntityData != null && !blockEntityData.isEmpty()) {
            furnace.furnaceEntity().loadWithComponents(blockEntityData.copyTag(), level.registryAccess());
        }
        return furnace;
    }

    private static PortableFurnaceAccess createFurnaceFromTag(CompoundTag tag, HolderLookup.Provider provider, WorkstationType type) {
        PortableFurnaceAccess furnace = type == WorkstationType.BLAST_FURNACE
                ? new PortableBlastFurnaceBlockEntity(BlockPos.ZERO, Blocks.BLAST_FURNACE.defaultBlockState())
                : type == WorkstationType.SMOKER
                ? new PortableSmokerBlockEntity(BlockPos.ZERO, Blocks.SMOKER.defaultBlockState())
                : new PortableFurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        furnace.furnaceEntity().loadWithComponents(tag, provider);
        return furnace;
    }

    private static PortableBrewingStandBlockEntity createBrewingStand(ItemStack source, ServerLevel level) {
        PortableBrewingStandBlockEntity brewingStand = new PortableBrewingStandBlockEntity(BlockPos.ZERO, Blocks.BREWING_STAND.defaultBlockState());
        brewingStand.setLevel(level);
        CustomData blockEntityData = source.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockEntityData != null && !blockEntityData.isEmpty()) {
            brewingStand.loadWithComponents(blockEntityData.copyTag(), level.registryAccess());
        }
        return brewingStand;
    }

    private static PortableBrewingStandBlockEntity createBrewingStandFromTag(CompoundTag tag, HolderLookup.Provider provider) {
        PortableBrewingStandBlockEntity brewingStand = new PortableBrewingStandBlockEntity(BlockPos.ZERO, Blocks.BREWING_STAND.defaultBlockState());
        brewingStand.loadWithComponents(tag, provider);
        return brewingStand;
    }

    public static final class WorkstationEntry {
        private final WorkstationType type;
        private ItemStack displayStack;
        private CompoundTag blockEntityData = new CompoundTag();
        private PortableFurnaceAccess furnace;
        private PortableBrewingStandBlockEntity brewingStand;
        private Object aetherBlockEntity;
        private CompoundTag aetherTag;

        private WorkstationEntry(WorkstationType type, ItemStack displayStack) {
            this.type = type;
            this.displayStack = displayStack;
        }

        public WorkstationType type() {
            return type;
        }

        public ItemStack displayStack() {
            return displayStack;
        }

        public CompoundTag blockEntityData() {
            return blockEntityData;
        }

        public void setBlockEntityData(CompoundTag blockEntityData) {
            this.blockEntityData = blockEntityData == null ? new CompoundTag() : blockEntityData.copy();
        }

        public ItemStack syncStack() {
            ItemStack copy = displayStack.copyWithCount(1);
            if (type.isBlockEntityBacked()) {
                if (blockEntityData == null || blockEntityData.isEmpty()) {
                    copy.remove(DataComponents.BLOCK_ENTITY_DATA);
                } else {
                    copy.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(blockEntityData.copy()));
                }
            }
            return copy;
        }

        public PortableFurnaceAccess furnace() {
            return furnace;
        }

        public PortableBrewingStandBlockEntity brewingStand() {
            return brewingStand;
        }

        public Object aetherBlockEntity() {
            return aetherBlockEntity;
        }

        public void setAetherBlockEntity(Object aetherBlockEntity) {
            this.aetherBlockEntity = aetherBlockEntity;
        }

        public CompoundTag aetherTag() {
            return aetherTag;
        }

        public void setAetherTag(CompoundTag aetherTag) {
            this.aetherTag = aetherTag;
        }
    }
}
