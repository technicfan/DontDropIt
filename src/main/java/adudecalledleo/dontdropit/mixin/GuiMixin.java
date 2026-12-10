package adudecalledleo.dontdropit.mixin;

import adudecalledleo.dontdropit.DropDelayRenderer;
import net.minecraft.client.DeltaTracker;
//? if >=26.4
/*import net.minecraft.client.Minecraft;*/
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "renderSlot", at = @At(value = "TAIL"))
    public void renderHotbarDropProgress(GuiGraphics graphics, int x, int y,
            //? if <26.4
            DeltaTracker tickCounter,
            Player player, ItemStack stack, int seed, CallbackInfo ci) {
        //? if >=26.4
        /*DeltaTracker tickCounter = Minecraft.getInstance().getDeltaTracker();*/
        DropDelayRenderer.renderOverlay(graphics, stack, tickCounter, x, y);
    }
}
