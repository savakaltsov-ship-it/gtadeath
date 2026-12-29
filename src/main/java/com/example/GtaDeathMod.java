package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class GtaDeathMod implements ClientModInitializer {

    private static float cameraYOffset = 0.0f;
    private static boolean wasDead = false;
    private static boolean descending = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean isDead = client.player.isDead();

            if (isDead) {
                wasDead = true;
                descending = false;
                if (cameraYOffset < 18.0f) {
                    cameraYOffset += 0.25f;
                }
            } else {
                if (wasDead) {
                    wasDead = false;
                    descending = true;
                }
                if (descending) {
                    cameraYOffset -= 0.45f;
                    if (cameraYOffset <= 0.0f) {
                        cameraYOffset = 0.0f;
                        descending = false;
                    }
                }
            }
        });

        HudRenderCallback.EVENT.register((DrawContext context, float tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && client.player.isDead()) {
                int width = client.getWindow().getScaledWidth();
                int height = client.getWindow().getScaledHeight();

                MatrixStack matrices = context.getMatrices();
                matrices.push();

                float scale = 4.2f;
                matrices.translate(width / 2.0f, height * 0.65f, 0);
                matrices.scale(scale, scale, 1.0f);

                Text wastedText = Text.literal("МЁРТВ").formatted(Formatting.BOLD);
                int textWidth = client.textRenderer.getWidth(wastedText);

                context.drawTextWithShadow(
                        client.textRenderer,
                        wastedText,
                        -textWidth / 2,
                        0,
                        0xFFFFFF
                );

                matrices.pop();
            }
        });
    }

    public static float getCameraYOffset() {
        return cameraYOffset;
    }
}
