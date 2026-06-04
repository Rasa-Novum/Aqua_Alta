package net.rasanovum.aquaalta;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AquaAlta implements ModInitializer {
	public static final String MOD_ID = "via-romana-seafarers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Bring me that horizon!");
		MidnightConfig.init(MOD_ID, AquaAltaConfig.class);
	}
}