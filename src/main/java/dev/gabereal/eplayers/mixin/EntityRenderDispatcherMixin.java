package dev.gabereal.eplayers.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.gabereal.eplayers.client.GhostVisibility;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isInvisible()Z")
    )
    private boolean eliminateplayers$noGhostShadow(boolean original, Entity entity) {
        return original || GhostVisibility.isEliminated(entity);
    }
}
