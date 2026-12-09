package zov.flashturbo2021.client.style;

import net.minecraft.resources.Identifier;

public record PatStyle(
	String id,
	String name,
	Identifier texture,
	Identifier soundId,
	int frames,
	int duration,
	float scaleX,
	float scaleY,
	float offsetX,
	float offsetY,
	float offsetZ
) {}
