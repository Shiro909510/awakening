package com.example.awakening;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod.EventBusSubscriber(modid = AwakeningMod.MODID)
public class ServerEvents {
    public static final Map<UUID, Integer> PENDING = new HashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        Iterator<Map.Entry<UUID, Integer>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> en = it.next();
            int left = en.getValue() - 1;
            if (left > 0) { en.setValue(left); continue; }
            it.remove();
            ServerPlayer p = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(en.getKey());
            if (p == null) continue;
            ServerLevel lvl = p.serverLevel();
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(lvl);
            if (bolt != null) {
                bolt.moveTo(p.getX(), p.getY(), p.getZ());
                bolt.setVisualOnly(true); // ไม่มีดาเมจ ไม่ไหม้
                lvl.addFreshEntity(bolt);
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (AwakenHandler.isAwakened(e.getEntity())) AwakenHandler.applyBuffs(e.getEntity());
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        boolean flag = e.getOriginal().getPersistentData().getBoolean(AwakenHandler.TAG);
        e.getEntity().getPersistentData().putBoolean(AwakenHandler.TAG, flag);
        if (flag) AwakenHandler.applyBuffs(e.getEntity());
    }
}
