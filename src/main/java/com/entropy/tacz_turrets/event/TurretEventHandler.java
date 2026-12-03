package com.entropy.tacz_turrets.event;

import com.entropy.tacz_turrets.TACZTurrets;
import com.entropy.tacz_turrets.config.TACZTurretsConfig;
import com.entropy.tacz_turrets.item.LaserDesignatorItem;
import com.entropy.tacz_turrets.network.EnabledTurretsPacket;
import com.entropy.tacz_turrets.network.TACZTurretsNetwork;
import com.entropy.tacz_turrets.registry.ItemRegistry;
import com.entropy.tacz_turrets.turret.RetaliateTargeting;
import com.entropy.tacz_turrets.turret.SentryLoadout;
import com.entropy.tacz_turrets.turret.SentrySpawn;
import com.entropy.tacz_turrets.turret.TurretEntity;
import com.entropy.tacz_turrets.turret.TurretType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
//? if forge {
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
//?} else {
/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
*///?}

import javax.annotation.Nullable;
import java.util.List;

//? if forge {
@Mod.EventBusSubscriber(modid = TACZTurrets.MODID)
//?} else {
/*@EventBusSubscriber(modid = TACZTurrets.MODID)
*///?}
public class TurretEventHandler {
    //? if forge {
    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<Item> mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, TACZTurrets.MODID)) {
            if (mapping.getKey().getPath().equals("turret")) mapping.remap(ItemRegistry.turret(TurretType.MODERN));
        }
    }
    //?}

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SentryLoadout.Listener());
        event.addListener(new SentrySpawn.Listener());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        EnabledTurretsPacket packet = new EnabledTurretsPacket(TACZTurretsConfig.enabledTypes());
        List<ServerPlayer> players = event.getPlayer() != null ? List.of(event.getPlayer()) : event.getPlayerList().getPlayers();
        players.forEach(player -> TACZTurretsNetwork.sendToPlayer(player, packet));
    }

    @SubscribeEvent
    //? if forge {
    public static void onLivingAttack(LivingAttackEvent event) {
    //?} else {
    /*public static void onLivingAttack(LivingIncomingDamageEvent event) {
    *///?}
        TurretEntity turret = getAttackingTurret(event.getSource());
        if (turret == null) return;
        if (turret.isProtectedFromFire(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    //? if forge {
    public static void onTurretDamage(LivingHurtEvent event) {
    //?} else {
    /*public static void onTurretDamage(LivingIncomingDamageEvent event) {
    *///?}
        TurretEntity turret = getAttackingTurret(event.getSource());
        if (turret != null) event.setAmount(event.getAmount() * turret.damageMultiplier(event.getEntity()));
    }

    @SubscribeEvent
    //? if forge {
    public static void onLivingHurt(LivingHurtEvent event) {
    //?} else {
    /*public static void onLivingHurt(LivingDamageEvent.Post event) {
    *///?}
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;

        TurretEntity turret = getAttackingTurret(event.getSource());
        if (turret != null) {
            if (TACZTurretsConfig.CREDIT_KILLS_TO_OWNER.get()) {
                Player owner = turret.getOwnerPlayer();
                if (owner != null && owner != victim) victim.setLastHurtByPlayer(owner);
            }
            return;
        }

        if (TACZTurretsConfig.PROTECT_OWNER.get() && victim instanceof Player owner && event.getSource().getEntity() instanceof LivingEntity attacker) {
            defendOwner(owner, attacker);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LaserDesignatorItem.forget(event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (TACZTurretsConfig.RETALIATE_TARGETING.get() != RetaliateTargeting.CLEAR_ON_DEATH) return;
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;

        double range = TACZTurretsConfig.maxRange();
        for (TurretEntity turret : player.level().getEntitiesOfClass(TurretEntity.class, AABB.ofSize(player.position(), range * 2, range * 2, range * 2))) {
            turret.forgetRetaliation(player.getUUID());
        }
    }

    @Nullable
    private static TurretEntity getAttackingTurret(DamageSource source) {
        if (source.getEntity() instanceof TurretEntity turret) return turret;
        if (source.getDirectEntity() instanceof TurretEntity turret) return turret;
        return null;
    }

    private static void defendOwner(Player owner, LivingEntity attacker) {
        if (attacker == owner) return;
        double range = TACZTurretsConfig.maxRange();
        List<TurretEntity> turrets = owner.level().getEntitiesOfClass(TurretEntity.class, AABB.ofSize(owner.position(), range * 2, range, range * 2), turret -> owner.getUUID().equals(turret.owner) && turret.distanceTo(owner) <= turret.stats().range.get());
        for (TurretEntity turret : turrets) {
            if (attacker instanceof Player player) turret.markRetaliation(player);
            if (turret.isValidTarget(attacker)) turret.alertTo(attacker);
        }
    }
}
