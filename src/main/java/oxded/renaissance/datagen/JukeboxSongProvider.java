package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;
import oxded.renaissance.Sounds;

import java.util.concurrent.CompletableFuture;

public class JukeboxSongProvider extends FabricDynamicRegistryProvider {
    public static final ResourceKey<JukeboxSong> LIMBO = create("limbo");

    private static ResourceKey<JukeboxSong> create(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, Renaissance.id(name));
    }

    public JukeboxSongProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registries, Entries entries) {
        entries.add(LIMBO, new JukeboxSong(
                Sounds.LIMBO_DISC,
                Component.translatable("item."+Renaissance.MOD_ID+".limbo_disc.desc"),
                120.0F, // track length in seconds
                15      // comparator output
        ));
    }

    @Override
    public @NonNull String getName() {
        return "Renaissance Jukebox Songs";
    }
}
