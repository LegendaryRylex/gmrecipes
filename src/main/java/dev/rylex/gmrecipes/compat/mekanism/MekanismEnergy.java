package dev.rylex.gmrecipes.compat.mekanism;

import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeEnergy;
import mekanism.common.util.MekanismUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public final class MekanismEnergy {

    private MekanismEnergy() {}

    @Nullable
    public static Component perTick(ItemLike machine) {
        try {
            AttributeEnergy energy = Attribute.get(Block.byItem(machine.asItem()), AttributeEnergy.class);
            if (energy == null || energy.getUsage() <= 0) {
                return null;
            }
            return Component.translatable(
                    "gmrecipes.mekanism.energy_per_tick", MekanismUtils.getEnergyDisplayShort(energy.getUsage()));
        } catch (RuntimeException e) {
            return null;
        }
    }
}
