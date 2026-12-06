package net.kenji.icarus_additions.mixin;

import dev.cammiescorner.icarus.client.models.WingEntityModel;
import net.kenji.icarus_additions.client.WingFlexAnimator;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings({"rawtypes", "unchecked"})
@Mixin(value = WingEntityModel.class, remap = false)
public class WingEntityModelMixin<T extends LivingEntity> {

    @Unique
    private boolean icarusWingFlex$inSetup = false;

    // "setupAnim" = dev name, "m_6973_" = SRG name in production (Icarus overrides a vanilla method)
    @Inject(method = {
            "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
    }, at = @At("HEAD"), cancellable = true, require = 1)
    private void icarusWingFlex$setup(T entity, float limbAngle, float limbDistance, float ageInTicks,
                                      float headYaw, float headPitch, CallbackInfo ci) {
        // Re-entrant call (from the subclass's super.setupAnim, or our own call below): run the original
        if (this.icarusWingFlex$inSetup) return;

        ci.cancel();
        WingEntityModel model = (WingEntityModel) (Object) this;
        this.icarusWingFlex$inSetup = true;
        try {
            WingFlexAnimator.beforeSetup(model);
            // Virtual call -> subclass setupAnim -> super (guarded, runs normally) -> subclass posing
            ((EntityModel) model).setupAnim(entity, limbAngle, limbDistance, ageInTicks, headYaw, headPitch);
            WingFlexAnimator.afterSetup(model, entity, ageInTicks);
        } finally {
            this.icarusWingFlex$inSetup = false;
        }
    }
}