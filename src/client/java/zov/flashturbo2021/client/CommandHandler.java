package zov.flashturbo2021.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

public class CommandHandler {

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			registerPatRelay(dispatcher);
		});
	}

	private static void registerPatRelay(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("patrelay")
				.then(literal("status")
						.executes(ctx -> {
							String mode = ConfigManager.getMode();
							boolean enabled = ConfigManager.isEnabled();
							if (!enabled) {
								ctx.getSource().sendFeedback(Component.literal("§eNo Pat Pat: §cDISABLED§e | Use ModMenu settings to enable"));
							} else if (ConfigManager.MODE_PACKET.equals(mode)) {
								ctx.getSource().sendFeedback(Component.literal("§eNo Pat Pat: §aPACKET MODE§e (PatPat Proximity Packets)"));
							} else if (ConfigManager.MODE_WEBSOCKET.equals(mode)) {
								ctx.getSource().sendFeedback(Component.literal("§eNo Pat Pat: §bWEBSOCKET MODE§e | Server: " + ConfigManager.getWebsocketHost() + ":" + ConfigManager.getWebsocketPort()));
							}
							if (!PatPatConfigHelper.isPatPatAvailable()) {
								ctx.getSource().sendFeedback(Component.literal("§cWARNING: PatPat mod not detected! Settings won't be applied."));
							}
							return 1;
						})
				)
				.then(literal("mode")
						.then(argument("mode", StringArgumentType.word())
								.executes(ctx -> {
									String mode = StringArgumentType.getString(ctx, "mode").toLowerCase();
									if ("packet".equals(mode)) {
										ConfigManager.setMode(ConfigManager.MODE_PACKET);
										ConfigManager.save();
										PatPatConfigHelper.applyMode(ConfigManager.MODE_PACKET);
										ctx.getSource().sendFeedback(Component.literal("§aSwitched to Packet mode"));
									} else if ("websocket".equals(mode) || "ws".equals(mode)) {
										ConfigManager.setMode(ConfigManager.MODE_WEBSOCKET);
										ConfigManager.save();
										PatPatConfigHelper.applyMode(ConfigManager.MODE_WEBSOCKET);
										ctx.getSource().sendFeedback(Component.literal("§aSwitched to WebSocket mode"));
									} else {
										ctx.getSource().sendFeedback(Component.literal("§cUnknown mode. Use 'packet' or 'websocket'"));
									}
									return 1;
								})
						)
				)
				.then(literal("host")
						.then(argument("host", StringArgumentType.string())
								.executes(ctx -> {
									String host = StringArgumentType.getString(ctx, "host");
									ConfigManager.setWebsocketHost(host);
									ConfigManager.save();
									if (ConfigManager.MODE_WEBSOCKET.equals(ConfigManager.getMode())) {
										PatPatConfigHelper.applyMode(ConfigManager.MODE_WEBSOCKET);
									}
									ctx.getSource().sendFeedback(Component.literal("§aWebSocket host set to: " + host));
									return 1;
								})
						)
				)
				.then(literal("enable")
						.executes(ctx -> {
							ConfigManager.setEnabled(true);
							ConfigManager.save();
							PatPatConfigHelper.applyMode(ConfigManager.getMode());
							ctx.getSource().sendFeedback(Component.literal("§aNo Pat Pat enabled"));
							return 1;
						})
				)
				.then(literal("disable")
						.executes(ctx -> {
							ConfigManager.setEnabled(false);
							ConfigManager.save();
							PatPatConfigHelper.applyMode(ConfigManager.getMode());
							ctx.getSource().sendFeedback(Component.literal("§cNo Pat Pat disabled"));
							return 1;
						})
				)
				.executes(ctx -> {
					ctx.getSource().sendFeedback(Component.literal("§eNo Pat Pat Commands:"));
					ctx.getSource().sendFeedback(Component.literal("§e/patrelay status - show current mode"));
					ctx.getSource().sendFeedback(Component.literal("§e/patrelay mode <packet|websocket> - switch mode"));
					ctx.getSource().sendFeedback(Component.literal("§e/patrelay host <host> - set websocket host"));
					ctx.getSource().sendFeedback(Component.literal("§e/patrelay enable/disable - enable or disable mod"));
					return 1;
				})
		);
	}
}
