package com.grebeshok105.powerborne;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Powerborne implements ModInitializer {
    public static final String MOD_ID = "powerborne";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Powerborne");
    }
}
