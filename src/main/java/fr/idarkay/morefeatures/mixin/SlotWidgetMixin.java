package fr.idarkay.morefeatures.mixin;

import fr.idarkay.morefeatures.FeaturesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
    @Shadow
    public abstract Slot slot();

    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void extractWidgetRenderState(GuiGraphicsExtractor context, CallbackInfo ci) {
        final ItemStack cursor = Minecraft.getInstance().player.containerMenu.getCarried();
        final ItemStack slotItem = this.slot().getItem();
        if (FeaturesClient.options().lightSameItem
                && !slotItem.isEmpty()
                && !cursor.isEmpty()
                && slotItem.getItem().equals(cursor.getItem())) {
            context.fill(((SlotWidget) (Object) this).getX(), ((SlotWidget) (Object) this).getY(),
                    ((SlotWidget) (Object) this).getX() + 16, ((SlotWidget) (Object) this).getY() + 16,
                    FeaturesClient.options().getLightSameItemColor());
        }
    }
}
