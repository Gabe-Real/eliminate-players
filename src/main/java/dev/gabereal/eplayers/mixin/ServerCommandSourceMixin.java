package dev.gabereal.eplayers.mixin;

import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(ServerCommandSource.class)
public class ServerCommandSourceMixin {
    @Shadow @Final private MinecraftServer server;

    @ModifyReturnValue(method = "getPlayerNames", at = @At("RETURN"))
    private Collection<String> eplayers$dontGetAllPlayersArgType(Collection<String> original) {
        List<String> list = Lists.newArrayList();
        for(ServerPlayerEntity playerListEntry : this.server.getPlayerManager().getPlayerList()) {
            if(EliminatePlayers.bannedUuids.contains(playerListEntry.getUuid()))
                list.add(playerListEntry.getGameProfile().getName());
        }
        List<String> filtered = new ArrayList<>(original);
        filtered.removeAll(list);
        return filtered;
    }
}