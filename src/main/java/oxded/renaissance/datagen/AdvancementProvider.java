package oxded.renaissance.datagen;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.EntitySubPredicate;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.KilledTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import oxded.renaissance.LiveSystem;
import oxded.renaissance.Renaissance;
import oxded.renaissance.advancement.Criteria;
import oxded.renaissance.advancement.GivesLifePredicate;
import oxded.renaissance.advancement.LimboCriterion;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static oxded.renaissance.Items.FLASK_OF_LIFE;
import static oxded.renaissance.Items.REAPERS_SCYTHE;

public class AdvancementProvider extends FabricAdvancementProvider {
    protected AdvancementProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
        var enteringLimbo = Advancement.Builder.advancement()
                .display(
                        Items.WITHER_ROSE,
                        Component.literal("Checking in"),
                        Component.literal("Getting pulled into limbo."),
                        Identifier.withDefaultNamespace("textures/gui/advancements/backgrounds/adventure.png"),
                        AdvancementType.TASK,
                        true,
                        false,
                        false
                )
                .addCriterion("entered_limbo", Criteria.LIMBO.createCriterion(new LimboCriterion.Conditions(Optional.empty(), true)))
                .save(consumer, Renaissance.MOD_ID+":entering_limbo");

        var exitingLimbo = Advancement.Builder.advancement()
                .display(
                        Items.POPPY,
                        Component.literal("I'm not coming back"),
                        Component.literal("Getting pushed out of limbo."),
                        Identifier.withDefaultNamespace("textures/gui/advancements/backgrounds/adventure.png"),
                        AdvancementType.GOAL,
                        true,
                        false,
                        false
                )
                .addCriterion("exited_limbo", Criteria.LIMBO.createCriterion(new LimboCriterion.Conditions(Optional.empty(), false)))
                .save(consumer, Renaissance.MOD_ID+":exiting_limbo");

        // TODO: Obtaining the Flask of Life, regaining a life (A life for a life), reviving someone (a helping hand, all that effort)
        var obtainingFlask = Advancement.Builder.advancement()
                .display(
                        FLASK_OF_LIFE,
                        Component.literal("A higher being?"),
                        Component.literal("Don't throw it at me!"),
                        Identifier.withDefaultNamespace("textures/gui/advancements/backgrounds/adventure.png"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("obtained_flask", InventoryChangeTrigger.TriggerInstance.hasItems(FLASK_OF_LIFE))
                .save(consumer, Renaissance.MOD_ID+":obtaining_flask");

        var regainingLife = Advancement.Builder.advancement()
                .display(
                        REAPERS_SCYTHE,
                        Component.literal("A life for a life"),
                        Component.literal("Feel that on your hands?"),
                        Identifier.withDefaultNamespace("textures/gui/advancements/backgrounds/adventure.png"),
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion("obtained_flask", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().subPredicate(new GivesLifePredicate()), (source) -> {
                    if (source.)
                }));
    }
}
