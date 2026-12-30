package fr.idarkay.morefeatures.mixin;

import fr.idarkay.morefeatures.FeaturesClient;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Implementation of various Item operations in the inventory
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {
    @Shadow
    protected abstract boolean checkHotbarKeyPressed(KeyEvent keyInput);

    @Shadow
    protected abstract void slotClicked(SlotWidget slot, int invSlot, int clickData, ContainerInput actionType);

    @Shadow
    @Final
    protected T menu;

    @Shadow
    @Nullable
    protected abstract SlotWidget getHoveredSlot();

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    /**
     * @author  Idarkay
     * @reason  Implementing simple itemscrolling functionalities.
     */
    @Overwrite
    public boolean keyPressed(@NonNull KeyEvent keyInput) {
        if (super.keyPressed(keyInput)) {
            return true;
        } else if (keyInput.input() != 256 && !this.minecraft.options.keyInventory.matches(keyInput)) {
            this.checkHotbarKeyPressed(keyInput);
            SlotWidget hoveredSlot = this.getHoveredSlot();
            if (hoveredSlot != null && hoveredSlot.slot().hasItem()) {
                if (this.minecraft.options.keyPickItem.matches(keyInput)) {
                    this.slotClicked(hoveredSlot, hoveredSlot.slot().index, 0, ContainerInput.CLONE);
                } else if (this.minecraft.options.keyDrop.matches(keyInput)) {
                    boolean control = keyInput.hasControlDownWithQuirk();
                    if (keyInput.hasShiftDown() && control) {
                        Item focusedType = hoveredSlot.slot().getItem().getItem();
                        if (!focusedType.equals(Items.AIR)) {
                            for (Slot slot : menu.slots) {
                                if (slot.getItem().getItem().equals(focusedType)) {
                                    SlotWidget slotWidget = this.getSlotWidget(slot);
                                    if (slotWidget != null) {
                                        this.slotClicked(slotWidget, slot.index, 1, ContainerInput.THROW);
                                    }
                                }
                            }
                        }
                    } else
                        this.slotClicked(hoveredSlot, hoveredSlot.slot().index, control ? 1 : 0, ContainerInput.THROW);
                }
            }
            return true;
        } else {
            this.minecraft.player.closeContainer();
            return true;
        }
    }

    @Inject(method = "mouseDragged", at = @At("TAIL"))
    public void mouseDragged(MouseButtonEvent click, double offsetX, double offsetY, CallbackInfoReturnable<Boolean> cir) {
        if ((click.button() == 0 || click.button() == 1) && click.hasShiftDown()
                && this.minecraft.player.containerMenu.getCarried().isEmpty()) {
            SlotWidget slot = this.getHoveredSlot();
            if (slot != null && !slot.slot().getItem().isEmpty()) {
                this.slotClicked(slot, slot.slot().index, click.button(), ContainerInput.QUICK_MOVE);
            }
        }
    }

    private SlotWidget getSlotWidget(Slot slot) {
        for (GuiEventListener child : this.children()) {
            if (child instanceof SlotWidget slotWidget && slotWidget.slot() == slot) {
                return slotWidget;
            }
        }
        return null;
    }
}
