package br.com.ovigia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
public record HorrorPayload(int kind) implements CustomPayload {
    public static final Id<HorrorPayload> ID = new Id<>(Identifier.of("ovigia", "horror_event"));
    public static final PacketCodec<RegistryByteBuf, HorrorPayload> CODEC = PacketCodec.tuple(PacketCodecs.VAR_INT, HorrorPayload::kind, HorrorPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
