package com.calculus;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

public class CalculusWindow extends Screen {
    private static final int TICK_PER_SECOND = 20;
    private final String question;
    private TextFieldWidget input;
    private int timeLeft = TICK_PER_SECOND * 120; // 120 seconds * 20 ticks
    private String feedbackMessage = "";
    private int feedbackTimer = 0;

    public CalculusWindow(String question) {
        super(Text.literal("Calculus Lockdown"));
        this.question = question != null ? question : "Error: No Question Received";
    }

    @Override
    protected void init() {
        this.input =
                new TextFieldWidget(textRenderer, width / 2 - 50, height / 2, 100, 20, Text.of(""));
        addSelectableChild(input);
        setInitialFocus(input);
    }

    @Override
    public void tick() {
        if (--timeLeft <= 0) {
            ClientPlayNetworking.send(new AnswerPayload(-999));
            this.close();
        }
        if (feedbackTimer > 0) {
            feedbackTimer--; // Fade out message after a few seconds
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(this.question),
                this.width / 2,
                this.height / 2 - 30,
                0xFFFFFFFF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Time: " + (this.timeLeft / 20) + "s"),
                this.width / 2,
                20,
                0xFFFF5555);
        if (this.input != null) {
            this.input.render(context, mouseX, mouseY, delta);
        }
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (keyInput.getKeycode() == GLFW.GLFW_KEY_ESCAPE) {
            ClientPlayNetworking.send(new AnswerPayload(-999));
            this.close();
            return true;
        }
        if (keyInput.getKeycode() == GLFW.GLFW_KEY_ENTER
                || keyInput.getKeycode() == GLFW.GLFW_KEY_KP_ENTER) { // Enter Key
            try {
                String text = input.getText();
                int ans = Integer.parseInt(text);
                ClientPlayNetworking.send(new AnswerPayload(ans));
                this.close();
            } catch (Exception e) {
            }
            return true;
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
