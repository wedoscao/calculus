package com.calculus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class CalculusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(
                QuestionPayload.ID,
                (payload, context) -> {
                    context.client()
                            .execute(
                                    () -> {
                                        context.client()
                                                .setScreen(
                                                        new CalculusWindow(payload.getQuestion()));
                                    });
                });
    }
}
