package br.com.ovigia;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SanityPayload(int value) implements CustomPayload {
    public static final Id<SanityPayload> ID = new Id<>(Identifier.of("ovigia", "sanity"));
    public static final PacketCodec<RegistryByteBuf, SanityPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, SanityPayload::value, SanityPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
