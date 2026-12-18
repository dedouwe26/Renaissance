package oxded.renaissance.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import oxded.renaissance.BlockEntities;
import oxded.renaissance.Data;

import java.util.UUID;

public class TombstoneBlockEntity extends BlockEntity {
    private String name = null;
    private UUID player = null;

    public TombstoneBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntities.TOMBSTONE, blockPos, blockState);
    }

    public @Nullable String getName() {
        return name;
    }
    public @Nullable UUID getPlayerUUID() {
        return player;
    }

    public void setPlayer(@NonNull Player player) {
        name = player.getName().getString();
        this.player = player.getUUID();
        setChanged();
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter dataComponentGetter) {
        super.applyImplicitComponents(dataComponentGetter);
        player = dataComponentGetter.get(Data.OWNER_COMPONENT);
        name = dataComponentGetter.get(Data.NAME_COMPONENT);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NonNull Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(Data.OWNER_COMPONENT, player);
        builder.set(Data.NAME_COMPONENT, name);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput valueOutput) {
        super.saveAdditional(valueOutput);

        if (player != null)
            valueOutput.store("player", UUIDUtil.CODEC, player);
        if (name != null)
            valueOutput.putString("name", name);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput valueInput) {
        super.loadAdditional(valueInput);

        player = valueInput.read("player", UUIDUtil.CODEC).orElse(null);
        name = valueInput.getString("name").orElse(null);
    }

    public boolean isEmpty() {
        return getName() == null && getPlayerUUID() == null;
    }
}
