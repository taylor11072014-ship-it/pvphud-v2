package com.nexus.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class PvpHudClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this::renderizarHud);
    }

    private void renderizarHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;

        if (player == null || client.options.hudHidden) {
            return;
        }

        int totens = contarItem(player, Items.TOTEM_OF_UNDYING);
        int ancoras = contarItem(player, Items.RESPAWN_ANCHOR);
        int glowstones = contarItem(player, Items.GLOWSTONE);

        int x = 10;
        int y = 10;

        context.drawTextWithShadow(client.textRenderer, "§d§lPVP HUD", x, y, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer, "§eTotens: §f" + totens, x, y + 12, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer, "§5Âncoras: §f" + ancoras, x, y + 24, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer, "§6Glowstone: §f" + glowstones, x, y + 36, 0xFFFFFF);
    }

    private int contarItem(PlayerEntity player, Item itemAlvo) {
        int total = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(itemAlvo)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
