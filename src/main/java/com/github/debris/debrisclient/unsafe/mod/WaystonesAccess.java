package com.github.debris.debrisclient.unsafe.mod;

import com.github.debris.debrisclient.inventory.sort.Permutations;
import com.github.debris.debrisclient.util.StringUtil;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.blay09.mods.waystones.network.NetworkHandler;
import net.blay09.mods.waystones.network.message.MessageSortWaystone;
import net.blay09.mods.waystones.util.WaystoneEntry;

import java.util.Comparator;
import java.util.function.BiConsumer;

public class WaystonesAccess {
    public static void sort(WaystoneEntry[] entries) {
        Object2IntMap<WaystoneEntry> indexMap = new Object2IntOpenHashMap<>();
        for (int i = 0; i < entries.length; i++) {
            indexMap.put(entries[i], i);
        }
        Comparator<WaystoneEntry> sorter = Comparator.comparing(WaystoneEntry::getName, StringUtil::naturalCompare);
        BiConsumer<WaystoneEntry, WaystoneEntry> swapAction = (e1, e2) -> NetworkHandler.channel.sendToServer(
                new MessageSortWaystone(indexMap.get(e1), indexMap.get(e2))
        );
        Permutations.ofOptimal(entries, sorter).operate(entries, swapAction);
    }
}
