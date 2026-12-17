package com.letsworld.notepredict;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LetsWorldNotePredictClient implements ClientModInitializer {
    public static final String MOD_ID = "letsworld_note_predict";
    public static final Logger LOGGER = LoggerFactory.getLogger("letsworld_note_predict");

    @Override
    public void onInitializeClient() {
        LOGGER.info("LetsWorld Note Predict 1.3.10: spore destroy particles; spore_flame; AtlasIds.PARTICLES.");
    }
}
