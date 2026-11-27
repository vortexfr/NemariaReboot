package fr.shardaria.nemaria.hogutils.api.hogtags.helpers;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.biome.BiomeGenBase;
import fr.shardaria.nemaria.hogutils.api.hogtags.containers.InheritorContainer;
import fr.shardaria.nemaria.hogutils.api.hogtags.containers.TagContainerBasic;
import fr.shardaria.nemaria.hogutils.api.hogtags.interfaces.ITaggable;
import fr.shardaria.nemaria.hogutils.api.utils.GenericUtils;
import fr.shardaria.nemaria.hogutils.api.utils.SetPair;

import java.util.Map;
import java.util.Set;

@SuppressWarnings({"unchecked", "unused"})
public final class BiomeTags extends TagContainerBasic<BiomeGenBase> {

    public static final String CONTAINER_ID = "minecraft:worldgen/biome";

    public BiomeTags(BiomeGenBase containerObject) {
        super(REVERSE_LOOKUP_TABLE, INHERITOR_CONTAINER, containerObject);
    }

    /// Adds the following tags to the specified biome.
    public static void addTags(BiomeGenBase biome, String... tags) {
        if(tags.length == 0) {
            throw new IllegalArgumentException("Cannot add 0 tags to a biome. Varargs brain fart? Tried to add 0 tags to " + biome);
        }
        ((ITaggable) biome).addTags(tags);
    }

    /// Adds the following tags to the specified biome via its ID.
    public static void addTags(int id, String... tags) {
        addTags(GenericUtils.getBiomeFromID(id));
    }

    /// Removes the following tags to the specified biome.
    /// If the removal doesn't work, it may be part of the wildcard tags instead, or part of an inherited tags list.
    /// It may also be present in multiple lists in the inheritance tree.
    ///
    /// You can always use `/tags dump` to get a full dump of any tags registry, this one's id is `minecraft:worldgen/biome`.
    public static void removeTags(BiomeGenBase biome, String... tags) {
        if(tags.length == 0) {
            throw new IllegalArgumentException("Cannot remove 0 tags from a biome. Varargs brain fart? Tried to remove 0 tags from " + biome);
        }
        ((ITaggable) biome).removeTags(tags);
    }

    /// Removes the following tags from the specified biome via its ID
    /// If the removal doesn't work, it may be part of the wildcard tags instead, or part of an inherited tags list.
    /// It may also be present in multiple lists in the inheritance tree.
    ///
    /// You can always use `/tags dump` to get a full dump of any tags registry, this one's id is `minecraft:worldgen/biome`.
    public static void removeTags(int id, String... tags) {
        removeTags(GenericUtils.getBiomeFromID(id), tags);
    }

    /// Get the tags for the passed in biome.
    public static Set<String> getTags(BiomeGenBase biome) {
        return ((ITaggable) biome).getTags();
    }

    /// Get the tags for the passed in biome via its ID.
    public static Set<String> getTags(int id) {
        return getTags(GenericUtils.getBiomeFromID(id));
    }

    /// Returns true if the passed in biome has any of the listed tags.
    public static boolean hasTag(BiomeGenBase biome, String tag) {
        return getTags(biome).contains(tag);
    }

    private static final Map<String, SetPair<BiomeGenBase>> REVERSE_LOOKUP_TABLE = new Object2ObjectOpenHashMap<>();
    private static final InheritorContainer<BiomeGenBase> INHERITOR_CONTAINER =
        new InheritorContainer<>(REVERSE_LOOKUP_TABLE, key -> getInTag((String) key));

    /// Get the {@link BiomeGenBase}s in this tag.
    public static Set<BiomeGenBase> getInTag(String tag) {
        return REVERSE_LOOKUP_TABLE.getOrDefault(tag, SetPair.getEmpty()).getLocked();
    }

    public static void addInheritors(String inheritor, String... toInherit) {
        INHERITOR_CONTAINER.addInheritors(inheritor, toInherit);
    }

    public static void removeInheritors(String inheritor, String... toRemove) {
        INHERITOR_CONTAINER.removeInheritors(inheritor, toRemove);
    }

    public static Set<String> getInheritors(String tag) {
        return INHERITOR_CONTAINER.getInherited(tag);
    }
}
