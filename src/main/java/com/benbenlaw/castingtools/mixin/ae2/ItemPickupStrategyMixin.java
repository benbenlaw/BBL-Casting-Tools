package com.benbenlaw.castingtools.mixin.ae2;

import appeng.parts.automation.ItemPickupStrategy;
import com.benbenlaw.castingtools.item.CTDataComponent;
import com.benbenlaw.castingtools.item.ModifierComponent;
import com.benbenlaw.castingtools.modifier.ModifierRegistry;
import com.benbenlaw.castingtools.utils.ModifierHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Pseudo
@Mixin(ItemPickupStrategy.class)
public class ItemPickupStrategyMixin implements ModifierHolder {

    @Shadow
    @Final
    private ItemEnchantments enchantments;

    @Unique
    @Nullable
    private ModifierComponent castingTools$modifiers;

    @Override
    public void castingTools$setModifiers(@Nullable ModifierComponent modifiers) {
        castingTools$modifiers = modifiers;
    }

    // Modifiers join AE2's enchantment cost rules, 8x per level, Efficiency 0.85x per level, Unbreaking a chance of no cost
    @Inject(method = "calculateEnergyUsage", at = @At("RETURN"), cancellable = true)
    private void castingTools$modifierEnergy(ServerLevel level, BlockPos pos, List<ItemStack> drops, CallbackInfoReturnable<Float> cir) {
        if (castingTools$modifiers == null || cir.getReturnValue() == 0) return;

        int efficiency = 0;
        int unbreaking = 0;
        int modifierLevels = 0;

        for (Map.Entry<Identifier, Integer> entry : castingTools$modifiers.activeModifiers().entrySet()) {
            if (entry.getKey().equals(ModifierRegistry.EFFICIENCY.getId())) efficiency += entry.getValue();
            else if (entry.getKey().equals(ModifierRegistry.UNBREAKING.getId())) unbreaking += entry.getValue();
            else modifierLevels += entry.getValue();
        }

        int enchantLevels = 0;
        int enchantUnbreaking = 0;

        if (enchantments != null) {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                if (entry.getKey().is(Enchantments.UNBREAKING)) enchantUnbreaking = entry.getIntValue();
                else if (!entry.getKey().is(Enchantments.EFFICIENCY)) enchantLevels += entry.getIntValue();
            }
        }

        if (unbreaking > 0 && level.getRandom().nextInt(enchantUnbreaking + unbreaking + 1) > enchantUnbreaking) {
            cir.setReturnValue(0f);
            return;
        }

        float cost = cir.getReturnValue();
        if (efficiency > 0) cost *= (float) Math.pow(0.85, efficiency);

        if (modifierLevels > 0) {
            float ae2Multiplier = enchantLevels > 0 ? 8 * enchantLevels : 1;
            cost = cost / ae2Multiplier * 8 * (enchantLevels + modifierLevels);
        }

        cir.setReturnValue(cost);
    }

    // Planes call Block.getDrops directly, so the modifiers go on the harvest tool and BlockDropsEvent is fired here like Block.dropResources would
    @WrapOperation(
            method = "obtainBlockDrops",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;")
    )
    private List<ItemStack> castingTools$applyModifiers(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemInstance tool, Operation<List<ItemStack>> original) {
        if (castingTools$modifiers == null || !(tool instanceof ItemStack toolStack) || toolStack.isEmpty()) {
            return original.call(state, level, pos, blockEntity, breaker, tool);
        }

        toolStack.set(CTDataComponent.MODIFIER_COMPONENT.get(), castingTools$modifiers);
        List<ItemStack> drops = original.call(state, level, pos, blockEntity, breaker, toolStack);

        List<ItemEntity> entities = new ArrayList<>();
        for (ItemStack drop : drops) {
            entities.add(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop));
        }

        BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, entities, breaker, toolStack);
        NeoForge.EVENT_BUS.post(event);

        if (event.isCanceled()) return List.of();

        List<ItemStack> result = new ArrayList<>();
        for (ItemEntity entity : event.getDrops()) {
            result.add(entity.getItem());
        }

        return result;
    }
}
