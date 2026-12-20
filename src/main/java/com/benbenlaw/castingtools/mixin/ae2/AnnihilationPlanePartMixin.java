package com.benbenlaw.castingtools.mixin.ae2;

import appeng.api.behaviors.PickupStrategy;
import appeng.parts.automation.AnnihilationPlanePart;
import appeng.util.SettingsFrom;
import com.benbenlaw.castingtools.item.CTDataComponent;
import com.benbenlaw.castingtools.item.ModifierComponent;
import com.benbenlaw.castingtools.utils.ModifierHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

// Both planes copy only enchantments between the item and the part, this carries the modifiers the same way
@Pseudo
@Mixin(value = AnnihilationPlanePart.class, targets = "com.glodblock.github.extendedae.common.parts.PartSmartAnnihilationPlane")
public class AnnihilationPlanePartMixin {

    @Unique
    private static final String castingTools$KEY = "castingtools_modifiers";

    @Unique
    @Nullable
    private ModifierComponent castingTools$modifiers;

    @Inject(method = "importSettings", at = @At("RETURN"))
    private void castingTools$importModifiers(SettingsFrom mode, DataComponentMap input, @Nullable Player player, CallbackInfo ci) {
        if (mode == SettingsFrom.DISMANTLE_ITEM) castingTools$modifiers = input.get(CTDataComponent.MODIFIER_COMPONENT.get());
    }

    @Inject(method = "exportSettings", at = @At("RETURN"))
    private void castingTools$exportModifiers(SettingsFrom mode, DataComponentMap.Builder output, CallbackInfo ci) {
        if (mode == SettingsFrom.DISMANTLE_ITEM && castingTools$modifiers != null) output.set(CTDataComponent.MODIFIER_COMPONENT.get(), castingTools$modifiers);
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"))
    private void castingTools$readModifiers(ValueInput input, CallbackInfo ci) {
        castingTools$modifiers = input.read(castingTools$KEY, ModifierComponent.CODEC).orElse(null);
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"))
    private void castingTools$writeModifiers(ValueOutput output, CallbackInfo ci) {
        if (castingTools$modifiers != null) output.store(castingTools$KEY, ModifierComponent.CODEC, castingTools$modifiers);
    }

    // The strategies are cached and rebuilt by the part, so they are handed the modifiers on every lookup
    @Inject(method = "getPickupStrategies", at = @At("RETURN"))
    private void castingTools$passModifiers(CallbackInfoReturnable<List<PickupStrategy>> cir) {
        for (PickupStrategy strategy : cir.getReturnValue()) {
            if (strategy instanceof ModifierHolder holder) holder.castingTools$setModifiers(castingTools$modifiers);
        }
    }
}
