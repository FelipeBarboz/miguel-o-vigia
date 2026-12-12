package br.com.ovigia;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ChaseMusicPayload(boolean playing) implements CustomPayload {
    public static final Id<ChaseMusicPayload> ID = new Id<>(Identifier.of("ovigia", "chase_music"));
    public static final PacketCodec<RegistryByteBuf, ChaseMusicPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.BOOL, ChaseMusicPayload::playing, ChaseMusicPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
