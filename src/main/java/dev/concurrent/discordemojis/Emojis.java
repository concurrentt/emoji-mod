package dev.concurrent.discordemojis;

import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Emojis {
	public static final Map<String, String> BY_NAME = load();
	public static final List<String> SUGGESTIONS = BY_NAME.keySet().stream().sorted().map(n -> ":" + n + ":").toList();
	private static final Pattern CODE = Pattern.compile(":([a-zA-Z0-9_+-]+):");

	private Emojis() {
	}

	private static Map<String, String> load() {
		try (Reader r = new InputStreamReader(Emojis.class.getResourceAsStream("/assets/discordemojis/emojis.json"), StandardCharsets.UTF_8)) {
			Map<String, String> map = new HashMap<>();
			JsonParser.parseReader(r).getAsJsonObject().entrySet().forEach(e -> map.put(e.getKey(), e.getValue().getAsString()));
			return map;
		} catch (Exception e) {
			throw new IllegalStateException("Failed to load emojis", e);
		}
	}

	public static boolean isNameChar(int c) {
		return Character.isLetterOrDigit(c) || c == '_' || c == '+' || c == '-';
	}

	public static Component apply(Component message) {
		MutableComponent out = Component.empty();
		boolean[] changed = {false};
		message.visit((style, text) -> {
			Matcher m = CODE.matcher(text);
			int last = 0;
			int from = 0;
			while (from < text.length() && m.find(from)) {
				String emoji = BY_NAME.get(m.group(1).toLowerCase());
				if (emoji == null) {
					from = m.end() - 1;
					continue;
				}
				if (m.start() > last) {
					out.append(Component.literal(text.substring(last, m.start())).withStyle(style));
				}
				out.append(Component.literal(emoji).withStyle(style.withColor(ChatFormatting.WHITE).withBold(false)));
				last = from = m.end();
				changed[0] = true;
			}
			if (last < text.length()) {
				out.append(Component.literal(text.substring(last)).withStyle(style));
			}
			return Optional.empty();
		}, Style.EMPTY);
		return changed[0] ? out : message;
	}
}
