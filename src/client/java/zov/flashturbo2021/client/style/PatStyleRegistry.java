package zov.flashturbo2021.client.style;

import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class PatStyleRegistry {
	private static final Map<String, PatStyle> STYLES = new LinkedHashMap<>();

	static {
		register(new PatStyle(
			"default",
			"Default",
			null,
			null,
			5,
			240,
			1.0f,
			1.0f,
			0.0f,
			0.0f,
			0.0f
		));
		register(new PatStyle(
			"meow_meow",
			"Meow-Meow",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/meow_meow.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.meow_meow"),
			4,
			500,
			1.0f,
			1.0f,
			0.0f,
			-0.5f,
			0.0f
		));
		register(new PatStyle(
			"murmur",
			"Murmur",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/murmur.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.murmur"),
			4,
			500,
			1.0f,
			1.0f,
			0.0f,
			-0.5f,
			0.0f
		));
		register(new PatStyle(
			"metal_pipe",
			"Metal Pipe",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/metal_pipe.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.metal_pipe"),
			5,
			410,
			5.0f,
			5.0f,
			-1.0f,
			-0.8f,
			0.0f
		));
		register(new PatStyle(
			"tickle_me_v1_6",
			"Tickle Me (v1.6)",
			null,
			Identifier.fromNamespaceAndPath("online-patpat", "style.tickle_me_v1_6"),
			5,
			380,
			-0.25f,
			-0.25f,
			0f,
			0.25f,
			-0.3f
		));
		register(new PatStyle(
			"piston_animation",
			"Piston Animation",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/piston_animation.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.piston_animation"),
			5,
			300,
			1.4f,
			1.4f,
			0f,
			-0.2f,
			0f
		));
		register(new PatStyle(
			"blahaj_no_dave",
			"Blahaj no Dave",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/blahaj_no_dave.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.blahaj_no_dave"),
			5,
			500,
			2.0f,
			2.0f,
			-0.5f,
			-0.3f,
			0.0f
		));
		register(new PatStyle(
			"pyatochka_patpat",
			"Pyatochka.patpat",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/pyatochka_patpat.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.pyatochka_patpat"),
			3,
			250,
			2f,
			2f,
			-0.6f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"pointed_dripstone",
			"Pointed Dripstone",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/pointed_dripstone.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.pointed_dripstone"),
			13,
			380,
			2f,
			2f,
			0f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"bonk_bonk_animation",
			"Bonk Bonk Animation",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/bonk_bonk_animation.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.bonk_bonk_animation"),
			6,
			250,
			2f,
			2f,
			-0.6f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"nuke-patpat",
			"Nuke-PatPat",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/nuke-patpat.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.nuke-patpat"),
			6,
			1550,
			2f,
			2f,
			-0.6f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"hide_hand_1_0_0",
			"Hide Hand_1.0.0",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/hide_hand_1_0_0.png"),
			null,
			1,
			240,
			1.0f,
			1.0f,
			0.0f,
			0.0f,
			0.0f
		));
		register(new PatStyle(
			"maceanimation",
			"MaceAnimation",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/maceanimation.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.maceanimation"),
			6,
			250,
			2f,
			2f,
			-0.6f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"pizza",
			"Pizza",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/pizza.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.pizza"),
			6,
			600,
			1.4f,
			1.4f,
			0f,
			-0.5f,
			0f
		));
		register(new PatStyle(
			"explosion_animation",
			"Explosion Animation",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/explosion_animation.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.explosion_animation"),
			17,
			600,
			1.4f,
			1.4f,
			0f,
			0f,
			0f
		));
		register(new PatStyle(
			"patpat_loomian_ecstatic_v1_11",
			"patpat_loomian_ecstatic.v1.11",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/patpat_loomian_ecstatic_v1_11.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.patpat_loomian_ecstatic_v1_11"),
			5,
			300,
			1f,
			1f,
			0f,
			0f,
			0f
		));
		register(new PatStyle(
			"stop_i_not_pleased",
			"stop_i_not_pleased",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/stop_i_not_pleased.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.stop_i_not_pleased"),
			13,
			380,
			2f,
			2f,
			0f,
			-0.3f,
			0f
		));
		register(new PatStyle(
			"tyap_tyap",
			"Тяп-тяп",
			Identifier.fromNamespaceAndPath("online-patpat", "textures/gui/styles/tyap_tyap.png"),
			Identifier.fromNamespaceAndPath("online-patpat", "style.tyap_tyap"),
			20, 600,
			1.55f, 1.55f,
			0f, -0.1f, 0f
		));
	}

	public static void register(PatStyle style) {
		STYLES.put(style.id(), style);
	}

	public static PatStyle getStyle(String id) {
		return STYLES.get(id);
	}

	public static Collection<PatStyle> getStyles() {
		return STYLES.values();
	}
}
