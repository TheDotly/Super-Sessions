package com.hionz.supersessions.Helpers;

import net.minecraft.ChatFormatting;

public class ChatHelpers {
    public static ChatFormatting getLifeColour(int deaths, int maxLives){
        int lives = maxLives - deaths;
        if(lives <= 0) return ChatFormatting.GRAY;

        int greenSize = (int) Math.ceil(maxLives / 3.0);
        int yellowSize = (int) Math.ceil((maxLives - greenSize)/ 2.0);
        int redSize = maxLives - greenSize - yellowSize;

        int greenBoundary = maxLives - greenSize;
        int yellowBondary = redSize;

        if(lives > greenBoundary) {
            return lives == greenBoundary + 1 ? ChatFormatting.DARK_GREEN : ChatFormatting.GREEN;
        }

        if(lives > yellowBondary){
            return lives == yellowBondary + 1 ? ChatFormatting.GOLD : ChatFormatting.YELLOW;
        }

        return lives == 1 ? ChatFormatting.DARK_RED : ChatFormatting.RED;
    }
}
