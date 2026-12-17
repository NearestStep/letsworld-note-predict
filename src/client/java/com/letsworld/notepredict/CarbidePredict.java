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

public final class CarbidePredict {
	private CarbidePredict() {
	}

	/**
	 * Oraxen {@code custom_variation: 6} → createNoteBlockData adds 26,
	 * then instrument = 32/25 = 1 (basedrum), note = 32%25 = 7, unpowered.
	 */
	public static BlockState noteBlockState() {
		return Blocks.NOTE_BLOCK.defaultBlockState()
				.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BASEDRUM)
				.setValue(NoteBlock.NOTE, 7)
				.setValue(NoteBlock.POWERED, false);
	}

	public static boolean isHoldingCarbideBlock() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		return isCarbideBlockItem(mc.player.getMainHandItem()) || isCarbideBlockItem(mc.player.getOffhandItem());
	}

	public static boolean isCarbideBlockItem(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BARRIER)) {
			return false;
		}
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null) {
			String id = model.toString();
			if (id.equals("oraxen:carbide_block") || id.endsWith(":carbide_block") || id.endsWith("/carbide_block")) {
				return true;
			}
		}
		return stack.getHoverName().getString().contains("Карбидный блок");
	}
}
