package com.nexus.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PvpHudClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.parse("pvphud:counter"),
            PvpHudClient::renderizarHud
        );
    }

    private static void renderizarHud(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;

        if (player == null || client.options.hideGui) {
            return;
        }

        int totens = contarItem(player, Items.TOTEM_OF_UNDYING);
        int ancoras = contarItem(player, Items.RESPAWN_ANCHOR);
        int glowstones = contarItem(player, Items.GLOWSTONE);

        int x = 10;
        int y = 10;

        graphics.text(client.font, "§d§lPVP HUD", x, y, 0xFFFFFFFF, true);
        graphics.text(client.font, "§eTotens: §f" + totens, x, y + 12, 0xFFFFFFFF, true);
        graphics.text(client.font, "§5Âncoras: §f" + ancoras, x, y + 24, 0xFFFFFFFF, true);
        graphics.text(client.font, "§6Glowstone: §f" + glowstones, x, y + 36, 0xFFFFFFFF, true);
    }

    private static int contarItem(Player player, Item itemAlvo) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(itemAlvo)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
