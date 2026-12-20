package com.benbenlaw.castingtools.modifier.tool;

import com.benbenlaw.castingtools.datamaps.CTDataMaps;
import com.benbenlaw.castingtools.modifier.Modifier;
import com.benbenlaw.castingtools.modifier.ModifierData;
import com.benbenlaw.core.recipe.ChanceResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import java.util.List;

public class PulverizingModifier extends Modifier {

    @Override
    public void onBlockDrops(BlockDropsEvent event, ModifierData data, int toolLevel) {

        ServerLevel level = event.getLevel();
        BlockState state = event.getState();

        List<ChanceResult> chanceResults = state.typeHolder().getData(CTDataMaps.PULVERIZING_BLOCKS);
        if (chanceResults == null) return;

        event.getDrops().clear();


        for (ChanceResult result : chanceResults) {
            ItemStack itemStack = result.rollOutput(level.getRandom());
            if (!itemStack.isEmpty()) event.getDrops().add(new ItemEntity(level, event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, itemStack));
        }
    }
}