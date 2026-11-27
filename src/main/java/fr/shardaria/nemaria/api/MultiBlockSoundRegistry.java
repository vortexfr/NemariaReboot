package fr.shardaria.nemaria.api;

import fr.shardaria.nemaria.api.mappings.BasicMultiBlockSound;
import fr.shardaria.nemaria.api.mappings.MultiBlockSoundContainer;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import fr.shardaria.nemaria.hogutils.api.blocksanditems.block.IMultiBlockSound;
import fr.shardaria.nemaria.hogutils.api.utils.RecipeHelper;

import java.util.HashMap;
import java.util.Map;

/// Implement the {@link IMultiBlockSound} interface on your block instead.
/// If you want to do it for another modded block, use mixins.
/// If you want it for your own block optionally, you may annotate your class with {@link cpw.mods.fml.common.Optional} or use mixins.
@Deprecated
public class MultiBlockSoundRegistry {

	@Deprecated
	public static final Map<Block, MultiBlockSoundContainer> multiBlockSounds = new HashMap<>();

	@Deprecated
	public static void addBasic(Block block, Block.SoundType type, int... metas) {
		if (RecipeHelper.validateItems(block)) {
			MultiBlockSoundContainer mbs = multiBlockSounds.computeIfAbsent(block, o -> new BasicMultiBlockSound());
			if (mbs instanceof BasicMultiBlockSound basicMultiBlockSound) {
				basicMultiBlockSound.setTypes(Utils.getSound(type), metas);
			}
		}
	}

	@Deprecated
	public enum BlockSoundType {
		BREAK,
		PLACE,
		WALK,
		HIT
	}
}