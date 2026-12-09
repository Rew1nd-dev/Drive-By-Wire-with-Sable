package edn.stratodonut.drivebywire.items;

import edn.stratodonut.drivebywire.network.WireNetworkFullSyncPacket;
import edn.stratodonut.drivebywire.wire.WireNetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class WireCutterItem extends Item {
    public WireCutterItem(final Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(context.getPlayer() instanceof final ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        final BlockPos pos = context.getClickedPos();
        if (WireNetworkManager.removeAllFromSource(serverPlayer, level, pos)) {
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            WireNetworkFullSyncPacket.sendTo(serverPlayer);
        }

        return InteractionResult.SUCCESS;
    }
}
