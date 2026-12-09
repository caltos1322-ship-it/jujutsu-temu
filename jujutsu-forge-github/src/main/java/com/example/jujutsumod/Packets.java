package com.example.jujutsumod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class Packets {
    private Packets() {}

    /** Cliente -> servidor: tecla pulsada. */
    public static class Action {
        public final int id;

        public Action(int id) { this.id = id; }

        public void encode(FriendlyByteBuf buf) { buf.writeInt(id); }

        public static Action decode(FriendlyByteBuf buf) { return new Action(buf.readInt()); }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                ServerPlayer p = c.getSender();
                if (p != null && id >= 0 && id <= 6) Abilities.handle(p, id);
            });
            c.setPacketHandled(true);
        }
    }

    /** Servidor -> cliente: estado del jugador para el HUD. */
    public static class Sync {
        public final int technique;
        public final float ce;
        public final float maxCe;
        public final boolean reinforce;
        public final boolean infinity;
        public final int[] cooldowns;
        public final int domain;
        public final int fingers;

        public Sync(int technique, float ce, float maxCe, boolean reinforce, boolean infinity, int[] cooldowns, int domain, int fingers) {
            this.technique = technique;
            this.ce = ce;
            this.maxCe = maxCe;
            this.reinforce = reinforce;
            this.infinity = infinity;
            this.cooldowns = cooldowns;
            this.domain = domain;
            this.fingers = fingers;
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeInt(technique);
            buf.writeFloat(ce);
            buf.writeFloat(maxCe);
            buf.writeBoolean(reinforce);
            buf.writeBoolean(infinity);
            for (int i = 0; i < 4; i++) buf.writeInt(cooldowns[i]);
            buf.writeInt(domain);
            buf.writeInt(fingers);
        }

        public static Sync decode(FriendlyByteBuf buf) {
            int technique = buf.readInt();
            float ce = buf.readFloat();
            float maxCe = buf.readFloat();
            boolean reinforce = buf.readBoolean();
            boolean infinity = buf.readBoolean();
            int[] cds = new int[4];
            for (int i = 0; i < 4; i++) cds[i] = buf.readInt();
            int domain = buf.readInt();
            int fingers = buf.readInt();
            return new Sync(technique, ce, maxCe, reinforce, infinity, cds, domain, fingers);
        }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> ClientData.apply(this));
            c.setPacketHandled(true);
        }
    }

    /** Servidor -> cliente: efecto visual (temblor de cámara, destello, zoom). */
    public static class Effect {
        public final int id;

        public Effect(int id) { this.id = id; }

        public void encode(FriendlyByteBuf buf) { buf.writeInt(id); }

        public static Effect decode(FriendlyByteBuf buf) { return new Effect(buf.readInt()); }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> ClientData.trigger(id));
            c.setPacketHandled(true);
        }
    }
}
