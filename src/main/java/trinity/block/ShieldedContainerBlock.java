package trinity.block;

import com.mojang.serialization.MapCodec;
import igentuman.nr.api.shielding.IShieldingBlock;
import igentuman.nr.api.shielding.ShieldingTier;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import trinity.block.entity.ShieldedContainerBlockEntity;
import trinity.radiation.ShieldedRadiation;

/** Light, medium and heavy shielded containers from legacy Trinity. */
public final class ShieldedContainerBlock extends BaseEntityBlock implements IShieldingBlock {
    private final ShieldingTier shieldingTier;

    public ShieldedContainerBlock(ShieldingTier shieldingTier, Properties properties) {
        super(properties);
        this.shieldingTier = shieldingTier;
    }

    public ShieldingTier getShieldingTier() {
        return shieldingTier;
    }

    public double getShielding() {
        return ShieldedRadiation.attenuation(shieldingTier);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new ShieldedContainerBlock(shieldingTier, properties));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public double xrayAttenuationCoeff() {
        return shieldingTier.defaultXray;
    }

    @Override
    public double neutronAttenuationCoeff() {
        return shieldingTier.defaultNeutron;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShieldedContainerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ShieldedContainerBlockEntity container ? container : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                              BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof ShieldedContainerBlockEntity container) {
            serverPlayer.openMenu(container, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Every vanilla drop path (survival playerDestroy, explosion onExplosionHit and non-player
     * destroyBlock) calls getDrops with the block entity in the loot context. Creative breaking
     * never reaches this method. Returning exactly one stack avoids both content loss and the
     * double-drop risk of a separate playerWillDestroy drop.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack drop = new ItemStack(this);
        BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof ShieldedContainerBlockEntity container) {
            CompoundTag tag = container.saveWithoutMetadata(params.getLevel().registryAccess());
            tag.putDouble(ShieldedRadiation.RADIOACTIVITY_TAG,
                    ShieldedRadiation.finiteNonNegative(container.getRadioactivity()));
            BlockItem.setBlockEntityData(drop, container.getType(), tag);
        }
        return List.of(drop);
    }
}
