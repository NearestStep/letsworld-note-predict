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

public final class GraphitePredict {
	private GraphitePredict() {
	}

	/**
	 * Oraxen {@code custom_variation: 3} → createNoteBlockData adds 26,
	 * then instrument = 29/25 = 1 (basedrum), note = 29%25 = 4, unpowered.
	 */
	public static BlockState noteBlockState() {
		return Blocks.NOTE_BLOCK.defaultBlockState()
				.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BASEDRUM)
				.setValue(NoteBlock.NOTE, 4)
				.setValue(NoteBlock.POWERED, false);
	}

	public static boolean isHoldingGraphiteBlock() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		return isGraphiteBlockItem(mc.player.getMainHandItem()) || isGraphiteBlockItem(mc.player.getOffhandItem());
	}

	public static boolean isGraphiteBlockItem(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BARRIER)) {
			return false;
		}
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null) {
			String id = model.toString();
			if (id.equals("oraxen:graphite_block") || id.endsWith(":graphite_block") || id.endsWith("/graphite_block")) {
				return true;
			}
		}
		return stack.getHoverName().getString().contains("Графитовый блок");
	}
}
