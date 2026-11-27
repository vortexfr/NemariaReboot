package fr.shardaria.nemaria.mixins.client;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import fr.shardaria.nemaria.client.gui.ModernCreativeTabsHelper;

@Mixin(CreativeTabs.class)
public abstract class MixinCreativeTabs {

    @Shadow
    @Final
    private int tabIndex;

    @Inject(method = "getTranslatedTabLabel", at = @At("HEAD"), cancellable = true)
    private void nemaria$modernTabLabel(CallbackInfoReturnable<String> cir) {
        String label = ModernCreativeTabsHelper.getModernLabel(this.tabIndex);
        if (label != null) {
            cir.setReturnValue(label);
        }
    }

    @Inject(method = "getIconItemStack", at = @At("HEAD"), cancellable = true)
    private void nemaria$modernTabIcon(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack icon = ModernCreativeTabsHelper.getModernIcon(this.tabIndex);
        if (icon != null) {
            cir.setReturnValue(icon);
        }
    }

    @Inject(method = "displayAllReleventItems", at = @At("HEAD"), cancellable = true)
    private void nemaria$populateModernTab(List<ItemStack> list, CallbackInfo ci) {
        if (ModernCreativeTabsHelper.populateTab((CreativeTabs) (Object) this, list)) {
            ci.cancel();
        }
    }
}
