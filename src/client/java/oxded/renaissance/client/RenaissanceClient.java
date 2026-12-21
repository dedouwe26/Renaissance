package oxded.renaissance.client;

import net.fabricmc.api.ClientModInitializer;

public class RenaissanceClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ClientAnimationSystem.initialize();
		ClientLimboSystem.initialize();
		HUDSystem.initialize();
	}
}