package net.mastermaxi.mastermaxisvanillaplus.mixin;

import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.data.SlotTypeLoader;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(value = SlotTypeLoader.class, remap = false)
public class SlotTypeLoaderMixin {

    @Inject(method = "getUsedSlotsByRegistryItem", at = @At("RETURN"))
    private static void mastermaxisvanillaplus$addDefaultBeltSlot(LivingEntity living, CallbackInfoReturnable<Collection<SlotType>> cir) {
        SlotType belt = SlotTypeLoader.getSlotType(living.getWorld(), "belt");
        if (belt != null && cir.getReturnValue() != null) {
            cir.getReturnValue().add(belt);
        }
    }
}
