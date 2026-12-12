package dev.gabereal.eplayers.network;

import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.List;

/** Server -> client: the server's list of eliminated UUIDs. */
public record ConfigCheckPayload(List<String> uuids) implements CustomPayload {
    public static final CustomPayload.Id<ConfigCheckPayload> ID =
            new CustomPayload.Id<>(Identifier.of(EliminatePlayers.MOD_ID, "config_check"));

    public static final PacketCodec<PacketByteBuf, ConfigCheckPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING.collect(PacketCodecs.toList()), ConfigCheckPayload::uuids,
            ConfigCheckPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
