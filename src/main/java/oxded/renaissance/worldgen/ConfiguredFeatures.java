package oxded.renaissance.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import oxded.renaissance.Renaissance;

public class ConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHRINE =
            ResourceKey.create(
                    Registries.CONFIGURED_FEATURE,
                    Renaissance.id("shrine")
            );


    public static void configure(BootstrapContext<ConfiguredFeature<?,?>> context) {
    }
}
