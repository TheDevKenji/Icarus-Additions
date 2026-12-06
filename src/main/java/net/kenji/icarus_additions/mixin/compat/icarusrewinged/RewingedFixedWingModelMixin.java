package net.kenji.icarus_additions.mixin.compat.icarusrewinged;

import dev.cammiescorner.icarus.client.models.WingEntityModel;
import net.kenji.icarus_additions.client.WingFlexAnimator;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@SuppressWarnings({"rawtypes", "unchecked"})
@Mixin(targets = "com.r3x.icarusrewinged.client.models.FixedWingEntityModel", remap = false)
public class RewingedFixedWingModelMixin {

    @Unique
    private boolean icarusWingFlex$inSetup = false;

    @Inject(method = {
            "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
    }, at = @At("HEAD"), cancellable = true)
    private void icarusWingFlex$setup(LivingEntity entity, float limbAngle, float limbDistance, float ageInTicks,
                                      float headYaw, float headPitch, CallbackInfo ci) {
        if (this.icarusWingFlex$inSetup) return;

        ci.cancel();
        WingEntityModel model = (WingEntityModel) (Object) this;
        this.icarusWingFlex$inSetup = true;
        try {
            WingFlexAnimator.beforeSetup(model);
            ((EntityModel) model).setupAnim(entity, limbAngle, limbDistance, ageInTicks, headYaw, headPitch);
            WingFlexAnimator.afterSetup(model, entity, ageInTicks);
        } finally {
            this.icarusWingFlex$inSetup = false;
        }
    }
}