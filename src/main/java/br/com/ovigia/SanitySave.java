package br.com.ovigia;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;

/** World-owned UUID state, saved by Minecraft across deaths, disconnects and normal restarts. */
public final class SanitySave extends PersistentState {
    public static final Type<SanitySave> TYPE = new Type<>(SanitySave::new, SanitySave::fromNbt, null);
    private final Map<UUID, SanityState> players = new HashMap<>();
    public SanityState player(UUID id) { return players.computeIfAbsent(id, key -> new SanityState()); }
    public static SanitySave fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var result = new SanitySave();
        var saved = nbt.getCompound("Players");
        for (String key : saved.getKeys()) {
            try {
                if (!saved.contains(key, 3)) continue;
                var state = new SanityState();
                state.lose(100 - Math.clamp(saved.getInt(key), 0, 100));
                result.players.put(UUID.fromString(key), state);
            } catch (IllegalArgumentException exception) {
                org.slf4j.LoggerFactory.getLogger("ovigia").warn("UUID inválido no arquivo de sanidade: {}", key);
            }
        }
        return result;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var saved = new NbtCompound();
        players.forEach((id, state) -> saved.putInt(id.toString(), state.value()));
        nbt.put("Players", saved);
        return nbt;
    }
}
