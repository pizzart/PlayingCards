package com.ombremoon.playingcards.data;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.ombremoon.playingcards.util.ArrayHelper;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class Decks {

    public static final Deck BLUE;
    public static final Deck RED;
    public static final Deck BLACK;
    public static final Deck PIG;
    private static final Map<Byte, Deck> DECKS = new HashMap<>();

    public static Deck register(int deckKey, String componentName, byte[] cards, int color) {
        return register(deckKey, componentName, cards, 1, color);
    }

    public static Deck register(int deckKey, String componentName, byte[] cards, int repeat, int color) {
        return DECKS.put((byte) deckKey,
                new Deck(deckKey, Component.translatable(componentName), cards, repeat, color));
    }

    @Nullable
    public static Deck getDeck(int deckKey) {
        return DECKS.get((byte) deckKey);
    }

    public static int size() {
        return DECKS.size();
    }

    static {
        BLUE = register(0, "card.skin.blue", new byte[] { 6, 7, 8, 9, 10, 11, 12, 13 }, -13461821);
        RED = register(1, "card.skin.red",
                new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 | 0b1000000 }, -3006916);
        BLACK = register(2, "card.skin.black",
                new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13 }, -6710887);
        PIG = register(3, "card.skin.pig",
                new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 | 0b1000000 }, 2, -4299656);
    }

    // least significant bit indicates suit color count (2 or 4)
    public record Deck(byte skin, Component name, byte[] cards, int color) {
        public Deck(int skin, Component name, byte[] cards, int repeat, int color) {
            this((byte) skin, name, ArrayHelper.repeat(cards, repeat), color);
        }

        public MutableComponent getNameColored() {
            return name.copy().withStyle(style -> style.withColor(color));
        }

        public byte[] getDeck() {
            byte[] deck = new byte[getSize()];
            int count = 0;
            for (int i = 0; i < cards.length; i++) {
                byte card = cards[i];
                int baseCard = ((card & 0b0111111) - 1) * 4;
                boolean isTwo = (card >>> 6 & 1) == 1;
                for (int j = 0; j < (isTwo ? 2 : 4); j++) {
                    deck[count] = ((byte) (baseCard + j));
                    count++;
                }
            }
            return deck;
        }

        public int getSize() {
            int size = 0;
            for (byte b : cards) {
                size += (b >>> 6 & 1) == 1 ? 2 : 4;
            }
            return size;
        }
    }
}
