package oxded.renaissance;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import oxded.renaissance.advancement.Criteria;

public class Renaissance implements ModInitializer {
	public static final String MOD_ID = "renaissance";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		Command.initialize();
		Blocks.initialize();
		BlockEntities.initialize();
		Items.initialize();
		Data.initialize();
		Criteria.initialize();
		Sounds.initialize();

		StorageSystem.initialize();
		LiveSystem.initialize();
		LimboSystem.initialize();
		MotionSystem.initialize();
		AnimationSystem.initialize();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
