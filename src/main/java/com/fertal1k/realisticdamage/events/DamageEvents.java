package com.fertal1k.realisticdamage.events;

import com.fertal1k.realisticdamage.RealisticDamageMod;
import com.fertal1k.realisticdamage.capability.PlayerDamageData;
import com.fertal1k.realisticdamage.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = RealisticDamageMod.MOD_ID)
public class DamageEvents {

    private static final Map<UUID, PlayerDamageData> playerDataMap = new HashMap<>();

    public static PlayerDamageData getData(Player player) {
        return playerDataMap.computeIfAbsent(player.getUUID(), k -> new PlayerDamageData());
    }

    @SubscribeEvent
    public static void onPlayerDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        PlayerDamageData data = getData(player);
        DamageSource source = event.getSource();
        float damage = event.getAmount();

        if (damage >= 6.0f && !data.isLegBroken() && player.getRandom().nextFloat() < 0.35f) {
            data.setLegBroken(true);
            player.sendSystemMessage(Component.literal("§c⚠ Перелом ноги! Используй шину (splint)."));
        }
        if (damage >= 4.0f) {
            int newBleeding = data.getBleedingLevel() + (int)(damage * 8);
            data.setBleedingLevel(newBleeding);
            if (newBleeding > 0 && newBleeding <= 30)
                player.sendSystemMessage(Component.literal("§e⚠ Лёгкое кровотечение. Перевяжи рану (bandage)."));
            else if (newBleeding > 30)
                player.sendSystemMessage(Component.literal("§c⚠ Сильное кровотечение! Срочно бинт (bandage)!"));
        }
        if (source.getMsgId().equals("fall") && damage >= 3.0f && !data.isLegBroken() && player.getRandom().nextFloat() < 0.5f) {
            data.setLegBroken(true);
            player.sendSystemMessage(Component.literal("§c⚠ Перелом ноги при падении! Используй шину (splint)."));
        }
        applyEffects(player, data);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;
        PlayerDamageData data = getData(player);
        if (data.getBleedingLevel() > 0) {
            data.setBleedTimer(data.getBleedTimer() + 1);
            if (data.getBleedTimer() >= 40) {
                data.setBleedTimer(0);
                player.hurt(player.damageSources().generic(), data.getBleedingLevel() / 50.0f);
                data.setBleedingLevel(data.getBleedingLevel() - 2);
            }
        }
        applyEffects(player, data);
    }

    private static void applyEffects(Player player, PlayerDamageData data) {
        if (data.isLegBroken())
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, false));
        if (data.getBleedingLevel() > 50)
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, false));
        else if (data.getBleedingLevel() > 20)
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false));
    }

    @SubscribeEvent
    public static void onItemRightClick(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        ItemStack item = event.getItemStack();
        PlayerDamageData data = getData(player);
        if (item.is(ModItems.BANDAGE.get())) {
            if (data.getBleedingLevel() > 0) {
                data.setBleedingLevel(0);
                item.shrink(1);
                player.sendSystemMessage(Component.literal("§a✔ Кровотечение остановлено!"));
                event.setCanceled(true);
            }
        } else if (item.is(ModItems.SPLINT.get())) {
            if (data.isLegBroken()) {
                data.setLegBroken(false);
                item.shrink(1);
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                player.sendSystemMessage(Component.literal("§a✔ Перелом зафиксирован!"));
                event.setCanceled(true);
            }
        } else if (item.is(ModItems.PAINKILLER.get())) {
            data.setLegBroken(false);
            data.setBleedingLevel(Math.max(0, data.getBleedingLevel() - 40));
            item.shrink(1);
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            player.removeEffect(MobEffects.WEAKNESS);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 0, false, true));
            player.sendSystemMessage(Component.literal("§a✔ Обезболивающее принято."));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        getData(player).reset();
    }
}
