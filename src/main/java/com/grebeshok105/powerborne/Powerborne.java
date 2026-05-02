package com.grebeshok105.powerborne;

import com.grebeshok105.powerborne.block.PowerborneBlocks;
import com.grebeshok105.powerborne.entity.PowerborneEntities;
import com.grebeshok105.powerborne.item.PowerborneItemGroups;
import com.grebeshok105.powerborne.item.PowerborneItems;
import com.grebeshok105.powerborne.network.PowerborneNetworking;
import com.grebeshok105.powerborne.sound.PowerborneSounds;
import com.grebeshok105.powerborne.thor.ThorEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Powerborne implements ModInitializer {
    public static final String MOD_ID = "powerborne";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PowerborneSounds.initialize();
        PowerborneBlocks.initialize();
        PowerborneItems.initialize();
        PowerborneItemGroups.initialize();
        PowerborneEntities.initialize();
        PowerborneNetworking.initialize();
        ThorEvents.initialize();
        LOGGER.info("Initialized Powerborne");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
