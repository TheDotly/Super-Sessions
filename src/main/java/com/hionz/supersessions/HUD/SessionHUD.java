package com.hionz.supersessions.HUD;

import com.hionz.supersessions.Client.SessionClientData;
import com.hionz.supersessions.Common.SessionData;
import com.hionz.supersessions.Config;
import com.hionz.supersessions.Types.SessionState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import static com.hionz.supersessions.SuperSessions.MODID;

@EventBusSubscriber(
        modid = MODID,
        value = Dist.CLIENT
)
public class SessionHUD {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        boolean showHUD = Config.SHOW_TIMER.getAsBoolean();

        if(!showHUD) return;

        Config.HUDPosition pos = Config.TIMER_POSITION.get();

        GuiGraphics graphics = event.getGuiGraphics();

        SessionData data = SessionClientData.getData();
        if(data == null) return;

        int screenHeight = graphics.guiHeight();
        int screenWidth = graphics.guiWidth();

        String Display = "";
        int Colour = 0xFFFFFFFF;


        // This would probably be simpler with a switch statement but im tired
        if(!data.hasSession) {
            Display = "No Session";
        }else {
            if(data.sessionState == SessionState.ONLINE) {
                Display = data.session_timer;
                Colour = 0xFFFFFFFF;

                if(data.session_inf){
                    Display = "Session " + data.session_id;
                }

            }

            if(data.sessionState == SessionState.OVERTIME) {
                Display = data.overtime_timer;
                Colour = 0xFFC1292E;

                if(data.overtime_inf){
                    Display = "OVERTIME";
                }
            }

            if(data.sessionState == SessionState.BREAK) {
                Display = "Break: " + data.break_timer;
                Colour = 0XFFF18F01;
            }

            if(data.sessionState == SessionState.ENDING){
                Display = "End: " + data.end_timer;
                Colour = 0xFF52489C;
            }

        }

        int boxWidth = 70;
        int boxHeight = 15;

        int x = 0;
        int y = 0;

        switch (pos) {
            case TOP_LEFT -> {
                x = 5;
                y = 5;
            }
            case TOP_CENTER -> {
                x = (screenWidth / 2) - (boxWidth / 2);
                y = 5;
            }
            case TOP_RIGHT -> {
                x = screenWidth - (5 + boxWidth);
                y =  5;
            }
            case BOTTOM_LEFT -> {
                x = 5;
                y = screenHeight - (5 + boxHeight);
            }

            case BOTTOM_RIGHT -> {
                x = screenWidth - (5 + boxWidth);
                y = screenHeight - (5 + boxHeight);
            }
            case BOTTOM_CENTER -> {
                x = (screenWidth /2) - (boxWidth / 2);
                y = screenHeight - (25 + boxHeight);
            }
        }

        Font font = Minecraft.getInstance().font;

        graphics.fill(x, y, x + boxWidth, y + boxHeight, 0xCC000000);

        int textX = x + (boxWidth - font.width(Display)) / 2;
        int textY = y + (boxHeight - font.lineHeight) / 2;

        graphics.drawString(font, Display, textX, textY, Colour);
    }
}
