package com.letsworld.notepredict;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public final class SeismicPredict {
	private SeismicPredict() {
	}

	/**
	 * Oraxen {@code custom_variation: 7} → createNoteBlockData adds 26,
	 * then instrument = 33/25 = 1 (basedrum), note = 33%25 = 8, unpowered.
	 */
	public static BlockState noteBlockState() {
		return Blocks.NOTE_BLOCK.defaultBlockState()
				.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BASEDRUM)
				.setValue(NoteBlock.NOTE, 8)
				.setValue(NoteBlock.POWERED, false);
	}

	public static boolean isHoldingSeismicTnt() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		return isSeismicTntItem(mc.player.getMainHandItem()) || isSeismicTntItem(mc.player.getOffhandItem());
	}

	public static boolean isSeismicTntItem(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BARRIER)) {
			return false;
		}
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null) {
			String id = model.toString();
			if (id.equals("oraxen:seismic_tnt") || id.endsWith(":seismic_tnt") || id.endsWith("/seismic_tnt")) {
				return true;
			}
		}
		return stack.getHoverName().getString().contains("Сейсмический динамит");
	}

	/** Placed seismic dynamite: note_block basedrum note 8 (Oraxen custom-variation 7). */
	public static boolean isSeismicBlock(BlockState state) {
		return state != null
				&& state.is(Blocks.NOTE_BLOCK)
				&& state.getValue(NoteBlock.INSTRUMENT) == NoteBlockInstrument.BASEDRUM
				&& state.getValue(NoteBlock.NOTE) == 8;
	}

	/**
	 * Server marks ignited seismic TNT as vanilla TNTPrimed with scoreboard tag
	 * {@code seismic_tnt}, hidden custom name {@code seismic_tnt}, and
	 * {@code setBlockData} of the variation-7 note block. Any one of these is enough.
	 */
	public static boolean isSeismicPrimed(PrimedTnt tnt) {
		if (tnt.entityTags().contains("seismic_tnt")) {
			return true;
		}
		Component name = tnt.getCustomName();
		if (name != null) {
			String raw = name.getString();
			if (raw != null && raw.contains("seismic_tnt")) {
				return true;
			}
		}
		BlockState state = tnt.getBlockState();
		return state != null
				&& state.is(Blocks.NOTE_BLOCK)
				&& state.getValue(NoteBlock.INSTRUMENT) == NoteBlockInstrument.BASEDRUM
				&& state.getValue(NoteBlock.NOTE) == 8
				&& !state.getValue(NoteBlock.POWERED);
	}
}
