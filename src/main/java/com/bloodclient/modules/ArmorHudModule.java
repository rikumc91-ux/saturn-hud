package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Armor and held item drawn as icons with remaining durability. */
public final class ArmorHudModule extends HudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

    public ArmorHudModule() {
        super("armor_hud", "Armor Status", "Gear icons with durability", Category.HUD, 0.99, 0.75);
    }

    public List<ItemStack> items() {
        LocalPlayer player = Minecraft.getInstance().player;
        List<ItemStack> items = new ArrayList<>();
        if (player == null) return items;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        return items;
    }

    @Override
    public String text() { return items().isEmpty() ? "" : name(); }
}
