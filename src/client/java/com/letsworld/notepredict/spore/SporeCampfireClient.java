package com.letsworld.notepredict.spore;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SporeCampfireClient {
    private SporeCampfireClient() {
    }

    public static boolean isSporeCampfireItem(ItemStack stack) {
        return matchesModel(stack, Items.SOUL_CAMPFIRE, "spore_campfire");
    }

    public static boolean isSporeTorchItem(ItemStack stack) {
        return matchesModel(stack, Items.TORCH, "spore_torch");
    }

    public static boolean isSporeLanternItem(ItemStack stack) {
        return matchesModel(stack, Items.LANTERN, "spore_lantern");
    }

    /** @return typed light constant, or -1 if not a spore light item */
    public static byte placingType(ItemStack stack) {
        if (isSporeCampfireItem(stack)) {
            return SporeCampfirePayload.TYPE_CAMPFIRE;
        }
        if (isSporeTorchItem(stack)) {
            return SporeCampfirePayload.TYPE_TORCH;
        }
        if (isSporeLanternItem(stack)) {
            return SporeCampfirePayload.TYPE_LAMP;
        }
        return -1;
    }

    private static boolean matchesModel(ItemStack stack, net.minecraft.world.item.Item item, String path) {
        if (stack.isEmpty() || !stack.is(item)) {
            return false;
        }
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        return model != null && model.getPath().equals(path);
    }
}
