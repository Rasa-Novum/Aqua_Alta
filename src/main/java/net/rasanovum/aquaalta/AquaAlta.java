package net.rasanovum.aquaalta;

import eu.midnightdust.lib.config.MidnightConfig;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AquaAlta {
	public static final String MOD_ID = "aqua-alta";
	public static final String NEOFORGE_MOD_ID = "aqua_alta";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private AquaAlta() {
	}

	public static void initialize() {
		LOGGER.info("Bring me that horizon!");
		MidnightConfig.init(MOD_ID, AquaAltaConfig.class);
	}
}
