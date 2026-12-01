package com.portable_workstations.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class PortableWorkstationsMixinPlugin implements IMixinConfigPlugin {
    private boolean apotheosisLoaded;
    private boolean tinkersLoaded;
    private boolean tetraLoaded;
    private boolean ironsSpellbooksLoaded;
    private boolean aetherLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList modList = LoadingModList.get();
        apotheosisLoaded = modList.getModFileById("apotheosis") != null;
        tinkersLoaded = modList.getModFileById("tconstruct") != null && modList.getModFileById("mantle") != null;
        tetraLoaded = modList.getModFileById("tetra") != null;
        ironsSpellbooksLoaded = modList.getModFileById("irons_spellbooks") != null;
        aetherLoaded = modList.getModFileById("aether") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("ServerLevelMixin") || mixinClassName.endsWith("BrewingStandBlockEntityMixin")) {
            return true;
        }
        if (mixinClassName.contains("Mantle")) {
            return tinkersLoaded;
        }
        if (mixinClassName.contains("Tetra")) {
            return tetraLoaded;
        }
        if (mixinClassName.contains("Irons")) {
            return ironsSpellbooksLoaded;
        }
        if (mixinClassName.contains("Aether")) {
            return aetherLoaded;
        }
        return apotheosisLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
