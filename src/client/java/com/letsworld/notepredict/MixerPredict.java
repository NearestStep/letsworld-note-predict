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

public final class MixerPredict {
	private MixerPredict() {
	}

	/**
	 * Oraxen {@code custom_variation: 2} → createNoteBlockData adds 26,
	 * then instrument = 28/25 = 1 (basedrum), note = 28%25 = 3, unpowered.
	 * Working mixer {@code custom_variation: 5} → 31 → basedrum, note 6.
	 */
	public static BlockState noteBlockState() {
		return Blocks.NOTE_BLOCK.defaultBlockState()
				.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BASEDRUM)
				.setValue(NoteBlock.NOTE, 3)
				.setValue(NoteBlock.POWERED, false);
	}

	public static boolean isMixerState(BlockState state) {
		if (state == null || !state.is(Blocks.NOTE_BLOCK)) {
			return false;
		}
		if (state.getValue(NoteBlock.INSTRUMENT) != NoteBlockInstrument.BASEDRUM) {
			return false;
		}
		int note = state.getValue(NoteBlock.NOTE);
		return note == 3 || note == 6;
	}

	public static boolean isHoldingMixer() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		return isMixerItem(mc.player.getMainHandItem()) || isMixerItem(mc.player.getOffhandItem());
	}

	public static boolean isMixerItem(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BARRIER)) {
			return false;
		}
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null) {
			String id = model.toString();
			if (id.equals("oraxen:mixer") || id.endsWith(":mixer") || id.endsWith("/mixer")) {
				return true;
			}
		}
		return stack.getHoverName().getString().contains("Мешалка");
	}
}
