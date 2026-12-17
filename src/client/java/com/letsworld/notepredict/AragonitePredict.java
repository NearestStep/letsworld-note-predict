package com.letsworld.notepredict;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public final class AragonitePredict {
	private AragonitePredict() {
	}

	/**
	 * Oraxen {@code custom_variation: 1} → createNoteBlockData adds 26,
	 * then instrument = 27/25 = 1 (basedrum), note = 27%25 = 2, unpowered.
	 */
	public static BlockState noteBlockState() {
		return Blocks.NOTE_BLOCK.defaultBlockState()
				.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BASEDRUM)
				.setValue(NoteBlock.NOTE, 2)
				.setValue(NoteBlock.POWERED, false);
	}

	public static boolean isHoldingAragonite() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		return isAragoniteItem(mc.player.getMainHandItem()) || isAragoniteItem(mc.player.getOffhandItem());
	}

	public static boolean isAragoniteItem(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BARRIER)) {
			return false;
		}
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null) {
			String id = model.toString();
			return id.equals("oraxen:aragonite_block") || id.endsWith(":aragonite_block") || id.endsWith("/aragonite_block");
		}
		return false;
	}
}
