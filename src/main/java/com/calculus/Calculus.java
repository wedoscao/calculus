package com.calculus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import java.util.*;

public class Calculus implements ModInitializer {
    public static final Map<UUID, Integer> TICK_COUNTERS = new HashMap<>();
    public static final Map<UUID, Integer> PENDING_ANSWERS = new HashMap<>();
    public static final Set<UUID> FROZEN_PLAYERS = new HashSet<>();
    private static final int TICK_PER_SECOND = 20;
    private static final int TICK_PER_MINUTE = TICK_PER_SECOND * 60;
    private static final int TIME_INTERVAL = TICK_PER_MINUTE * 10;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(QuestionPayload.ID, QuestionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AnswerPayload.ID, AnswerPayload.CODEC);

        ServerTickEvents.END_SERVER_TICK.register(
                server -> {
                    for (var player : server.getPlayerManager().getPlayerList()) {
                        UUID id = player.getUuid();

                        if (FROZEN_PLAYERS.contains(id)) {
                            player.setVelocity(0, player.getVelocity().y, 0);
                        }

                        int ticks = TICK_COUNTERS.getOrDefault(id, 0) + 1;
                        if (ticks >= TIME_INTERVAL) {
                            TICK_COUNTERS.put(id, 0);
                            var problem = CalculusGenerator.generate();
                            PENDING_ANSWERS.put(id, problem.answer());
                            FROZEN_PLAYERS.add(id);
                            ServerPlayNetworking.send(
                                    player, new QuestionPayload(problem.question()));
                        } else {
                            TICK_COUNTERS.put(id, ticks);
                        }
                    }
                });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(
                (entity, source, amount) ->
                        !(entity.getUuid() != null && FROZEN_PLAYERS.contains(entity.getUuid())));

        ServerPlayNetworking.registerGlobalReceiver(
                AnswerPayload.ID,
                (payload, context) -> {
                    UUID id = context.player().getUuid();
                    if (payload.getAnswer() != PENDING_ANSWERS.getOrDefault(id, -1)) {
                        context.player()
                                .addStatusEffect(
                                        new StatusEffectInstance(
                                                StatusEffects.SLOWNESS, TICK_PER_MINUTE * 3, 100));
                    }
                    FROZEN_PLAYERS.remove(id);
                });
    }
}
