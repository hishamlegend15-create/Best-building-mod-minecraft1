package com.autobuilder.common.item;

import com.autobuilder.client.gui.AutoBuilderScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class AutoBuilderWand extends Item {

    public AutoBuilderWand() {
        super(new Item.Properties()
            .stacksTo(1)
        );
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (level.isClientSide && player.isShiftKeyDown()) {
            openAutoBuilderGUI();
            return InteractionResultHolder.success(itemStack);
        }

        return InteractionResultHolder.pass(itemStack);
    }

    @OnlyIn(Dist.CLIENT)
    private void openAutoBuilderGUI() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new AutoBuilderScreen());
    }
}
