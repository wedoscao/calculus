package com.calculus;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class QuestionPayload implements CustomPayload {
    public static final Id<QuestionPayload> ID = new Id<>(Identifier.of("calculus", "question"));

    public static final PacketCodec<RegistryByteBuf, QuestionPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, QuestionPayload::getQuestion, QuestionPayload::new);

    private final String question;

    public QuestionPayload(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return this.question;
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
