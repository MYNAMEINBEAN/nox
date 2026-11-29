package dev.noxclient.mixin;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Generic chat bus feed; no first-party chat automation remains. */
@Mixin(ChatComponent.class)
public abstract class ChatMixin {
    @Inject(method = "addServerSystemMessage", at = @At("HEAD"))
    private void nox$systemMsg(Component msg, CallbackInfo ci) {
        try { dev.noxclient.util.ChatBus.feed(msg.getString()); } catch (Throwable ignored) {}
    }
}
