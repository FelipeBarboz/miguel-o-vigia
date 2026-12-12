package br.com.ovigia;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StructureMusicPayload(boolean playing) implements CustomPayload {
    public static final Id<StructureMusicPayload> ID = new Id<>(Identifier.of("ovigia", "structure_music"));
    public static final PacketCodec<RegistryByteBuf, StructureMusicPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.BOOL, StructureMusicPayload::playing, StructureMusicPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
