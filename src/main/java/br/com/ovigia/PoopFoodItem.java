package br.com.ovigia;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

public final class PoopFoodItem extends Item {
    public PoopFoodItem(Settings settings) { super(settings); }
    @Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (user instanceof ServerPlayerEntity player) SanityManager.healFromFood(player);
        return result;
    }
}
