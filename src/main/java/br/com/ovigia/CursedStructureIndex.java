package br.com.ovigia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Pure-Java spatial index of generated cursed structures (testable without Minecraft runtime). */
public final class CursedStructureIndex {
    public static final int MAX_ENTRIES = 2048;

    public record Entry(int x, int y, int z, String variant) {
        public long squaredDistanceTo(int px, int py, int pz) {
            long dx = (long) x - px;
            long dy = (long) y - py;
            long dz = (long) z - pz;
            return dx * dx + dy * dy + dz * dz;
        }

        public boolean isInsideOrVeryNear(int px, int py, int pz) {
            long dx = (long) px - x;
            long dz = (long) pz - z;
            return dx * dx + dz * dz <= 9 * 9 && py >= y - 4 && py <= y + 22;
        }
    }

    private record Key(int x, int y, int z) {}

    private final List<Entry> entries = new ArrayList<>();
    private final Set<Key> keys = new HashSet<>();

    public boolean add(int x, int y, int z, String variant) {
        Key key = new Key(x, y, z);
        if (!keys.add(key)) return false;
        if (entries.size() >= MAX_ENTRIES) {
            Entry removed = entries.remove(0);
            keys.remove(new Key(removed.x(), removed.y(), removed.z()));
        }
        entries.add(new Entry(x, y, z, variant));
        return true;
    }

    public int size() {
        return entries.size();
    }

    public List<Entry> all() {
        return List.copyOf(entries);
    }

    public Entry nearest(int x, int y, int z) {
        return entries.stream()
            .min(Comparator.comparingLong(e -> e.squaredDistanceTo(x, y, z)))
            .orElse(null);
    }

    public List<Entry> nearest(int x, int y, int z, int limit) {
        if (limit <= 0 || entries.isEmpty()) return List.of();
        return entries.stream()
            .sorted(Comparator.comparingLong(e -> e.squaredDistanceTo(x, y, z)))
            .limit(limit)
            .toList();
    }
}
