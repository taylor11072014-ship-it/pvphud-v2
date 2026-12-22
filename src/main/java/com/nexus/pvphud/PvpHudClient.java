package com.nexus.pvphud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class PvpHudClient implements ClientModInitializer {

    public static String nomeHud = "VORTEX CLIENT";
    public static String comandoChat = "/sell";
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

    public static boolean fullBright = false;
    public static boolean toggleSprint = false;
    public static boolean autoGg = false;

    public static boolean mostrarSlotsArmadura = true;
    public static boolean armaduraVertical = false;

    public static int posX = 10;
    public static int posY = 10;
    public static int armorX = -1;
    public static int armorY = -1;

    public static int indiceCor = 0;
    public static final String[] NOMES_CORES = {"Roxo Vortex", "Magenta Neon", "Ciano Cósmico", "Branco Puro", "Dourado"};
    public static final String[] CODIGOS_CORES = {"§5", "§d", "§b", "§f", "§6"};
    public static final int[] CORES_BORDA = {0xFF8A2BE2, 0xFFFF00FF, 0xFF00E5FF, 0xFFFFFFFF, 0xFFFFAA00};

    private static final int[] clicksEsq = new int[20];
    private static final int[] clicksDir = new int[20];
    private static int tickIndex = 0;
    private static int cpsEsqCache = 0;
    private static int cpsDirCache = 0;
    private static boolean prevEsq = false;
    private static boolean prevDir = false;

    private static int cTotens, cAncoras, cGlow, cPerolas, cObs, cCrystal, cGapple, cEgap, cXp;
    private static int tickContador = 0;
    private static long ultimoGg = 0L;
    private static double gammaAntigo = 1.0;

    public static KeyMapping teclaAbrirPainel;
    public static KeyMapping teclaComandoChat;

    @Override
    public void onInitializeClient() {
        carregarConfig();

        teclaAbrirPainel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.pvphud.abrir_painel",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_RSHIFT,
            KeyMapping.Category.MISC
        ));

        teclaComandoChat = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.pvphud.comando_chat",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_Z,
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (teclaAbrirPainel.consumeClick()) {
                client.gui.setScreen(new PvpHudScreen());
            }
            while (teclaComandoChat.consumeClick()) {
                enviarComandoChat(client, comandoChat);
            }
            atualizarLogicaLeve(client);
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!autoGg || overlay) return;
            String txt = message.getString().toLowerCase();
            long agora = System.currentTimeMillis();
            if (agora - ultimoGg > 5000L && (txt.contains("venceu a partida") || txt.contains("fim de jogo") || txt.contains("winner") || txt.contains("1st killer"))) {
                ultimoGg = agora;
                Minecraft client = Minecraft.getInstance();
                if (client.player != null) {
                    enviarComandoChat(client, "gg");
                }
            }
        });

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.parse("pvphud:counter"),
            PvpHudClient::renderizarHud
        );
    }

    public static void enviarComandoChat(Minecraft client, String texto) {
        if (client.player == null || texto == null || texto.isBlank()) return;
        String limpo = texto.trim();
        if (limpo.startsWith("/")) {
            client.player.connection.sendCommand(limpo.substring(1));
        } else {
            client.player.connection.sendChat(limpo);
        }
    }

    private static void atualizarLogicaLeve(Minecraft client) {
        if (client.options == null) return;

        boolean esq = client.options.keyAttack.isDown();
        boolean dir = client.options.keyUse.isDown();
        clicksEsq[tickIndex] = (esq && !prevEsq) ? 1 : 0;
        clicksDir[tickIndex] = (dir && !prevDir) ? 1 : 0;
        prevEsq = esq;
        prevDir = dir;
        tickIndex = (tickIndex + 1) % 20;

        int somaEsq = 0, somaDir = 0;
        for (int i = 0; i < 20; i++) {
            somaEsq += clicksEsq[i];
            somaDir += clicksDir[i];
        }
        cpsEsqCache = somaEsq;
        cpsDirCache = somaDir;

        if (client.player != null && toggleSprint && client.player.input != null && client.player.zza > 0) {
            client.player.setSprinting(true);
        }

        if (fullBright) {
            if (client.options.gamma().get() < 10.0) {
                gammaAntigo = client.options.gamma().get();
                client.options.gamma().set(15.0);
            }
        } else if (client.options.gamma().get() > 5.0) {
            client.options.gamma().set(gammaAntigo);
        }

        if (++tickContador >= 5) {
            tickContador = 0;
            atualizarCacheInventario(client.player);
        }
    }

    private static void atualizarCacheInventario(Player player) {
        if (player == null) return;
        int t = 0, a = 0, g = 0, p = 0, o = 0, c = 0, ga = 0, eg = 0, x = 0;
        int tam = player.getInventory().getContainerSize();
        for (int i = 0; i < tam; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.isEmpty()) continue;
            int qtd = s.getCount();
            if (s.is(Items.TOTEM_OF_UNDYING)) t += qtd;
            else if (s.is(Items.RESPAWN_ANCHOR)) a += qtd;
            else if (s.is(Items.GLOWSTONE)) g += qtd;
            else if (s.is(Items.ENDER_PEARL)) p += qtd;
            else if (s.is(Items.OBSIDIAN)) o += qtd;
            else if (s.is(Items.END_CRYSTAL)) c += qtd;
            else if (s.is(Items.GOLDEN_APPLE)) ga += qtd;
            else if (s.is(Items.ENCHANTED_GOLDEN_APPLE)) eg += qtd;
            else if (s.is(Items.EXPERIENCE_BOTTLE)) x += qtd;
        }
        cTotens = t; cAncoras = a; cGlow = g; cPerolas = p;
        cObs = o; cCrystal = c; cGapple = ga; cEgap = eg; cXp = x;
    }
    public static void aplicarFpsBoost(Minecraft client) {
        if (client.options == null) return;
        client.options.particles().set(net.minecraft.server.level.ParticleStatus.MINIMAL);
        client.options.entityShadows().set(false);
        client.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        client.options.bobView().set(false);
        client.options.entityDistanceScaling().set(0.5);
        System.gc();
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
        if (mostrarFps) linhas.add(tema + "FPS: §f" + client.getFps());
        if (mostrarPing) linhas.add(tema + "Ping: §f" + pegarPing(client, player) + " ms");
        if (mostrarCps) linhas.add(tema + "CPS: §f" + cpsEsqCache + " §7| §f" + cpsDirCache);
        if (mostrarCoords) {
            linhas.add(tema + "XYZ: §f" + (int) Math.floor(player.getX()) + " " + (int) Math.floor(player.getY()) + " " + (int) Math.floor(player.getZ()));
        }
        if (mostrarTotens) {
            String corTotem = (cTotens >= 4) ? "§a" : (cTotens >= 2 ? "§e" : "§c");
            linhas.add(tema + "Totens: " + corTotem + cTotens);
        }
        if (mostrarAncoras) linhas.add(tema + "Âncoras: §f" + cAncoras);
        if (mostrarGlowstone) linhas.add(tema + "Glowstone: §f" + cGlow);
        if (mostrarObs) linhas.add(tema + "Obsidiana: §f" + cObs);
        if (mostrarCrystal) linhas.add(tema + "Cristais: §f" + cCrystal);
        if (mostrarPerolas) linhas.add(tema + "Pérolas: §f" + cPerolas);
        if (mostrarGapple) linhas.add(tema + "Gapple: §f" + cGapple);
        if (mostrarEgap) linhas.add(tema + "E-Gapple: §f" + cEgap);
        if (mostrarXp) linhas.add(tema + "Frascos XP: §f" + cXp);

        if (linhas.isEmpty()) return;

        int maiorLargura = 60;
        for (String linha : linhas) {
            int w = client.font.width(linha);
            if (w > maiorLargura) maiorLargura = w;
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

        if (armorX < 0 || armorY < 0) {
            armorX = (larguraTela / 2) - 91 - 88;
            armorY = alturaTela - 22;
        }

        for (int i = 0; i < slots.length; i++) {
            int slotX = armaduraVertical ? armorX : armorX + (i * 21);
            int slotY = armaduraVertical ? armorY + (i * 22) : armorY;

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
                    float pct = (float) restante / (float) max;
                    String corDur = (pct <= 0.25f) ? "§c" : (pct <= 0.50f ? "§e" : "§a");

                    graphics.pose().pushMatrix();
                    if (armaduraVertical) {
                        graphics.pose().translate((float) (slotX + 22), (float) (slotY + 6));
                        graphics.pose().scale(0.85f, 0.85f);
                        graphics.text(client.font, corDur + restante, 0, 0, 0xFFFFFFFF, true);
                    } else {
                        graphics.pose().translate((float) (slotX + 1), (float) (slotY - 8));
                        graphics.pose().scale(0.75f, 0.75f);
                        graphics.text(client.font, corDur + restante, 0, 0, 0xFFFFFFFF, true);
                    }
                    graphics.pose().popMatrix();

                    if (pct <= 0.25f || restante <= 80) {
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
            if (info != null) return info.getLatency();
        }
        return 0;
    }

    public static void salvarConfig() {
        try {
            Path arq = FabricLoader.getInstance().getConfigDir().resolve("vortexclient.properties");
            Properties p = new Properties();
            p.setProperty("nomeHud", nomeHud);
            p.setProperty("comandoChat", comandoChat);
            p.setProperty("hudAtivo", String.valueOf(hudAtivo));
            p.setProperty("mostrarTitulo", String.valueOf(mostrarTitulo));
            p.setProperty("fundoEscuro", String.valueOf(fundoEscuro));
            p.setProperty("bordaRoxa", String.valueOf(bordaRoxa));
            p.setProperty("escalaTexto", String.valueOf(escalaTexto));
            p.setProperty("indiceCor", String.valueOf(indiceCor));
            p.setProperty("posX", String.valueOf(posX));
            p.setProperty("posY", String.valueOf(posY));
            p.setProperty("armorX", String.valueOf(armorX));
            p.setProperty("armorY", String.valueOf(armorY));
            p.setProperty("armaduraVertical", String.valueOf(armaduraVertical));
            p.setProperty("fullBright", String.valueOf(fullBright));
            p.setProperty("toggleSprint", String.valueOf(toggleSprint));
            p.setProperty("autoGg", String.valueOf(autoGg));
            p.store(Files.newOutputStream(arq), "Vortex Client Config");
        } catch (Exception ignored) {}
    }

    public static void carregarConfig() {
        try {
            Path arq = FabricLoader.getInstance().getConfigDir().resolve("vortexclient.properties");
            if (!Files.exists(arq)) return;
            Properties p = new Properties();
            p.load(Files.newInputStream(arq));
            nomeHud = p.getProperty("nomeHud", nomeHud);
            comandoChat = p.getProperty("comandoChat", comandoChat);
            hudAtivo = Boolean.parseBoolean(p.getProperty("hudAtivo", "true"));
            mostrarTitulo = Boolean.parseBoolean(p.getProperty("mostrarTitulo", "true"));
            fundoEscuro = Boolean.parseBoolean(p.getProperty("fundoEscuro", "true"));
            bordaRoxa = Boolean.parseBoolean(p.getProperty("bordaRoxa", "true"));
            escalaTexto = Float.parseFloat(p.getProperty("escalaTexto", "1.0"));
            indiceCor = Integer.parseInt(p.getProperty("indiceCor", "0"));
            posX = Integer.parseInt(p.getProperty("posX", "10"));
            posY = Integer.parseInt(p.getProperty("posY", "10"));
            armorX = Integer.parseInt(p.getProperty("armorX", "-1"));
            armorY = Integer.parseInt(p.getProperty("armorY", "-1"));
            armaduraVertical = Boolean.parseBoolean(p.getProperty("armaduraVertical", "false"));
            fullBright = Boolean.parseBoolean(p.getProperty("fullBright", "false"));
            toggleSprint = Boolean.parseBoolean(p.getProperty("toggleSprint", "false"));
            autoGg = Boolean.parseBoolean(p.getProperty("autoGg", "false"));
        } catch (Exception ignored) {}
    }
}
