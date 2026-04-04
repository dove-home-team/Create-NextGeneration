package io.github.dovehome.create.next.generation.network;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Function;

public class CNGPackets {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
        .named(new ResourceLocation(CreateNextGeneration.MODID, "main"))
        .networkProtocolVersion(() -> PROTOCOL_VERSION)
        .clientAcceptedVersions(PROTOCOL_VERSION::equals)
        .serverAcceptedVersions(PROTOCOL_VERSION::equals)
        .simpleChannel();

    private static int packetIndex;

    public static void register() {
        addPacket(ConfigureEntityDetectorPacket.class, ConfigureEntityDetectorPacket::new);
    }

    public static SimpleChannel getChannel() {
        return CHANNEL;
    }

    private static <T extends SimplePacketBase> void addPacket(Class<T> packetType, Function<FriendlyByteBuf, T> factory) {
        CHANNEL.registerMessage(packetIndex++, packetType, (packet, buffer) -> packet.write(buffer), factory,
            (packet, contextSupplier) -> {
                NetworkEvent.Context context = contextSupplier.get();
                context.setPacketHandled(packet.handle(context));
            });
    }
}