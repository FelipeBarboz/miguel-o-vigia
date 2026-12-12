package br.com.ovigia;

import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;

/** Optional file round-trip test, run inside Fabric with -PvalidateSanityPersistence. */
public final class SanitySaveValidation {
    private SanitySaveValidation() {}
    public static void validate() {
        try {
            var path = Files.createTempFile("ovigia-sanity-test-", ".dat");
            try {
                var first = UUID.fromString("00000000-0000-0000-0000-000000000001");
                var second = UUID.fromString("00000000-0000-0000-0000-000000000002");
                var initial = new SanitySave();
                initial.player(first).lose(100);
                initial.player(second).lose(73);
                NbtIo.writeCompressed(initial.writeNbt(new NbtCompound(), null), path);
                var restored = SanitySave.fromNbt(NbtIo.readCompressed(path, NbtSizeTracker.ofUnlimitedBytes()), null);
                if (restored.player(first).value() != 0 || restored.player(second).value() != 27)
                    throw new AssertionError("Persistent sanity changed during disk round-trip");
                restored.player(first).recover(SanityManager.FOOD_RECOVERY);
                NbtIo.writeCompressed(restored.writeNbt(new NbtCompound(), null), path);
                var healed = SanitySave.fromNbt(NbtIo.readCompressed(path, NbtSizeTracker.ofUnlimitedBytes()), null);
                if (healed.player(first).value() != 25 || healed.player(second).value() != 27)
                    throw new AssertionError("Food recovery or player isolation was not preserved");
                System.out.println("Persistência de sanidade validada: gravação/leitura NBT, cura e isolamento por UUID.");
            } finally { Files.deleteIfExists(path); }
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Falha no teste de persistência", exception);
        }
    }
}
