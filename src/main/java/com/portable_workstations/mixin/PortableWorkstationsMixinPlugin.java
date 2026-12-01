package com.portable_workstations.mixin;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class PortableWorkstationsMixinPlugin implements IMixinConfigPlugin {
    private boolean placeboLoaded;
    private boolean apotheosisLoaded;
    private boolean apothicEnchantingLoaded;
    private boolean ironsSpellbooksLoaded;
    private boolean aetherLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList modList = LoadingModList.get();
        placeboLoaded = modList.getModFileById("placebo") != null;
        apotheosisLoaded = modList.getModFileById("apotheosis") != null;
        apothicEnchantingLoaded = modList.getModFileById("apothic_enchanting") != null;
        ironsSpellbooksLoaded = modList.getModFileById("irons_spellbooks") != null;
        aetherLoaded = modList.getModFileById("aether") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("BlockEntityMenuMixin")) {
            return placeboLoaded;
        }
        if (mixinClassName.contains("Apotheosis")) {
            return apotheosisLoaded;
        }
        if (mixinClassName.contains("Apothic")) {
            return apothicEnchantingLoaded;
        }
        if (mixinClassName.contains("Irons")) {
            return ironsSpellbooksLoaded;
        }
        if (mixinClassName.contains("Aether")) {
            return aetherLoaded;
        }
        return true;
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
