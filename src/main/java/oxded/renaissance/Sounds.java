package oxded.renaissance;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class Sounds {
    public static void initialize() {
    }

    public static final Identifier LIMBO_DISC_ID = Renaissance.id("limbo_disc");
    public static final Holder<SoundEvent> LIMBO_DISC = SoundEvents.MUSIC_DISC_11; // register(LIMBO_DISC_ID)
    public static final SoundEvent LIMBO_ENTER = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent LIMBO_ENTER_NEARBY = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent LIMBO_EXIT = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent LIMBO_STEP = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent STATUE_FAR = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent STATUE_NEAR = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent FLASK_POUR = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent CHAIN_ADD = SoundEvents.END_PORTAL_FRAME_FILL;
    public static final SoundEvent CHAIN_REMOVE = SoundEvents.END_PORTAL_FRAME_FILL;


    public static final Music LIMBO_MUSIC = new Music(LIMBO_DISC, 0, 0, true);

    private static Holder.Reference<SoundEvent> registerForHolder(Identifier id) {
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
    private static SoundEvent register(Identifier id) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
}
