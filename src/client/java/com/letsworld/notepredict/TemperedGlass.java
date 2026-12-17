package com.letsworld.notepredict;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public final class TemperedGlass {
	private TemperedGlass() {
	}

	/**
	 * Oraxen {@code custom_variation: 8} → +26 = 34,
	 * instrument = 34/25 = 1 (basedrum), note = 34%25 = 9, unpowered.
	 */
	public static boolean isTemperedGlass(BlockState state) {
		if (state == null || !state.is(Blocks.NOTE_BLOCK)) {
			return false;
		}
		return state.getValue(NoteBlock.INSTRUMENT) == NoteBlockInstrument.BASEDRUM
				&& state.getValue(NoteBlock.NOTE) == 9
				&& !state.getValue(NoteBlock.POWERED);
	}
}