package com.aknoia.crazypiece.integration;

import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Skips the mixins that target an optional mod when that mod is not installed.
 * <p>
 * The rule is by sub-package of {@code com.aknoia.crazypiece.mixin}: every sub-package named
 * in {@link #REQUIRED_MOD} is applied only if the mapped mod is present. Other sub-packages
 * ({@code vanilla}, {@code client}) are always applied.
 * <p>
 * Do not move this class inside the mixin package: classes there cannot be referenced directly.
 * Only compile-time constants of {@link Mods} are used here, so that class is not loaded early.
 */
public class IntegrationMixinPlugin implements IMixinConfigPlugin {
    private static final String MIXIN_PACKAGE = "com.aknoia.crazypiece.mixin.";

    private static final Map<String, String> REQUIRED_MOD = Map.of(
            "tpp", Mods.TRUE_PRIME_PIECE,
            "minepiece", Mods.MINE_PIECE,
            "mmnm", Mods.MINE_MINE_NO_MI,
            "playeranimator", Mods.PLAYER_ANIMATOR,
            "valkyrienskies", Mods.VALKYRIEN_SKIES,
            "hakminepiece", Mods.HAK_MINE_PIECE,
            "voidcentury", Mods.VOID_CENTURY
    );

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(MIXIN_PACKAGE)) {
            return true;
        }
        String rest = mixinClassName.substring(MIXIN_PACKAGE.length());
        int dot = rest.indexOf('.');
        if (dot < 0) {
            return true;
        }
        String modId = REQUIRED_MOD.get(rest.substring(0, dot));
        return modId == null || isModPresent(modId);
    }

    /** Mixin plugins run before {@code ModList} exists: only the early loading list is available. */
    private static boolean isModPresent(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
