package dev.gabereal.eplayers.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(EntityArgumentType.class)
public class EntityArgumentTypeMixin {
    @ModifyReturnValue(method = "getPlayers", at = @At("RETURN"))
    private static Collection<ServerPlayerEntity> eplayers$dontGetAllPlayersArgType(Collection<ServerPlayerEntity> original) {
        // Copy first: the original collection can be immutable, and removeIf would crash on it.
        List<ServerPlayerEntity> filtered = new ArrayList<>(original);
        filtered.removeIf(player -> EliminatePlayers.bannedUuids.contains(player.getUuid()));
        return filtered;
    }
}