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
	private String pendingStyle;
	private boolean applied = false;
	private long previewStarted = System.nanoTime();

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
		this.pendingStyle = ConfigManager.getPatStyle();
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

		// Style button
		Button styleButton = Button.builder(getStyleComponent(), btn -> {
			java.util.List<zov.flashturbo2021.client.style.PatStyle> styles = new java.util.ArrayList<>(zov.flashturbo2021.client.style.PatStyleRegistry.getStyles());
			int currentIndex = -1;
			for (int i = 0; i < styles.size(); i++) {
				if (styles.get(i).id().equals(pendingStyle)) {
					currentIndex = i;
					break;
				}
			}
			int nextIndex = (currentIndex + 1) % styles.size();
			pendingStyle = styles.get(nextIndex).id();
			previewStarted = System.nanoTime();
			btn.setMessage(getStyleComponent());
			markDirty();
		}).bounds(centerX - 100, startY + lineHeight * 2, 200, 20)
				.tooltip(Tooltip.create(Component.literal("Select the PatPat style/animation you want to use")))
				.build();
		this.addRenderableWidget(styleButton);

		// Host edit (shift down)
		hostEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 3 + 10, 200, 20, Component.literal("Host"));
		hostEdit.setValue(pendingHost);
		hostEdit.setResponder(v -> {
			pendingHost = v;
			markDirty();
		});
		this.addRenderableWidget(hostEdit);

		// Port edit
		portEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 4 + 10, 200, 20, Component.literal("Port"));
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
		roomEdit = new EditBox(this.font, centerX - 100, startY + lineHeight * 5 + 10, 200, 20, Component.literal("Room ID"));
		roomEdit.setValue(pendingRoom);
		roomEdit.setResponder(v -> {
			pendingRoom = v;
			markDirty();
		});
		this.addRenderableWidget(roomEdit);

		// GitHub button
		githubButton = Button.builder(GITHUB, btn -> {
			try {
				net.minecraft.util.Util.getPlatform().openUri(new URI(GITHUB_URL));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}).bounds(centerX - 100, startY + lineHeight * 6 + 10, 200, 20)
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

	private Component getStyleComponent() {
		zov.flashturbo2021.client.style.PatStyle style = zov.flashturbo2021.client.style.PatStyleRegistry.getStyle(pendingStyle);
		return Component.literal("Style: §e" + style.name());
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
		ConfigManager.setPatStyle(pendingStyle);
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

    private void renderStylePreview(GuiGraphics graphics) {
        var style = zov.flashturbo2021.client.style.PatStyleRegistry.getStyle(pendingStyle);
        var animation = "default".equals(style.id())
                ? net.lopymine.patpat.client.config.resourcepack.CustomAnimationSettingsConfig.DEFAULT_PATPAT_ANIMATION
                : zov.flashturbo2021.client.style.StyleAnimationCache.get(style);
        int frames = Math.max(1, animation.getFrameConfig().totalFrames());
        int textureWidth = animation.getTextureWidth();
        int textureHeight = animation.getTextureHeight();
        if (textureWidth < frames || textureHeight <= 0) return;
        int frameWidth = textureWidth / frames;
        long elapsed = (System.nanoTime() - previewStarted) / 1_000_000L;
        int duration = Math.max(1, animation.getDuration());
        int frame = (int) ((elapsed % duration) * frames / duration);
        int size = Math.max(16, Math.min(48, this.width / 2 - 112));
        float scale = Math.min((float) size / frameWidth, (float) size / textureHeight);
        int drawWidth = Math.max(1, Math.round(frameWidth * scale));
        int drawHeight = Math.max(1, Math.round(textureHeight * scale));
        int x = this.width / 2 + 108;
        int y = 108;
        graphics.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0x88000000);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, animation.getTexture(),
                x + (size - drawWidth) / 2, y + (size - drawHeight) / 2,
                (float) (frame * frameWidth), 0.0F, drawWidth, drawHeight,
                frameWidth, textureHeight, textureWidth, textureHeight);
    }

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
		if (ConfigManager.MODE_WEBSOCKET.equals(pendingMode)) {
			int startY = 50;
			int lineHeight = 34;
			int centerX = this.width / 2;
			graphics.drawString(this.font, HOST_LABEL, centerX - 100, startY + lineHeight * 3, 0xAAAAAA, false);
			graphics.drawString(this.font, PORT_LABEL, centerX - 100, startY + lineHeight * 4, 0xAAAAAA, false);
			graphics.drawString(this.font, ROOM_LABEL, centerX - 100, startY + lineHeight * 5, 0xAAAAAA, false);
		}
		renderStylePreview(graphics);
		if (dirty) {
			graphics.drawCenteredString(this.font, Component.literal("§e* Unsaved changes"), this.width / 2, this.height - 60, 0xFFFF55);
		}
	}
}
