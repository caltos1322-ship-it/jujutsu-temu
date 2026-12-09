package com.example.jujutsumod;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JJKMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        ClientData.tickDown();
        Minecraft mc = Minecraft.getInstance();
        boolean canAct = mc.player != null && mc.screen == null;
        for (int i = 0; i < 4; i++) {
            while (ModKeys.ABILITIES[i].consumeClick()) {
                if (canAct) ModNetwork.CHANNEL.sendToServer(new Packets.Action(i));
            }
        }
        while (ModKeys.REVERSE.consumeClick()) {
            if (canAct) ModNetwork.CHANNEL.sendToServer(new Packets.Action(4));
        }
        while (ModKeys.REINFORCE.consumeClick()) {
            if (canAct) ModNetwork.CHANNEL.sendToServer(new Packets.Action(5));
        }
        while (ModKeys.PASSIVE.consumeClick()) {
            if (canAct) ModNetwork.CHANNEL.sendToServer(new Packets.Action(6));
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles e) {
        if (ClientData.shakeTicks <= 0) return;
        float s = ClientData.shakeStrength * Math.min(1.0F, ClientData.shakeTicks / 10.0F);
        e.setYaw(e.getYaw() + (float) ((Math.random() - 0.5D) * 2.0D * s));
        e.setPitch(e.getPitch() + (float) ((Math.random() - 0.5D) * 2.0D * s));
        e.setRoll(e.getRoll() + (float) ((Math.random() - 0.5D) * 3.0D * s));
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov e) {
        if (ClientData.fovPunch != 0.0F) e.setFOV(e.getFOV() + ClientData.fovPunch);
    }
}
