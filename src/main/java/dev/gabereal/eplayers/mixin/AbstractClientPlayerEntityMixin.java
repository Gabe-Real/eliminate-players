package dev.gabereal.eplayers.mixin;

import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {
    @Unique private static final Identifier GHOST_SKIN_WIDE = Identifier.of("eliminateplayers", "entity/removed_wide.png");
    @Unique private static final Identifier GHOST_SKIN_SLIM = Identifier.of("eliminateplayers", "entity/removed.png");

    // getSkinTexture() was replaced by getSkinTextures() in 1.20.2.
    // The slim/wide model now comes from the SkinTextures record itself.
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void eliminateplayers$useGhostSkin(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (!EliminatePlayers.bannedUuids.contains(self.getUuid())) return;

        SkinTextures original = cir.getReturnValue();
        SkinTextures.Model model = original != null ? original.model() : SkinTextures.Model.WIDE;
        Identifier ghost = model == SkinTextures.Model.SLIM ? GHOST_SKIN_SLIM : GHOST_SKIN_WIDE;

        // No cape or elytra texture, so the ghost stays a ghost.
        cir.setReturnValue(new SkinTextures(ghost, null, null, null, model, false));
    }
}
