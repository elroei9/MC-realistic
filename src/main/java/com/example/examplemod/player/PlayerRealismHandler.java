package com.example.examplemod.player;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Handles realism features for the player: fatigue, advanced hunger, physics, body movement, and environment interaction.
 */
@Mod.EventBusSubscriber
public class PlayerRealismHandler {
    private static final float MAX_FATIGUE = 100f;
    private static final float FATIGUE_RECOVERY_RATE = 0.1f;
    private static final float FATIGUE_INCREASE_RATE = 0.5f;
    private static final float FATIGUE_JUMP_PENALTY = 0.5f;
    private static final float FATIGUE_ATTACK_PENALTY = 0.5f;
    private static final float HUNGER_HEALTH_PENALTY = 0.5f;
    private static final float HUNGER_SPEED_PENALTY = 0.7f;
    private static final float RAIN_SLIP_CHANCE = 0.1f;
    private static final float ARMOR_WEIGHT_PENALTY = 0.05f;

    // Example: Attach fatigue to player via capability (for demo, use a static field)
    private static float fatigue = 0f;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        // Fatigue increases when running/jumping, decreases when standing still
        if (player.isSprinting() && player.onGround()) {
            fatigue = Math.min(MAX_FATIGUE, fatigue + FATIGUE_INCREASE_RATE);
        } else if (player.getDeltaMovement().y > 0 && player.onGround()) {
            fatigue = Math.min(MAX_FATIGUE, fatigue + FATIGUE_INCREASE_RATE * 2); // קפיצה מעייפת יותר
        } else {
            fatigue = Math.max(0, fatigue - FATIGUE_RECOVERY_RATE);
        }

        // Fatigue affects jump height and attack strength
        if (fatigue > 60 && player.onGround() && player.getDeltaMovement().y > 0) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(1, FATIGUE_JUMP_PENALTY, 1));
        }
        // Example: If fatigue is high, slow player (רק על הקרקע)
        if (fatigue > 80 && player.onGround()) {
            player.setDeltaMovement(player.getDeltaMovement().scale(0.7));
        }

        // Advanced hunger: If hunger is low, apply weakness and slow movement
        if (player.getFoodData().getFoodLevel() < 6) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 40, 0, true, false));
            player.setDeltaMovement(player.getDeltaMovement().scale(HUNGER_SPEED_PENALTY));
            if (player.getHealth() > 1.0f) {
                player.setHealth(player.getHealth() - HUNGER_HEALTH_PENALTY);
            }
        }

        // Environment interaction: slip in rain
        if (player.level().isRainingAt(player.blockPosition()) && player.onGround()) {
            if (Math.random() < RAIN_SLIP_CHANCE) {
                player.setDeltaMovement(player.getDeltaMovement().add((Math.random()-0.5)*0.5, 0, (Math.random()-0.5)*0.5));
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("You slipped on wet ground!"), true);
            }
        }

        // Armor weight penalty: slow movement if wearing heavy armor
        int armorWeight = 0;
        for (var item : player.getArmorSlots()) {
            if (!item.isEmpty()) armorWeight++;
        }
        if (armorWeight > 0 && player.onGround()) {
            player.setDeltaMovement(player.getDeltaMovement().scale(1.0f - armorWeight * ARMOR_WEIGHT_PENALTY));
        }

        // Body movement: basic animation (pseudo)
        if (fatigue > 90) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("You are exhausted!"), true);
        } else if (fatigue > 60) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("You feel tired."), true);
        }
        // TODO: Integrate with actual animation system
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
    // Example: Interact with environment, e.g., log block type
    event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal("Interacted with: " + event.getPos()), true);
    }
}
