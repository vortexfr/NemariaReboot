package fr.shardaria.nemaria.hogutils.api.utils;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

public class MapUtils {

    public static <T extends Enum<?>> Object2ObjectLinkedOpenHashMap<String, T> enumToMap(Class<T> e) {
        Object2ObjectLinkedOpenHashMap<String, T> map = new Object2ObjectLinkedOpenHashMap<>();
        T[] values = e.getEnumConstants();
        if (values != null) {
            for (T val : values) {
                map.put(val.name(), val);
            }
        }
        return map;
    }
}
