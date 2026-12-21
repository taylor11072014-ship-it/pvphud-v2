package com.nexus.pvphud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class PvpHudClient implements ClientModInitializer {

    // --- CONFIGURAÇÕES DO PAINEL ---
    public static boolean hudAtivo = true;
    public static boolean fundoEscuro = true;
    public static boolean mostrarTotens = true;
    public static boolean mostrarAncoras = true;
    public static boolean mostrarGlowstone = true;
    public static boolean mostrarPerolas = true;
    public static boolean mostrarMacas = true;
    public static boolean mostrarXp = true;
    public static boolean mostrarArmadura = true;

    public static int posX = 10;
    public static int posY = 10;

    public static int indiceCor = 0;
    public static final String[] NOMES_CORES = {"Roxo Neon", "Ciano", "Verde", "Vermelho", "Dourado", "Branco"};
    public static final String[] CODIGOS_CORES = {"§d", "§b", "§a", "§c", "§6", "§f"};

    public static KeyMapping teclaAbrirPainel;

    @Override
    public void onInitializeClient() {
        teclaAbrirPainel = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.pvphud.abrir_painel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.pvphud.geral"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (teclaAbrirPainel.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PvpHudScreen());
                }
            }
        });

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.parse("pvphud:counter"),
            PvpHudClient::renderizarHud
        );
    }

    private static void renderizarHud(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (!hudAtivo) return;

        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null) return;

        String tema = CODIGOS_CORES[indiceCor];
        List<String> linhas = new ArrayList<>();
        linhas.add(tema + "§lPVP HUD");

        if (mostrarTotens) {
            int totens = contarItem(player, Items.TOTEM_OF_UNDYING);
            String corTotem = (totens >= 4) ? "§a" : (totens >= 2 ? "§e" : "§c");
            linhas.add(tema + "Totens: " + corTotem + totens);
        }
        if (mostrarAncoras) {
            linhas.add(tema + "Âncoras: §f" + contarItem(player, Items.RESPAWN_ANCHOR));
        }
        if (mostrarGlowstone) {
            linhas.add(tema + "Glowstone: §f" + contarItem(player, Items.GLOWSTONE));
        }
        if (mostrarPerolas) {
            linhas.add(tema + "Pérolas: §f" + contarItem(player, Items.ENDER_PEARL));
        }
        if (mostrarMacas) {
            linhas.add(tema + "Maçãs: §f" + contarItem(player, Items.GOLDEN_APPLE));
        }
        if (mostrarXp) {
            linhas.add(tema + "Frascos XP: §f" + contarItem(player, Items.EXPERIENCE_BOTTLE));
        }

        if (mostrarArmadura) {
            linhas.add(tema + "§lARMADURA");
            linhas.add("§7Cap: " + pegarDurabilidade(player, EquipmentSlot.HEAD));
            linhas.add("§7Pei: " + pegarDurabilidade(player, EquipmentSlot.CHEST));
            linhas.add("§7Cal: " + pegarDurabilidade(player, EquipmentSlot.LEGS));
            linhas.add("§7Bot: " + pegarDurabilidade(player, EquipmentSlot.FEET));
        }

        int alturaTotal = linhas.size() * 12;
        if (fundoEscuro) {
            graphics.fill(posX - 4, posY - 4, posX + 115, posY + alturaTotal + 2, 0x77000000);
        }

        int atualY = posY;
        for (String linha : linhas) {
            graphics.text(client.font, linha, posX, atualY, 0xFFFFFFFF, true);
            atualY += 12;
        }
    }

    private static String pegarDurabilidade(Player player, EquipmentSlot slot) {
        ItemStack peca = player.getItemBySlot(slot);
        if (peca.isEmpty() || !peca.isDamageableItem()) {
            return "§8---";
        }
        int restante = peca.getMaxDamage() - peca.getDamageValue();
        String cor = (restante <= 80) ? "§c" : (restante <= 180 ? "§e" : "§a");
        return cor + restante;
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
