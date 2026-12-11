package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import oxded.renaissance.Blocks;
import oxded.renaissance.Data;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.world.item.Items.*;

public class BlockLootTableProvider extends FabricBlockLootTableProvider {
    public BlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        add(Blocks.TOMBSTONE,
                LootTable.lootTable().withPool(
                        LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(
                                LootItem.lootTableItem(Blocks.TOMBSTONE).apply(
                                        CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                                .include(Data.NAME_COMPONENT)
                                                .include(Data.OWNER_COMPONENT)
                                )
                        )
            )
        );
        add(Blocks.STATUE, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(
                                LootItem.lootTableItem(REDSTONE_ORE)
                                        .when(hasSilkTouch())
                                        .otherwise(applyExplosionCondition(Blocks.STATUE, LootItem.lootTableItem(REDSTONE)))
                        )
                )
        );
    }
}
