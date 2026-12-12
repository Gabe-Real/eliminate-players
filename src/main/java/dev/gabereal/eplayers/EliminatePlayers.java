package dev.gabereal.eplayers;

import dev.gabereal.eplayers.network.ConfigCheckPayload;
import dev.gabereal.eplayers.network.ConfigResponsePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EliminatePlayers implements ModInitializer {
	public static final String MOD_ID = "eliminateplayers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final int SEND_DELAY_TICKS = 20;     // 1 second
	private static final int KICK_TIMEOUT_TICKS = 300;  // 15 seconds

	public static final ArrayList<UUID> bannedUuids = new ArrayList<>();
	// Names whose "X left the game" message is hidden. Filled from the config's hiddenLeaveNames,
	// plus the name of any eliminated player who joins (so UUIDs alone are enough).
	public static final Set<String> hiddenLeaveNames = ConcurrentHashMap.newKeySet();
	private static final Set<UUID> verifiedPlayers = new HashSet<>(); // Track verified players
	private static final Map<UUID, Integer> pendingChecks = new HashMap<>(); // UUID -> tick they joined
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("eliminateplayers.json");

	@Override
	public void onInitialize() {
		loadConfig();
		LOGGER.info("Loaded {} banned UUIDs on {}", bannedUuids.size(),
				FabricLoader.getInstance().getEnvironmentType());

		// Remember eliminated players' names when they join, so their leave message gets hidden.
		// Registered on every server (dedicated and singleplayer), unlike the config check below.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			if (bannedUuids.contains(player.getUuid())) {
				hiddenLeaveNames.add(player.getGameProfile().getName().toLowerCase(Locale.ROOT));
			}
		});

		// Payload types must be registered on both sides.
		PayloadTypeRegistry.playS2C().register(ConfigCheckPayload.ID, ConfigCheckPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ConfigResponsePayload.ID, ConfigResponsePayload.CODEC);

		if (FabricLoader.getInstance().getEnvironmentType().name().equals("SERVER")) {
			setupServerHandlers();
		}
	}

	private void setupServerHandlers() {
		// When a player joins, remember the tick they joined on. The tick handler below
		// sends the config check after 1 second and kicks after 15 more seconds without a reply.
		// (The old version used Thread.sleep on the server thread, which froze the whole server.)
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			LOGGER.info("Player joined, will check config in 1 second: {}", player.getName().getString());
			pendingChecks.put(player.getUuid(), server.getTicks());
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (pendingChecks.isEmpty()) return;

			Iterator<Map.Entry<UUID, Integer>> it = pendingChecks.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<UUID, Integer> entry = it.next();
				ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());

				if (player == null || player.isDisconnected()) {
					it.remove();
					continue;
				}

				int ticksSinceJoin = server.getTicks() - entry.getValue();

				if (ticksSinceJoin == SEND_DELAY_TICKS) {
					LOGGER.info("Sending config check to player: {}", player.getName().getString());
					if (ServerPlayNetworking.canSend(player, ConfigCheckPayload.ID)) {
						List<String> uuids = new ArrayList<>();
						for (UUID uuid : bannedUuids) uuids.add(uuid.toString());
						ServerPlayNetworking.send(player, new ConfigCheckPayload(uuids));
					}
				} else if (ticksSinceJoin >= SEND_DELAY_TICKS + KICK_TIMEOUT_TICKS) {
					it.remove();
					if (!verifiedPlayers.contains(player.getUuid())) {
						kickPlayerWithInstructions(player, "Config mismatch between servers or mod may not be installed!");
					}
				}
			}
		});

		// Since 1.20.5 this receiver already runs on the server thread.
		ServerPlayNetworking.registerGlobalReceiver(ConfigResponsePayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			pendingChecks.remove(player.getUuid());

			if (!payload.matches()) {
				kickPlayerWithInstructions(player, "Config mismatch - banned UUIDs don't match server");
			} else {
				verifiedPlayers.add(player.getUuid());
				LOGGER.info("Player {} has correct config - allowing connection", player.getName().getString());
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			verifiedPlayers.remove(handler.getPlayer().getUuid());
			pendingChecks.remove(handler.getPlayer().getUuid());
		});
	}

	private void kickPlayerWithInstructions(ServerPlayerEntity player, String reason) {
		StringBuilder instructions = new StringBuilder();
		instructions.append("§c§lCONFIG MISMATCH§r\n\n");
		instructions.append("§eYou need to update your EliminatePlayers config!\n\n");
		instructions.append("§6Required banned UUIDs:\n");

		for (UUID uuid : bannedUuids) {
			instructions.append("§7- ").append(uuid.toString()).append("\n");
		}

		instructions.append("\n§eSteps to fix:\n");
		instructions.append("§7If you're using the minecraft launcher, follow below ↓\n");
		instructions.append("§71. Go to your .minecraft/config/ folder\n");
		instructions.append("§72. Open eliminateplayers.json\n");
		instructions.append("§73. Update the bannedUuids list to match above\n");
		instructions.append("§74. Restart your client and rejoin\n\n");
		instructions.append("§7If you're using Modrinth, go to https://github.com/Gabe-Real/eliminate-players/blob/master/Modrinth.mdx\n");
		instructions.append("§7If you're using Prism, go to https://github.com/Gabe-Real/eliminate-players/blob/master/Prism.mdx\n");
		instructions.append("§7If you want to find a uuid, go to https://mcuuid.net/\n\n");
		instructions.append("§cReason: ").append(reason);

		player.networkHandler.disconnect(Text.literal(instructions.toString()));
		LOGGER.info("Kicked player {} due to config mismatch: {}", player.getName().getString(), reason);
	}

	private void loadConfig() {
		if (!Files.exists(CONFIG_PATH)) {
			createDefaultConfig();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			Config config = GSON.fromJson(reader, Config.class);

			if (config != null && config.hiddenLeaveNames != null) {
				for (String name : config.hiddenLeaveNames) {
					if (name != null && !name.isBlank()) hiddenLeaveNames.add(name.trim().toLowerCase(Locale.ROOT));
				}
			}

			if (config != null && config.bannedUuids != null) {
				for (String uuidString : config.bannedUuids) {
					try {
						bannedUuids.add(UUID.fromString(uuidString));
					} catch (IllegalArgumentException e) {
						LOGGER.warn("Invalid UUID in config: {}", uuidString);
					}
				}
			}
		} catch (IOException e) {
			LOGGER.error("Failed to load config", e);
			createDefaultConfig();
		}
	}

	private void createDefaultConfig() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());

			Config defaultConfig = new Config();
			defaultConfig.bannedUuids = List.of("d0815131-c51a-4831-b973-f69da01e6326");
			defaultConfig.hiddenLeaveNames = List.of("Mouthpiece");

			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(defaultConfig, writer);
			}

			bannedUuids.add(UUID.fromString("d0815131-c51a-4831-b973-f69da01e6326"));
			hiddenLeaveNames.add("mouthpiece");

			LOGGER.info("Created default config at {}", CONFIG_PATH);
		} catch (IOException e) {
			LOGGER.error("Failed to create default config", e);
		}
	}

	/** True if this display name (which may include team prefixes) belongs to a hidden player. */
	public static boolean isHiddenLeaveName(String displayName) {
		String lower = displayName.toLowerCase(Locale.ROOT);
		for (String name : hiddenLeaveNames) {
			if (lower.contains(name)) return true;
		}
		return false;
	}

	public static class Config {
		public List<String> bannedUuids = new ArrayList<>();
		// Players whose leave message is hidden. Server-side only, not part of the config sync check.
		public List<String> hiddenLeaveNames = new ArrayList<>();
	}
}