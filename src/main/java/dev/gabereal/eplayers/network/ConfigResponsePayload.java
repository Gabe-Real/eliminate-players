package dev.gabereal.eplayers.network;

import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: whether the client's config matched. */
public record ConfigResponsePayload(boolean matches) implements CustomPayload {
    public static final CustomPayload.Id<ConfigResponsePayload> ID =
            new CustomPayload.Id<>(Identifier.of(EliminatePlayers.MOD_ID, "config_response"));

    public static final PacketCodec<PacketByteBuf, ConfigResponsePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, ConfigResponsePayload::matches,
            ConfigResponsePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
