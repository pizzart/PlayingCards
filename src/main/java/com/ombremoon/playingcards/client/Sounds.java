package com.ombremoon.playingcards.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Sounds {

    public static void playFlipSound(Level level, double x, double y, double z) {
        Minecraft.getInstance().getSoundManager()
                .play(new SimpleSoundInstance(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.2f,
                        level.random.nextInt(80, 120) / 100f,
                        SoundInstance.createUnseededRandom(), x, y, z));
    }
}
