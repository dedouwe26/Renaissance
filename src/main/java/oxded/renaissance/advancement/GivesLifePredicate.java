package oxded.renaissance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.criterion.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import oxded.renaissance.LiveSystem;

public class GivesLifePredicate implements EntitySubPredicate {
    public static final Codec<GivesLifePredicate> CODEC = Codec;
    @Override
    public MapCodec<? extends EntitySubPredicate> codec() {
        return null;
    }

    @Override
    public boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        return LiveSystem.canGiveLife(entity);
    }
}
