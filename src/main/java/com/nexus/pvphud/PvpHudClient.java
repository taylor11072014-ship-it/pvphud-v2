package com.nexus.pvphud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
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
        teclaAbrirPainel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.pvphud.abrir_painel",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_RSHIFT,
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (teclaAbrirPainel.consumeClick()) {
                client.gui.setScreen(new PvpHudScreen());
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
        if (client.options == null) return;
        long agora = System.currentTimeMillis();

        boolean pressEsq = client.options.keyAttack.isDown();
        if (pressEsq && !estavaPressionandoEsq) {
            cliquesEsquerdo.add(agora);
        }
        estavaPressionandoEsq = pressEsq;

        boolean pressDir = client.options.keyUse.isDown();
        if (pressDir && !estavaPressionandoDir) {
            cliquesDireito.add(agora);
        }
        estavaPressionandoDir = pressDir;

        cliquesEsquerdo.removeIf(tempo -> agora - tempo > 1000L);
        cliquesDireito.removeIf(tempo -> agora - tempo > 1000L);
    }
