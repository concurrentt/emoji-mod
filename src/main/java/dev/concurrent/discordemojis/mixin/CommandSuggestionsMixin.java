package dev.concurrent.discordemojis.mixin;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.concurrent.discordemojis.Emojis;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
abstract class CommandSuggestionsMixin {
	@Shadow @Final EditBox input;
	@Shadow private CompletableFuture<Suggestions> pendingSuggestions;

	@Shadow public abstract void showSuggestions(boolean narrateFirst);

	@Inject(method = "updateCommandInfo", at = @At("TAIL"))
	private void discordemojis$suggest(CallbackInfo ci) {
		String text = input.getValue();
		int cursor = input.getCursorPosition();
		if (text.startsWith("/") || cursor < 3) {
			return;
		}
		int start = text.lastIndexOf(':', cursor - 1);
		if (start < 0) {
			return;
		}
		String word = text.substring(start + 1, cursor).toLowerCase(Locale.ROOT);
		if (word.length() < 2 || !word.chars().allMatch(Emojis::isNameChar)) {
			return;
		}
		SuggestionsBuilder builder = new SuggestionsBuilder(text.substring(0, cursor), start);
		String prefix = ":" + word;
		for (String s : Emojis.SUGGESTIONS) {
			if (s.startsWith(prefix)) {
				builder.suggest(s);
			}
		}
		pendingSuggestions = builder.buildFuture();
		showSuggestions(false);
	}
}
