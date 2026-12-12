package dev.gabereal.eplayers.mixin;

import dev.gabereal.eplayers.client.GhostVisibility;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {
    // Same rule as the body, so the nametag never floats on its own.
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void eliminateplayers$possiblyHideNameTag(T entity, CallbackInfoReturnable<Boolean> cir) {
        if (GhostVisibility.shouldHide(entity, 1.0f)) {
            cir.setReturnValue(false);
        }
    }
}
