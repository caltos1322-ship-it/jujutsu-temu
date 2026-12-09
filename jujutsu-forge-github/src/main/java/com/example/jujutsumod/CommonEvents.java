package com.example.jujutsumod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod.EventBusSubscriber(modid = JJKMod.MODID)
public final class CommonEvents {
    private CommonEvents() {}

    // ------------------------- tick de jugador -------------------------
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        Technique t = JJKData.getTechnique(p);

        if (t.usesCE()) {
            float max = JJKData.getMaxCE(p);
            float ce = JJKData.getCE(p);
            float regen = 0.15F * (JJKData.hasBlindfold(p) ? 2.0F : 1.0F);
            boolean re = JJKData.isReinforce(p);
            boolean inf = JJKData.isInfinity(p);
            if (re) regen -= 0.35F;
            if (inf) regen -= 0.35F;
            ce = Mth.clamp(ce + regen, 0.0F, max);
            JJKData.setCERaw(p, ce);
            if (ce <= 0.0F && (re || inf)) {
                JJKData.setReinforce(p, false);
                JJKData.setInfinity(p, false);
                p.displayClientMessage(Component.translatable("jujutsumod.msg.out_of_ce"), true);
                ModNetwork.sync(p);
            }
            ServerLevel level = p.serverLevel();
            if (re && p.tickCount % 10 == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, 1, false, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 0, false, false, false));
            }
            if (re && p.tickCount % 4 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0D, p.getZ(), 2, 0.3, 0.7, 0.3, 0.05D);
            }
            if (inf && p.tickCount % 3 == 0) {
                FX.ring(level, ParticleTypes.END_ROD, p.position().add(0.0D, 0.9D + Math.sin(p.tickCount * 0.2D) * 0.5D, 0.0D), 1.1D, 4);
            }
        }
        if (p.tickCount % 5 == 0) ModNetwork.sync(p);
    }

    // ----------------------------- tick servidor -----------------------------
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Scheduler.tick();
        DomainManager.tick();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) tickSpawns(server);
    }

    private static void tickSpawns(MinecraftServer server) {
        if (server.overworld().getGameTime() % 200L != 0L) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.isSpectator() || p.level().dimension() != Level.OVERWORLD) continue;
            ServerLevel level = p.serverLevel();
            if (level.random.nextFloat() > 0.45F) continue;
            if (level.getEntitiesOfClass(CursedSpiritEntity.class, p.getBoundingBox().inflate(64.0D)).size() >= 3) continue;
            double ang = level.random.nextDouble() * Math.PI * 2.0D;
            double dist = 18.0D + level.random.nextDouble() * 12.0D;
            int x = Mth.floor(p.getX() + Math.cos(ang) * dist);
            int z = Mth.floor(p.getZ() + Math.sin(ang) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getMaxLocalRawBrightness(pos) > 7) continue;
            CursedSpiritEntity spirit = ModEntities.CURSED_SPIRIT.get().create(level);
            if (spirit == null) continue;
            spirit.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(spirit);
        }
    }

    // ------------------------------ Black Flash ------------------------------
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        DamageSource src = e.getSource();
        if (!src.is(DamageTypes.PLAYER_ATTACK) || !(src.getEntity() instanceof ServerPlayer p)) return;
        if (JJKData.getTechnique(p) == Technique.NONE || p.getAttackStrengthScale(0.5F) < 0.9F) return;
        float chance = JJKData.hasCharm(p) ? 0.30F : 0.10F;
        if (p.getRandom().nextFloat() >= chance) return;

        LivingEntity target = e.getEntity();
        e.setAmount(e.getAmount() * 2.5F);
        ServerLevel level = p.serverLevel();
        Vec3 pos = target.position().add(0.0D, target.getBbHeight() / 2.0D, 0.0D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 40, 0.5, 0.5, 0.5, 0.4D);
        level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z, 30, 0.5, 0.5, 0.5, 0.5D);
        FX.p(level, FX.BLACK, pos, 30, 0.6D);
        FX.p(level, FX.RED, pos, 30, 0.6D);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.0F, 1.6F);
        ModNetwork.effect(p, 3);
        JJKData.addCE(p, 20.0F);
        p.displayClientMessage(Component.translatable("jujutsumod.msg.black_flash"), true);
    }

    // -------------------------------- Infinito --------------------------------
    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !JJKData.isInfinity(p)) return;
        DamageSource src = e.getSource();
        if (src.getEntity() == null && src.getDirectEntity() == null) return;
        // la Lanza Invertida y la Restricción Celestial atraviesan el Infinito
        if (src.getEntity() instanceof LivingEntity attacker) {
            if (attacker.getMainHandItem().is(ModItems.INVERTED_SPEAR.get())) return;
            if (attacker instanceof ServerPlayer ap && JJKData.getTechnique(ap) == Technique.HEAVENLY) return;
        }
        float cost = 6.0F;
        if (JJKData.getCE(p) < cost) {
            JJKData.setInfinity(p, false);
            ModNetwork.sync(p);
            return;
        }
        JJKData.addCE(p, -cost);
        e.setCanceled(true);
        p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0D, p.getZ(), 12, 0.6, 0.8, 0.6, 0.05D);
    }

    // --------------------------- sesión del jugador ---------------------------
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            JJKData.applyAttributes(p);
            ModNetwork.sync(p);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        CompoundTag old = e.getOriginal().getPersistentData();
        if (old.contains(JJKData.ROOT, Tag.TAG_COMPOUND)) {
            e.getEntity().getPersistentData().put(JJKData.ROOT, old.getCompound(JJKData.ROOT).copy());
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            JJKData.applyAttributes(p);
            JJKData.setCE(p, JJKData.getMaxCE(p));
            ModNetwork.sync(p);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent e) {
        Scheduler.clear();
        DomainManager.clear();
    }

    // -------------------------------- comandos --------------------------------
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("jjk")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("technique")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                        new String[]{"none", "limitless", "shrine", "heavenly"}, b))
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    Technique t = Technique.byKey(StringArgumentType.getString(ctx, "name"));
                                    if (t == null) {
                                        ctx.getSource().sendFailure(Component.literal("Técnica inválida / Invalid technique"));
                                        return 0;
                                    }
                                    JJKData.setTechnique(p, t);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("jujutsumod.msg.learned",
                                            Component.translatable("jujutsumod.technique." + t.key)), true);
                                    return 1;
                                })))
                .then(Commands.literal("refill").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    JJKData.setCE(p, JJKData.getMaxCE(p));
                    for (int i = 0; i < 5; i++) JJKData.setCooldown(p, i, 0);
                    ModNetwork.sync(p);
                    return 1;
                })));
    }
}
