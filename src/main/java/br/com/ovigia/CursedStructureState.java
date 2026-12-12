package br.com.ovigia;

import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/** Persisted index of cursed Miguel structures generated in a world. */
public final class CursedStructureState extends PersistentState {
    public static final Type<CursedStructureState> TYPE =
        new Type<>(CursedStructureState::new, CursedStructureState::fromNbt, null);

    private final CursedStructureIndex index = new CursedStructureIndex();

    public void add(BlockPos pos, String variant) {
        if (index.add(pos.getX(), pos.getY(), pos.getZ(), variant)) {
            markDirty();
        }
    }

    public CursedStructureIndex.Entry nearest(BlockPos origin) {
        return index.nearest(origin.getX(), origin.getY(), origin.getZ());
    }

    public List<CursedStructureIndex.Entry> nearest(BlockPos origin, int limit) {
        return index.nearest(origin.getX(), origin.getY(), origin.getZ(), limit);
    }

    public static CursedStructureState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var state = new CursedStructureState();
        NbtList list = nbt.getList("Structures", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound item = list.getCompound(i);
            state.index.add(item.getInt("x"), item.getInt("y"), item.getInt("z"), item.getString("v"));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var list = new NbtList();
        for (CursedStructureIndex.Entry entry : index.all()) {
            var item = new NbtCompound();
            item.putInt("x", entry.x());
            item.putInt("y", entry.y());
            item.putInt("z", entry.z());
            item.putString("v", entry.variant());
            list.add(item);
        }
        nbt.put("Structures", list);
        return nbt;
    }
}
