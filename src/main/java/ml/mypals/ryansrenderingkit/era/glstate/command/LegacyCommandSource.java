package ml.mypals.ryansrenderingkit.era.glstate.command;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class LegacyCommandSource {
    public void sendFeedback(Component message) {
        Minecraft.getInstance().gui.getChat().addMessage(message);
    }

    public void sendError(Component message) {
        Minecraft.getInstance().gui.getChat().addMessage(message.copy().withStyle(ChatFormatting.RED));
    }
}
