package oxded.renaissance.client.rendering;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import oxded.renaissance.LimboSystem;

public class LimboFogEnvironment extends FogEnvironment {
    @Override
    public void setupFog(@NonNull FogData fogData, Camera camera, @NonNull ClientLevel clientLevel, float f, @NonNull DeltaTracker deltaTracker) {
        if (!isApplicable(FogType.NONE, camera.entity())) return;
        fogData.environmentalStart = 10;
        fogData.environmentalEnd = 100;
        fogData.skyEnd = 100;
        fogData.cloudEnd = 100;
    }

    @Override
    public int getBaseColor(@NonNull ClientLevel clientLevel, @NonNull Camera camera, int i, float f) {
        return ARGB.colorFromFloat(1f, 0.4f, 0.4f, 0.4f);
    }

    @Override
    public float getModifiedDarkness(@NonNull LivingEntity livingEntity, float f, float g) {
        return 0.3f;
    }

    @Override
    public boolean modifiesDarkness() {
        return true;
    }

    @Override
    public boolean isApplicable(@Nullable FogType fogType, @NonNull Entity entity) {
        return entity instanceof Player p && LimboSystem.isInLimbo(p);
    }
}
