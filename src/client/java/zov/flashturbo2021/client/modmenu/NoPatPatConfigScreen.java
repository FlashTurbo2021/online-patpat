package zov.flashturbo2021.client.modmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import zov.flashturbo2021.client.ConfigManager;
import zov.flashturbo2021.client.PatPatConfigHelper;

import java.awt.Desktop;
import java.net.URI;

public class NoPatPatConfigScreen extends Screen {

	private static final Component TITLE = Component.literal("No Pat Pat Relay");
	private static final Component ENABLED_LABEL = Component.literal("Enable No-Pat-Pat");
	private static final Component PACKET_MODE = Component.literal("§aPacket");
	private static final Component WEBSOCKET_MODE = Component.literal("§bWebSocket");
	private static final Component HOST_LABEL = Component.literal("WebSocket Host:");
	private static final Component PORT_LABEL = Component.literal("WebSocket Port:");
	private static final Component ROOM_LABEL = Component.literal("Room ID (Optional, Auto-detected):");
	private static final Component APPLY = Component.literal("Apply");
	private static final Component CANCEL = Component.literal("Cancel");
	private static final Component GITHUB = Component.literal("GitHub Server");
	private static final Component DIRTY_WARN = Component.literal("§eYou have unsaved changes! Apply or Cancel?");
	private static final String GITHUB_URL = "https://github.com/FlashTurbo2021/online-patpat-relay";

	private final Screen parent;
	private boolean dirty = false;
	private String pendingMode;
	private boolean pendingEnabled;
	private String pendingHost;
	private int pendingPort;
	private String pendingRoom;
	private boolean applied = false;

	private Checkbox enabledCheckbox;
	private Button modeButton;
	private EditBox hostEdit;
	private EditBox portEdit;
	private EditBox roomEdit;
	private Button applyButton;
	private Button githubButton;
	private Button cancelButton;

	public NoPatPatConfigScreen(Screen parent) {
		super(TITLE);
		this.parent = parent;
		this.pendingMode = ConfigManager.getMode();
		this.pendingEnabled = ConfigManager.isEnabled();
		this.pendingHost = ConfigManager.getWebsocketHost();
		this.pendingPort = ConfigManager.getWebsocketPort();
		this.pendingRoom = ConfigManager.getRoomName();
	}

	public static Screen createScreen(Screen parent) {
		return new NoPatPatConfigScreen(parent);
	}

	@Override
	protected void init() {
		dirty = false;
		applied = false;

		int centerX = this.width / 2;
		int startY = 50;
		int lineHeight = 34;

		// Enable checkbox
		enabledCheckbox = Checkbox.builder(ENABLED_LABEL, this.font)
				.pos(centerX - 100, startY)
				.selected(pendingEnabled)
				.onValueChange((checkbox, value) -> {
					pendingEnabled = value;
					markDirty();
				})
				.build();
		this.addRenderableWidget(enabledCheckbox);

		// Mode button
		modeButton = Button.builder(getModeComponent(), btn -> {
			if (ConfigManager.MODE_PACKET.equals(pendingMode)) {
				pendingMode = ConfigManager.MODE_WEBSOCKET;
			} else {
				pendingMode = ConfigManager.MODE_PACKET;
			}
			btn.setMessage(getModeComponent());
			updateFieldsVisibility();
			markDirty();
		}).bounds(centerX - 100, startY + lineHeight, 200, 20)
				.tooltip(Tooltip.create(Component.literal("Packet = Proximity Packets via PatPat\nWebSocket = External relay server")))
				.build();
		this.addRenderableWidget(modeButton);

		// Host edit
		hostEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 2 + 10, 200, 20, Component.literal("Host"));
		hostEdit.setValue(pendingHost);
		hostEdit.setResponder(v -> {
			pendingHost = v;
			markDirty();
		});
		this.addRenderableWidget(hostEdit);

