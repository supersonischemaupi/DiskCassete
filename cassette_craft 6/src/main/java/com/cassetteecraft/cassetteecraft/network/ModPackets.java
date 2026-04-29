package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CassetteCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModPackets {

    public static void register() { }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                UploadAudioPacket.TYPE,
                UploadAudioPacket.STREAM_CODEC,
                UploadAudioPacket::handle);

        registrar.playToClient(
                SyncRecordingStudioPacket.TYPE,
                SyncRecordingStudioPacket.STREAM_CODEC,
                SyncRecordingStudioPacket::handle);

        registrar.playToServer(
                CollectDiskPacket.TYPE,
                CollectDiskPacket.STREAM_CODEC,
                CollectDiskPacket::handle);

        registrar.playToServer(
                OpenRecordingStudioScreenPacket.TYPE,
                OpenRecordingStudioScreenPacket.STREAM_CODEC,
                OpenRecordingStudioScreenPacket::handle);

        registrar.playToClient(
                S2COpenRecordingStudioPacket.TYPE,
                S2COpenRecordingStudioPacket.STREAM_CODEC,
                S2COpenRecordingStudioPacket::handle);
    }
}
