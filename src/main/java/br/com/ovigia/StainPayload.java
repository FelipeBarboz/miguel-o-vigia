package br.com.ovigia;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StainPayload() implements CustomPayload {
    public static final StainPayload INSTANCE = new StainPayload();
    public static final Id<StainPayload> ID = new Id<>(Identifier.of("ovigia", "screen_stains"));
    public static final PacketCodec<RegistryByteBuf, StainPayload> CODEC = PacketCodec.unit(INSTANCE);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
