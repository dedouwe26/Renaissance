package oxded.renaissance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class LifeCriterion extends SimpleCriterionTrigger<LifeCriterion.Conditions> {
    public enum Event implements StringRepresentable {
        AddedLife("added_life"),
        RemovedLife("removed_life"),
        RevivedSomeone("revived_someone"),
        GotBanished("got_banished"),
        GotRevived("got_revived");

        public static final StringRepresentable.EnumCodec<Event> CODEC = StringRepresentable.fromEnum(Event::values);

        private final String name;

        Event(String name) {
            this.name = name;
        }

        @Override
        public @NonNull String getSerializedName() {
            return name;
        }
    }

    public void trigger(ServerPlayer player, Event event) {
        trigger(player, (c) -> c.requirementsMet(event));
    }

    @Override
    public @NonNull Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<ContextAwarePredicate> playerPredicate, Event event) implements SimpleInstance {
        public static Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                Event.CODEC.fieldOf("event").forGetter(Conditions::event)
        ).apply(instance, Conditions::new));

        @Override
        public @NonNull Optional<ContextAwarePredicate> player() {
            return playerPredicate;
        }

        public boolean requirementsMet(Event event) {
            return event == this.event;
        }
    }
}