		// Port edit
		portEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 3 + 10, 200, 20, Component.literal("Port"));
		portEdit.setValue(String.valueOf(pendingPort));
		portEdit.setResponder(v -> {
			try {
				pendingPort = Integer.parseInt(v.trim());
			} catch (NumberFormatException e) {
				pendingPort = 8080;
			}
			markDirty();
		});
		this.addRenderableWidget(portEdit);

		// Room edit
		roomEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 4 + 10, 200, 20, Component.literal("Room ID"));
		roomEdit.setValue(pendingRoom);
		roomEdit.setResponder(v -> {
			pendingRoom = v;
			markDirty();
		});
		this.addRenderableWidget(roomEdit);

		// GitHub button
		githubButton = Button.builder(GITHUB, btn -> {
			try {
				if (Desktop.isDesktopSupported()) {
					Desktop.getDesktop().browse(new URI(GITHUB_URL));
				}
			} catch (Exception ignored) {}
		}).bounds(centerX - 100, startY + lineHeight * 5 + 10, 200, 20)
				.tooltip(Tooltip.create(Component.literal("Download the relay server from GitHub")))
				.build();
		this.addRenderableWidget(githubButton);

		// Apply button
		applyButton = Button.builder(APPLY, btn -> {
			applyChanges();
		}).bounds(centerX - 100, this.height - 40, 95, 20)
				.tooltip(Tooltip.create(Component.literal("Save and apply settings")))
				.build();
		this.addRenderableWidget(applyButton);

		// Cancel button
		cancelButton = Button.builder(CANCEL, btn -> {
			goBack();
		}).bounds(centerX + 5, this.height - 40, 95, 20)
				.tooltip(Tooltip.create(Component.literal("Discard changes")))
				.build();
		this.addRenderableWidget(cancelButton);

		updateFieldsVisibility();
	}

	private Component getModeComponent() {
		return Component.literal("Mode: ").append(
			ConfigManager.MODE_PACKET.equals(pendingMode) ? PACKET_MODE : WEBSOCKET_MODE
		);
	}

	private void updateFieldsVisibility() {
		boolean isWebSocket = ConfigManager.MODE_WEBSOCKET.equals(pendingMode);
		hostEdit.setVisible(isWebSocket);
		hostEdit.setEditable(isWebSocket);
		portEdit.setVisible(isWebSocket);
		portEdit.setEditable(isWebSocket);
		roomEdit.setVisible(isWebSocket);
		roomEdit.setEditable(isWebSocket);
		// githubButton position is adjusted in render, no need to move it here
	}

	private void markDirty() {
		dirty = true;
	}

	private void applyChanges() {
		ConfigManager.setEnabled(pendingEnabled);
		ConfigManager.setMode(pendingMode);
		ConfigManager.setWebsocketHost(pendingHost);
		ConfigManager.setWebsocketPort(pendingPort);
		ConfigManager.setRoomName(pendingRoom);
		if (ConfigManager.MODE_WEBSOCKET.equals(pendingMode)) {
			java.util.List<String> urls = new java.util.ArrayList<>();
			urls.add("ws://" + pendingHost + ":" + pendingPort);
			ConfigManager.setRelayUrls(urls);
		}
		ConfigManager.save();
		PatPatConfigHelper.applyMode(pendingMode);
		applied = true;
		dirty = false;
		minecraft.setScreen(parent);
	}

	private void goBack() {
		if (dirty && !applied) {
			minecraft.setScreen(new ConfirmScreen(
				result -> {
					if (result) {
						applyChanges();
					} else {
						minecraft.setScreen(parent);
					}
				},
				DIRTY_WARN,
				Component.literal("You have unsaved changes. Apply them?"),
				Component.literal("Apply"),
				Component.literal("Discard")
			));
		} else {
			minecraft.setScreen(parent);
		}
	}

	@Override
	public void onClose() {
		goBack();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
		if (ConfigManager.MODE_WEBSOCKET.equals(pendingMode)) {
			int startY = 50;
			int lineHeight = 34;
			int centerX = this.width / 2;
			graphics.drawString(this.font, HOST_LABEL, centerX - 100, startY + lineHeight * 2, 0xAAAAAA, false);
			graphics.drawString(this.font, PORT_LABEL, centerX - 100, startY + lineHeight * 3, 0xAAAAAA, false);
			graphics.drawString(this.font, ROOM_LABEL, centerX - 100, startY + lineHeight * 4, 0xAAAAAA, false);
		}
		if (dirty) {
			graphics.drawCenteredString(this.font, Component.literal("§e* Unsaved changes"), this.width / 2, this.height - 60, 0xFFFF55);
		}
	}
}
