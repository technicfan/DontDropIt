package adudecalledleo.dontdropit.mixin.abstractcontainerscreen;

import adudecalledleo.dontdropit.DropDelayRenderer;
import adudecalledleo.dontdropit.IgnoredSlots;
import adudecalledleo.dontdropit.ModKeyMappings;
import adudecalledleo.dontdropit.config.FavouredChecker;
import adudecalledleo.dontdropit.config.ModConfig;
import adudecalledleo.dontdropit.duck.HandledScreenHooks;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
//? if >=26.4 {
/*
import java.util.List;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.inventory.SlotGroup;
*/
//?}
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static adudecalledleo.dontdropit.ModKeyMappings.keyDropStack;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin_HooksAndMisc<T extends AbstractContainerMenu> extends Screen implements HandledScreenHooks {
    @Shadow @Final protected T menu;
    //? if >=26.4
    /*@Shadow @Final private List<SlotGroup> slotGroups;*/

    //? if <26.4 {
    @Shadow protected Slot hoveredSlot;
    //?} else {
    /*
    @Shadow protected abstract SlotWidget getHoveredSlot();
    @Shadow private int topPos;
    @Shadow private int leftPos;
    */
    //?}

    @Shadow protected abstract void slotClicked(
            //? if <26.4 {
            Slot slot,
            //?} else {
            /*SlotWidget slotWidget,*/
            //?}
            int invSlot, int button, ClickType actionType);

    private Slot hoveredSlot() {
        //? if <26.4 {
        return hoveredSlot;
        //?} else {
        /*
        SlotWidget hoveredSlotWidget = getHoveredSlot();
        return hoveredSlotWidget != null ? hoveredSlotWidget.slot() : null;
        */
        //?}
    }

    private AbstractContainerScreenMixin_HooksAndMisc() {
        super(Component.empty());
        throw new RuntimeException("Mixin constructor called");
    }

    @Override
    public boolean dontdropit_canDrop() {
        Slot slot = hoveredSlot();
        if (minecraft == null || minecraft.player == null || slot == null)
            return false;
        if (IgnoredSlots.isSlotIgnored(slot))
            return false;
        return slot.mayPickup(minecraft.player);
    }

    @Override
    public void dontdropit_drop(boolean entireStack) {
        //? if <26.4
        Slot slot = hoveredSlot();
        //? if >=26.4
        /*SlotWidget slot = getHoveredSlot();*/
        if (slot == null || dontdropit_getSelectedStack().isEmpty())
            return;
        slotClicked(slot,
                //? if <26.4
                slot.index,
                //? if >=26.4
                /*slot.slot().index,*/
                entireStack ? 1 : 0, ClickType.THROW);
    }

    @Override
    public ItemStack dontdropit_getSelectedStack() {
        Slot slot = hoveredSlot();
        return slot == null ? ItemStack.EMPTY : slot.getItem();
    }

    @Inject(method = "checkHotbarKeyPressed", at = @At("HEAD"), cancellable = true)
    private void checkFavouriteToggle(CallbackInfoReturnable<Boolean> cir) {
        Slot slot = hoveredSlot();
        if (menu.getCarried().isEmpty() && slot != null && slot.hasItem() && ModKeyMappings.isDown(ModKeyMappings.keyToggleFavourite)) {
            ModConfig.get().toggleFavouriteItem(BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString());
            ModConfig.save();
            cir.setReturnValue(true);
        }
    }

    @Redirect(method = "keyPressed",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;matches(Lnet/minecraft/client/input/KeyEvent;)Z",
                       ordinal = 2))
    public boolean disableDropKey(KeyMapping keyBinding, KeyEvent input) {
        Slot slot = hoveredSlot();
        if (slot == null || IgnoredSlots.isSlotIgnored(slot))
            return keyBinding.matches(input);
        ItemStack stack = dontdropit_getSelectedStack();
        if (ModConfig.get().dropDelay.mode.isEnabled(stack))
            return false;
        return dontdropit_canDrop()
                && FavouredChecker.canDropStack(dontdropit_getSelectedStack())
                && keyBinding.matches(input);
    }

    @Redirect(method = "keyPressed",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;hasControlDown()Z"))
    public boolean useDropStackKey(KeyEvent input) {
        return ModKeyMappings.isDown(keyDropStack);
    }

    //? if <26.4 {
    @Inject(method = "renderSlot",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
                     shift = At.Shift.AFTER))
    public void drawSlotProgressOverlay(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (IgnoredSlots.isSlotIgnored(slot)) return;
        DropDelayRenderer.renderOverlay(graphics, slot.getItem(), minecraft.getDeltaTracker(), slot.x, slot.y);
    }
    //?} else {
    /*
    @Inject(method = "extractSlots", at = @At(value = "TAIL"))
    public void drawSlotProgressOverlay(GuiGraphics graphics, CallbackInfo ci) {
        for (SlotGroup group : this.slotGroups) {
            for (SlotWidget slotWidget : group.children()) {
                Slot slot = slotWidget.slot();
                if (IgnoredSlots.isSlotIgnored(slot)) continue;
                DropDelayRenderer.renderOverlay(graphics, slot.getItem(), minecraft.getDeltaTracker(), slot.x + leftPos, slot.y + topPos);
            }
        }
    }
    */
    //?}
}
