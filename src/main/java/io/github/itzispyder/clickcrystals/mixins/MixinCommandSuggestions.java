package io.github.itzispyder.clickcrystals.mixins;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import io.github.itzispyder.clickcrystals.ClickCrystals;
import io.github.itzispyder.clickcrystals.client.commands.Command;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
public abstract class MixinCommandSuggestions {

    @Shadow @Nullable private SuggestionBox.Result currentParse;
    @Shadow @Nullable private CompletableFuture<Suggestions> pendingSuggestions;
    @Shadow private boolean keepSuggestions;
    @Shadow @Final private EditBox input;
    @Unique @SuppressWarnings({"unchecked", "rawtypes"})
    private static final SuggestionBox commandBox = AccessorSuggestionBox.create((CommandDispatcher) Command.DISPATCHER);
    @Shadow protected abstract void updateUsageInfo(ParseResults<? extends SuggestionContext> currentParse, Suggestions suggestions);

    @Inject(method = "updateCommandInfo", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;canRead()Z", remap = false), cancellable = true, locals = LocalCapture.CAPTURE_FAILHARD)
    public void refresh(CallbackInfo ci, String string, StringReader reader) {
        String prefix = ClickCrystals.commandPrefix.getKeyName();
        int len = prefix.length();

        if (reader.canRead(len) && reader.getString().startsWith(prefix)) {
            reader.setCursor(reader.getCursor() + len);

            if (currentParse == null) {
                currentParse = commandBox.parse(reader, Command.source());
            }

            int cursor = input.getCursorPosition();
            if (!keepSuggestions && cursor >= 1) {
                pendingSuggestions = currentParse.computeSuggestions(cursor);
                pendingSuggestions.thenAccept(suggestions -> {
                    if (pendingSuggestions.isDone()) {
                        updateUsageInfo(currentParse.parseResults(), suggestions);
                    }
                });
            }
            ci.cancel();
        }
    }
}