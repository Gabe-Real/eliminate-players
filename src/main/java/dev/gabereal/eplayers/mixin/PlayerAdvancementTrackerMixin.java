package dev.gabereal.eplayers.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.advancement.AdvancementDisplay;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(PlayerAdvancementTracker.class)
public class PlayerAdvancementTrackerMixin {
    @Shadow
    private ServerPlayerEntity owner;

    // Since 1.20.2 the chat announcement lives inside a lambda:
    //   advancement.value().display().ifPresent(display -> { if (display.shouldAnnounceToChat() ...) broadcast(...) });
    // so we skip the whole ifPresent call for eliminated players instead of targeting shouldAnnounceToChat().
    @WrapWithCondition(
            method = "grantCriterion",
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V")
    )
    private boolean eplayers$maybeActuallyDontAnnounce(Optional<AdvancementDisplay> display, Consumer<AdvancementDisplay> action) {
        return !EliminatePlayers.bannedUuids.contains(this.owner.getUuid());
    }
}
