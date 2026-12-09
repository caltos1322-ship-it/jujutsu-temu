package com.example.jujutsumod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private ModNetwork() {}

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(JJKMod.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, Packets.Action.class, Packets.Action::encode, Packets.Action::decode, Packets.Action::handle);
        CHANNEL.registerMessage(id++, Packets.Sync.class, Packets.Sync::encode, Packets.Sync::decode, Packets.Sync::handle);
        CHANNEL.registerMessage(id++, Packets.Effect.class, Packets.Effect::encode, Packets.Effect::decode, Packets.Effect::handle);
    }

    public static void sync(ServerPlayer p) {
        int[] cds = new int[4];
        for (int i = 0; i < 4; i++) cds[i] = JJKData.cooldownRemaining(p, i);
        Packets.Sync msg = new Packets.Sync(JJKData.getTechnique(p).id, JJKData.getCE(p), JJKData.getMaxCE(p),
                JJKData.isReinforce(p), JJKData.isInfinity(p), cds, DomainManager.typeAt(p), JJKData.getFingers(p));
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), msg);
    }

    public static void effect(ServerPlayer p, int id) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Packets.Effect(id));
    }
}
