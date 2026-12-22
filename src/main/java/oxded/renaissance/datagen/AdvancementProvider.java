package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;
import oxded.renaissance.advancement.LifeCriterion;
import oxded.renaissance.advancement.Criteria;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static oxded.renaissance.Items.FLASK_OF_LIFE;
import static oxded.renaissance.Items.REAPERS_SCYTHE;

public class AdvancementProvider extends FabricAdvancementProvider {
    public AdvancementProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.@NonNull Provider registryLookup, @NonNull Consumer<AdvancementHolder> consumer) {
        var enteringLimbo = Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:adventure/root"))
                .display(
                        Items.WITHER_ROSE,
                        Component.literal("Checking in"),
                        Component.literal("Getting pulled into limbo."),
                        null,
                        AdvancementType.TASK,
                        true,
                        false,
                        false
                )
                .addCriterion("entered_limbo", Criteria.LIFE.createCriterion(new LifeCriterion.Conditions(Optional.empty(), LifeCriterion.Event.GotBanished)))
                .save(consumer, Renaissance.MOD_ID+":entering_limbo");
        var exitingLimbo = Advancement.Builder.advancement()
                .parent(enteringLimbo)
                .display(
                        Items.POPPY,
                        Component.literal("I'm not coming back"),
                        Component.literal("Getting pushed out of limbo."),
                        null,
                        AdvancementType.GOAL,
                        true,
                        false,
                        false
                )
                .addCriterion("exited_limbo", Criteria.LIFE.createCriterion(new LifeCriterion.Conditions(Optional.empty(), LifeCriterion.Event.GotRevived)))
                .save(consumer, Renaissance.MOD_ID+":exiting_limbo");

        var obtainingFlask = Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:adventure/root"))
                .display(
                        FLASK_OF_LIFE,
                        Component.literal("A higher being?"),
                        Component.literal("Don't throw it at me!"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("obtained_flask", InventoryChangeTrigger.TriggerInstance.hasItems(FLASK_OF_LIFE))
                .save(consumer, Renaissance.MOD_ID+":obtaining_flask");
        var regainingLife = Advancement.Builder.advancement()
                .parent(obtainingFlask)
                .display(
                        REAPERS_SCYTHE,
                        Component.literal("A life for a life"),
                        Component.literal("Feel that on your hands?"),
                        null,
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion("added_life", Criteria.LIFE.createCriterion(new LifeCriterion.Conditions(Optional.empty(), LifeCriterion.Event.AddedLife)))
                .save(consumer, Renaissance.MOD_ID+":regaining_life");

        var revivingPlayer = Advancement.Builder.advancement()
                .parent(obtainingFlask)
                .display(
                        Items.FISHING_ROD,
                        Component.literal("A Helping Hand"),
                        Component.literal("All that effort..."),
                        null,
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .addCriterion("revived_player", Criteria.LIFE.createCriterion(new LifeCriterion.Conditions(Optional.empty(), LifeCriterion.Event.RevivedSomeone)))
                .save(consumer, Renaissance.MOD_ID+":reviving_player");
    }
}
