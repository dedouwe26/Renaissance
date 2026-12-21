package oxded.renaissance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class LimboCriterion extends SimpleCriterionTrigger<LimboCriterion.Conditions> {
    public void trigger(ServerPlayer player, boolean entered) {
        trigger(player, conditions -> conditions.requirementsMet(entered));
    }

    @Override
    public @NonNull Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<ContextAwarePredicate> playerPredicate, boolean entered) implements SimpleCriterionTrigger.SimpleInstance {
        public static Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                Codec.BOOL.fieldOf("entered").forGetter(Conditions::entered)
        ).apply(instance, Conditions::new));

        @Override
        public @NonNull Optional<ContextAwarePredicate> player() {
            return playerPredicate;
        }

        public boolean requirementsMet(boolean entered) {
            return entered == this.entered;
        }
    }
}
