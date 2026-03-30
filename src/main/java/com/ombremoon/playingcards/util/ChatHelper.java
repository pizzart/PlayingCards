package com.ombremoon.playingcards.util;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ChatHelper {

    public static void showActionBarMessage(Component message) {
        Minecraft.getInstance().getChatListener().handleSystemMessage(message, true);
    }
}
