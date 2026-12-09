package com.example.jujutsumod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.Locale;
import java.util.Random;

/** HUD: barra de energía maldita, habilidades con enfriamiento y efectos de pantalla. */
public class HudOverlay implements IGuiOverlay {

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        screenEffects(mc, g, w, h);
        if (ClientData.technique == 0) return;

        Font font = mc.font;
        Technique t = Technique.byId(ClientData.technique);
        int x = 8;
        int y = 8;
        g.drawString(font, Component.translatable("jujutsumod.technique." + t.key), x, y, 0xFFFFFF, true);
        y += 12;

        if (t.usesCE()) {
            float pct = ClientData.maxCe <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, ClientData.ce / ClientData.maxCe));
            int fw = (int) (100 * pct);
            g.fill(x - 1, y - 1, x + 101, y + 9, 0xFF000000);
            g.fill(x, y, x + 100, y + 8, 0xFF161830);
            g.fill(x, y, x + fw, y + 8, 0xFF2E6BFF);
            g.fill(x, y, x + fw, y + 3, 0xFF7FB0FF);
            g.drawString(font, "CE " + (int) ClientData.ce + "/" + (int) ClientData.maxCe, x + 106, y, 0xBFD6FF, true);
            y += 14;
        }

        for (int i = 0; i < 4; i++) {
            int cd = ClientData.cooldowns[i];
            String key = "[" + ModKeys.ABILITIES[i].getTranslatedKeyMessage().getString() + "] ";
            g.drawString(font, key, x, y, 0xAAAAAA, true);
            g.drawString(font, Component.translatable(t.abilityKey(i)), x + font.width(key), y, cd > 0 ? 0x888888 : 0xFFFFFF, true);
            String status = cd > 0 ? String.format(Locale.ROOT, "%.1fs", cd / 20.0F) : "OK";
            g.drawString(font, status, x + 170, y, cd > 0 ? 0xFF6666 : 0x66FF66, true);
            y += 11;
        }

        if (ClientData.reinforce) {
            g.drawString(font, Component.translatable("jujutsumod.hud.reinforce"), x, y, 0x66CCFF, true);
            y += 11;
        }
        if (ClientData.infinity) {
            g.drawString(font, Component.translatable("jujutsumod.hud.infinity"), x, y, 0xB9A0FF, true);
        }
    }

    private void screenEffects(Minecraft mc, GuiGraphics g, int w, int h) {
        long time = mc.level != null ? mc.level.getGameTime() : 0L;
        Random rnd = new Random(time * 7919L);

        if (ClientData.domain == 1) {            // Vacío Ilimitado: negro con estrellas
            g.fill(0, 0, w, h, 0xB0050010);
            for (int i = 0; i < 70; i++) {
                int px = rnd.nextInt(Math.max(1, w));
                int py = rnd.nextInt(Math.max(1, h));
                int s = 1 + rnd.nextInt(3);
                g.fill(px, py, px + s, py + s, 0xDDFFFFFF);
            }
        } else if (ClientData.domain == 2) {     // Santuario Malévolo: rojo con cortes
            g.fill(0, 0, w, h, 0x60A00000);
            for (int n = 0; n < 4; n++) {
                int sx = rnd.nextInt(Math.max(1, w));
                int sy = rnd.nextInt(Math.max(1, h / 2));
                int dx = rnd.nextBoolean() ? 6 : -6;
                for (int k = 0; k < 26; k++) {
                    g.fill(sx + k * dx, sy + k * 4, sx + k * dx + 3, sy + k * 4 + 3, 0xCCFFFFFF);
                }
            }
        }

        if (ClientData.flashTicks > 0) {
            int a = (int) (Math.min(1.0F, ClientData.flashTicks / 8.0F) * 190);
            g.fill(0, 0, w, h, (a << 24) | (ClientData.flashColor & 0xFFFFFF));
        }
    }
}
