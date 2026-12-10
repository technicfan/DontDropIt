package adudecalledleo.dontdropit.mixin.abstractcontainerscreen;

import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
//? if >=26.4 {
/*
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.inventory.SlotWidget;
*/
//?}
import net.minecraft.world.item.ItemStack;
import adudecalledleo.dontdropit.ModKeyMappings;
import adudecalledleo.dontdropit.config.DropBehaviorOverride;
import adudecalledleo.dontdropit.config.FavouredChecker;
import adudecalledleo.dontdropit.config.ModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import static adudecalledleo.dontdropit.ModKeyMappings.keyForceDrop;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin_InterceptMouse<T extends AbstractContainerMenu> extends Screen {
    @Shadow @Final protected T menu;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow private int imageWidth, imageHeight;

    @Shadow protected abstract void slotClicked(
            //? if <26.4 {
            Slot slot,
            //?} else {
            /*SlotWidget slotWidget,*/
            //?}
            int invSlot, int clickData, ClickType actionType);
    @Shadow protected abstract boolean hasClickedOutside(double mouseX, double mouseY/*? if <26.4 {*/, int left, int top/*?}*/);

    //? if <=26.2 {
    private static final String SLOT_CLICKED = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V";
    //?} else if 26.3 {
    /*private static final String SLOT_CLICKED = "slotClicked(Lnet/minecraft/world/inventory/Slot;ILnet/minecraft/client/input/MouseButtonEvent;Lnet/minecraft/world/inventory/ClickType;)V";*/
    //?} else {
    /*private static final String SLOT_CLICKED = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;ILnet/minecraft/client/input/MouseButtonEvent;Lnet/minecraft/world/inventory/ClickType;)V";*/
    //?}

    private AbstractContainerScreenMixin_InterceptMouse() {
        super(Component.empty());
        throw new RuntimeException("Mixin constructor called");
    }

    @Unique
    private boolean shouldAllowShiftClick(
            //? if <26.4
            Slot slot,
            //? if >=26.4
            /*SlotWidget slotWidget,*/
            int invSlot, ClickType actionType) {
        if (!ModConfig.get().favourites.disableShiftClick || actionType != ClickType.QUICK_MOVE) {
            return true;
        }
        //? if >=26.4
        /*Slot slot = slotWidget != null ? slotWidget.slot() : null;*/
        if (slot == null && invSlot >= 0) {
            slot = menu.slots.get(invSlot);
        }
        if (slot == null) {
            return true;
        }
        return !FavouredChecker.isStackFavoured(slot.getItem());
    }

    @Unique
    private void disableFavouredShiftClick(
            //? if <26.4
            Slot slot,
            //? if >=26.4
            /*SlotWidget slot,*/
            int invSlot, int clickData, ClickType actionType) {
        if (shouldAllowShiftClick(slot, invSlot, actionType)) {
            slotClicked(slot, invSlot, clickData, actionType);
        }
    }

    //? if >=26.4 {
    /*
    @Inject(method = "tryPickUpItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED, shift = At.Shift.BEFORE), cancellable = true)
    private void disableFavouredShiftClick_tryPickUp(CallbackInfo ci, @Local SlotWidget slotWidget, @Local(ordinal = 0) int slotId, @Local ContainerInput actionType) {
        if (slotWidget != null && !shouldAllowShiftClick(slotWidget, slotId, actionType)) {
            ci.cancel();
        }
    }
    */
    //?}

    //? if <26.4 {
    @Unique
    private boolean dontdropit$cancelOnMouseClick;

    @Inject(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED, ordinal = 1, shift = At.Shift.BEFORE))
    public void disableFavouredShiftClick_mouseClicked(CallbackInfoReturnable<Boolean> ci, @Local Slot slot, @Local(ordinal = 2) int slotId, @Local ClickType actionType) {
        dontdropit$cancelOnMouseClick = !shouldAllowShiftClick(slot, slotId, actionType);
    }

    @Inject(method = SLOT_CLICKED, at = @At("HEAD"), cancellable = true)
    public void cancelOnMouseClick(CallbackInfo ci) {
        if (dontdropit$cancelOnMouseClick) {
            dontdropit$cancelOnMouseClick = false;
            ci.cancel();
        }
    }
    //?}

    //? if >=26.4 {
    /*
    private boolean dontdropit$inMouseRelease = false;

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void startMouseReleased(CallbackInfoReturnable<Boolean> cir) {
        dontdropit$inMouseRelease = true;
    }

    @Inject(method = "mouseReleased", at = @At("TAIL"))
    private void endMouseReleased(CallbackInfoReturnable<Boolean> cir) {
        dontdropit$inMouseRelease = false;
    }
    */
    //?}

    //? if >=26.4
    /*@Redirect(method = "handleDoublePress",  at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED, ordinal = 1))*/
    //? if <26.4
    @Redirect(method = "mouseReleased", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED, ordinal = 0))
    public void disableFavouredShiftClick_mouseReleasedDouble(@SuppressWarnings("rawtypes") AbstractContainerScreen handledScreen,
            //? if <26.4
            Slot slot,
            //? if >=26.4
            /*SlotWidget slot,*/
            int invSlot, int clickData, ClickType actionType) {
        /*if (!dontdropit$inMouseRelease) slotClicked(slot, invSlot, clickData, actionType);*/
        disableFavouredShiftClick(slot, invSlot, clickData, actionType);
    }

    //? if >=26.4
    /*@Redirect(method = "releaseCarriedItem",  at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED))*/
    //? if <26.4
    @Redirect(method = "mouseReleased", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;" + SLOT_CLICKED, ordinal = /*? if 1.21.11 {*/9/*?} else if 26.1 {*//*6*//*?} else {*//*3*//*?}*/))
    public void oobClickDropOverride(@SuppressWarnings("rawtypes") AbstractContainerScreen handledScreen,
            //? if <26.4
            Slot slot,
            //? if >=26.4
            /*SlotWidget slot,*/
            int invSlot, int clickData, ClickType actionType) {
        if (actionType == ClickType.QUICK_MOVE) {
            disableFavouredShiftClick(slot, invSlot, clickData, actionType);
            return;
        }
        DropBehaviorOverride oobDropClickOverride = ModConfig.get().general.oobDropClickOverride;
        if (oobDropClickOverride == DropBehaviorOverride.DISABLED || invSlot != -999 || actionType != ClickType.PICKUP) {
            slotClicked(slot, invSlot, clickData, actionType);
            return;
        }
        ItemStack cursorStack = menu.getCarried();
        boolean forceDrop = ModKeyMappings.isDown(ModKeyMappings.keyForceDrop);
        boolean canDrop = true;
        switch (oobDropClickOverride) {
        case FAVOURITE_ITEMS:
            if (!FavouredChecker.isStackFavoured(cursorStack))
                break;
        case ALL_ITEMS:
            canDrop = false;
            break;
        default:
        }
        if (forceDrop || canDrop)
            slotClicked(null, -999, clickData, ClickType.PICKUP);
    }

    @Inject(method = "renderTooltip", at = @At("HEAD"))
    public void drawDropBlockTooltip(GuiGraphics graphics,
            //? if <26.4
            int mouseX, int mouseY,
            CallbackInfo ci) {
        ItemStack cursorStack = menu.getCarried();
        if (cursorStack.isEmpty() ||
                //? if <26.4
                !hasClickedOutside(mouseX, mouseY, leftPos, topPos))
                //? if >=26.4
                /*!hasClickedOutside(graphics.mouseX(), graphics.mouseY()))*/
            return;
        ArrayList<Component> tooltipTexts = new ArrayList<>();
        boolean forceDrop = ModKeyMappings.isDown(keyForceDrop);
        boolean canDrop = false;
        switch (ModConfig.get().general.oobDropClickOverride) {
        case FAVOURITE_ITEMS:
            if (FavouredChecker.isStackFavoured(cursorStack))
                break;
        case DISABLED:
            canDrop = true;
            break;
        default:
        }
        if (forceDrop || canDrop) {
            tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.allowed")
                    .withStyle(style -> style.withBold(true).withBold(true).withColor(ChatFormatting.GREEN)));
            if (!canDrop) {
                tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.allowed.unblock_hint")
                        .withStyle(style -> style.withItalic(true).withColor(ChatFormatting.GRAY)));
            }
        } else {
            tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.blocked")
                    .withStyle(style -> style.withBold(true).withColor(ChatFormatting.RED)));
            if (keyForceDrop.isUnbound()) {
                tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.unblock_hint.unbound[0]",
                        ComponentUtils.wrapInSquareBrackets(Component.translatable(keyForceDrop.getName())
                                .withStyle(style -> style.withBold(true).withColor(ChatFormatting.WHITE))))
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
                tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.unblock_hint.unbound[1]")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
            } else
                tooltipTexts.add(Component.translatable("dontdropit.tooltip.drop.unblock_hint",
                        ComponentUtils.wrapInSquareBrackets(Component.translatable(keyForceDrop.saveString())
                                .withStyle(style -> style.withBold(true).withColor(ChatFormatting.WHITE))))
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
        }
        graphics.setComponentTooltipForNextFrame(font, tooltipTexts,
                //? if <26.4
                mouseX, mouseY);
                //? if >=26.4
                /*graphics.mouseX(), graphics.mouseY());*/
    }
}
