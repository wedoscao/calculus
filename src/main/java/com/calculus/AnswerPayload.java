package com.calculus;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class AnswerPayload implements CustomPayload {
    public static final Id<AnswerPayload> ID = new Id<>(Identifier.of("calculus", "answer"));

    public static final PacketCodec<RegistryByteBuf, AnswerPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.INTEGER,
                    AnswerPayload::getAnswer, // Changed from record component accessor
                    AnswerPayload::new);

    private final int answer;

    public AnswerPayload(int answer) {
        this.answer = answer;
    }

    public int getAnswer() {
        return this.answer;
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
