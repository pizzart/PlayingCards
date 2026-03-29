package com.ombremoon.playingcards.data;

import java.util.Arrays;

public class Decks {

    public static final Deck BLUE = new Deck((byte) 0, new byte[] { 6, 7, 8, 9, 10, 11, 12, 13 });
    public static final Deck RED = new Deck((byte) 1,
            new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 | 0b00000001 });
    public static final Deck BLACK = new Deck((byte) 2, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13 });
    public static final Deck PIG = new Deck((byte) 3,
            new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 1, 2, 3, 4,
                    5, 6, 7, 8, 9, 10, 11, 12, 13 });

    // least significant bit indicates suit color count (2 or 4)
    public record Deck(byte skin, byte[] cards) {
        public Deck(int skin, byte[] cards, int repeat) {
            this((byte) skin, repeat(cards, repeat));
        }

        public byte[] getDeck() {
            byte[] deck = new byte[getSize()];
            int count = 0;
            for (int i = 0; i < cards.length; i++) {
                byte card = cards[i];
                int baseCard = ((card & 0b11111110) - 1) * 4;
                boolean isTwo = (card << 7) == 1;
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
                size += (b << 7) == 1 ? 2 : 4;
            }
            return size;
        }

        private static byte[] repeat(byte[] arr, int repeat) {
            int newLength = arr.length * repeat;
            byte[] dup = Arrays.copyOf(arr, newLength);
            for (int last = arr.length; last != 0 && last < newLength; last <<= 1) {
                System.arraycopy(dup, 0, dup, last, Math.min(last << 1, newLength) - last);
            }
            return dup;
        }
    }
}
