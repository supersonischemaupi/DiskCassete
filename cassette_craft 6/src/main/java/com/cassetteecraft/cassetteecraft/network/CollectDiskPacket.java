package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.block.entity.RecordingStudioBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by client to collect the finished Custom Music Disk from the Recording Studio.
 */
public record CollectDiskPacket(BlockPos pos) implements CustomPacketPayload {

    public static final Type<CollectDiskPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CassetteCraftMod.MOD_ID, "collect_disk"));

    public static final StreamCodec<FriendlyByteBuf, CollectDiskPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeBlockPos(pkt.pos()),
                    buf -> new CollectDiskPacket(buf.readBlockPos())
            );

    public static void handle(CollectDiskPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var level = player.level();
            if (level.getBlockEntity(pkt.pos()) instanceof RecordingStudioBlockEntity studio) {
                if (player.distanceToSqr(pkt.pos().getX(), pkt.pos().getY(), pkt.pos().getZ()) > 64) return;

                ItemStack disk = studio.collectDisk();
                if (!disk.isEmpty()) {
                    if (!player.getInventory().add(disk)) {
                        player.drop(disk, false);
                    }
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
