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
import net.minecraft.client.multiplayer.PlayerInfo;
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

    public static String nomeHud = "VORTEX CLIENT";
    public static boolean hudAtivo = true;
    public static boolean mostrarTitulo = true;
    public static boolean fundoEscuro = true;
    public static boolean bordaRoxa = true;
    public static float escalaTexto = 1.0f;

    public static boolean mostrarFps = true;
    public static boolean mostrarPing = true;
    public static boolean mostrarCoords = true;
    public static boolean mostrarCps = true;

    public static boolean mostrarTotens = true;
    public static boolean mostrarAncoras = true;
    public static boolean mostrarGlowstone = true;
    public static boolean mostrarPerolas = true;
    public static boolean mostrarObs = true;
    public static boolean mostrarCrystal = true;
    public static boolean mostrarGapple = true;
    public static boolean mostrarEgap = true;
    public static boolean mostrarXp = true;

    public static boolean mostrarSlotsArmadura = true;
    public static int ladoArmadura = 0;
    public static final String[] NOMES_LADOS_ARMADURA = {"Esquerda Hotbar", "Direita Hotbar", "Canto Esquerdo", "Canto Direito"};

    public static int posX = 10;
    public static int posY = 10;

    public static int indiceCor = 0;
    public static final String[] NOMES_CORES = {"Roxo Vortex", "Magenta Neon", "Ciano Cósmico", "Branco Puro", "Dourado"};
    public static final String[] CODIGOS_CORES = {"§5", "§d", "§b", "§f", "§6"};
    public static final int[] CORES_BORDA = {0xFF8A2BE2, 0xFFFF00FF, 0xFF00E5FF, 0xFFFFFFFF, 0xFFFFAA00};

    private static final List<Long> cliquesEsquerdo = new ArrayList<>();
    private static final List<Long> cliquesDireito = new ArrayList<>();
    private static boolean estavaPressionandoEsq = false;
    private static boolean estavaPressionandoDir = false;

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
            atualizarCps(client);
        });

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.parse("pvphud:counter"),
            PvpHudClient::renderizarHud
        );
    }

    private static void atualizarCps(Minecraft client) {
        if (client.getWindow() == null) return;
        long janela = client.getWindow().getWindow();
        long agora = System.currentTimeMillis();

        boolean pressEsq = GLFW.glfwGetMouseButton(janela, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (pressEsq && !estavaPressionandoEsq && client.screen == null) {
            cliquesEsquerdo.add(agora);
        }
        estavaPressionandoEsq = pressEsq;

        boolean pressDir = GLFW.glfwGetMouseButton(janela, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (pressDir && !estavaPressionandoDir && client.screen == null) {
            cliquesDireito.add(agora);
        }
        estavaPressionandoDir = pressDir;

        cliquesEsquerdo.removeIf(tempo -> agora - tempo > 1000L);
        cliquesDireito.removeIf(tempo -> agora - tempo > 1000L);
    }
    private static void renderizarHud(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (!hudAtivo) return;

        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null) return;

        if (mostrarSlotsArmadura) {
            renderizarSlotsArmadura(graphics, client, player);
        }

        String tema = CODIGOS_CORES[indiceCor];
        int corBordaAtual = CORES_BORDA[indiceCor];
        List<String> linhas = new ArrayList<>();

        if (mostrarTitulo && !nomeHud.isEmpty()) {
            linhas.add(tema + "§l" + nomeHud);
        }

        if (mostrarFps) {
            linhas.add(tema + "FPS: §f" + client.getFps());
        }
        if (mostrarPing) {
            linhas.add(tema + "Ping: §f" + pegarPing(client, player) + " ms");
        }
        if (mostrarCps) {
            linhas.add(tema + "CPS: §f" + cliquesEsquerdo.size() + " §7| §f" + cliquesDireito.size());
        }
        if (mostrarCoords) {
            int x = (int) Math.floor(player.getX());
            int y = (int) Math.floor(player.getY());
            int z = (int) Math.floor(player.getZ());
            linhas.add(tema + "XYZ: §f" + x + " " + y + " " + z);
        }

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
        if (mostrarObs) {
            linhas.add(tema + "Obsidiana: §f" + contarItem(player, Items.OBSIDIAN));
        }
        if (mostrarCrystal) {
            linhas.add(tema + "Cristais: §f" + contarItem(player, Items.END_CRYSTAL));
        }
        if (mostrarPerolas) {
            linhas.add(tema + "Pérolas: §f" + contarItem(player, Items.ENDER_PEARL));
        }
        if (mostrarGapple) {
            linhas.add(tema + "Gapple: §f" + contarItem(player, Items.GOLDEN_APPLE));
        }
        if (mostrarEgap) {
            linhas.add(tema + "E-Gapple: §f" + contarItem(player, Items.ENCHANTED_GOLDEN_APPLE));
        }
        if (mostrarXp) {
            linhas.add(tema + "Frascos XP: §f" + contarItem(player, Items.EXPERIENCE_BOTTLE));
        }

        if (linhas.isEmpty()) return;

        int maiorLargura = 60;
        for (String linha : linhas) {
            int w = client.font.width(linha);
            if (w > maiorLargura) {
                maiorLargura = w;
            }
        }

        int alturaTotal = linhas.size() * 11;
        int larguraCaixa = maiorLargura + 8;

        graphics.pose().pushMatrix();
        graphics.pose().translate((float) posX, (float) posY);
        graphics.pose().scale(escalaTexto, escalaTexto);

        if (fundoEscuro) {
            graphics.fill(-4, -4, larguraCaixa, alturaTotal + 2, 0x99140824);
        }
        if (bordaRoxa) {
            graphics.fill(-5, -5, larguraCaixa + 1, -4, corBordaAtual);
            graphics.fill(-5, alturaTotal + 2, larguraCaixa + 1, alturaTotal + 3, corBordaAtual);
            graphics.fill(-5, -5, -4, alturaTotal + 3, corBordaAtual);
            graphics.fill(larguraCaixa, -5, larguraCaixa + 1, alturaTotal + 3, corBordaAtual);
        }

        int atualY = 0;
        for (String linha : linhas) {
            graphics.text(client.font, linha, 0, atualY, 0xFFFFFFFF, true);
            atualY += 11;
        }

        graphics.pose().popMatrix();
    }

    private static void renderizarSlotsArmadura(GuiGraphicsExtractor graphics, Minecraft client, Player player) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int larguraTela = client.getWindow().getGuiScaledWidth();
        int alturaTela = client.getWindow().getGuiScaledHeight();

        int baseX;
        int baseY;
        boolean horizontal = (ladoArmadura == 0 || ladoArmadura == 1);

        if (ladoArmadura == 0) {
            baseX = (larguraTela / 2) - 91 - 88;
            baseY = alturaTela - 22;
        } else if (ladoArmadura == 1) {
            baseX = (larguraTela / 2) + 91 + 8;
            baseY = alturaTela - 22;
        } else if (ladoArmadura == 2) {
            baseX = 6;
            baseY = (alturaTela / 2) - 44;
        } else {
            baseX = larguraTela - 48;
            baseY = (alturaTela / 2) - 44;
        }

        for (int i = 0; i < slots.length; i++) {
            int slotX = horizontal ? baseX + (i * 21) : baseX;
            int slotY = horizontal ? baseY : baseY + (i * 22);

            graphics.fill(slotX, slotY, slotX + 20, slotY + 20, 0xAA180A2E);
            graphics.fill(slotX, slotY, slotX + 20, slotY + 1, 0xFF8A2BE2);
            graphics.fill(slotX, slotY + 19, slotX + 20, slotY + 20, 0xFF8A2BE2);
            graphics.fill(slotX, slotY, slotX + 1, slotY + 20, 0xFF8A2BE2);
            graphics.fill(slotX + 19, slotY, slotX + 20, slotY + 20, 0xFF8A2BE2);

            ItemStack peca = player.getItemBySlot(slots[i]);
            if (!peca.isEmpty()) {
                graphics.item(peca, slotX + 2, slotY + 2);

                if (peca.isDamageableItem()) {
                    int max = peca.getMaxDamage();
                    int restante = max - peca.getDamageValue();
                    float porcentagem = (float) restante / (float) max;

                    String corDur = (porcentagem <= 0.25f) ? "§c" : (porcentagem <= 0.50f ? "§e" : "§a");
                    String textoDur = corDur + restante;

                    graphics.pose().pushMatrix();
                    if (horizontal) {
                        graphics.pose().translate((float) (slotX + 1), (float) (slotY - 8));
                        graphics.pose().scale(0.75f, 0.75f);
                        graphics.text(client.font, textoDur, 0, 0, 0xFFFFFFFF, true);
                    } else {
                        graphics.pose().translate((float) (slotX + 22), (float) (slotY + 6));
                        graphics.pose().scale(0.85f, 0.85f);
                        graphics.text(client.font, textoDur, 0, 0, 0xFFFFFFFF, true);
                    }
                    graphics.pose().popMatrix();

                    if (porcentagem <= 0.25f || restante <= 80) {
                        graphics.pose().pushMatrix();
                        graphics.pose().translate((float) (slotX + 14), (float) (slotY + 1));
                        graphics.text(client.font, "§c§l!", 0, 0, 0xFFFF0000, true);
                        graphics.pose().popMatrix();
                    }
                }
            }
        }
    }

    private static int pegarPing(Minecraft client, Player player) {
        if (client.getConnection() != null) {
            PlayerInfo info = client.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) {
                return info.getLatency();
            }
        }
        return 0;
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
