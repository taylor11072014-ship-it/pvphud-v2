package com.nexus.pvphud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class PvpHudScreen extends Screen {

    private EditBox campoNomeHud;
    private EditBox campoComandoChat;
    private int arrastando = 0;
    private int offsetX = 0;
    private int offsetY = 0;

    public PvpHudScreen() {
        super(Component.literal("Vortex Client - Configurações"));
    }

    @Override
    protected void init() {
        int centroX = this.width / 2;
        int inicioY = 34;

        this.campoNomeHud = new EditBox(this.font, centroX - 155, inicioY, 150, 18, Component.literal("Nome do HUD"));
        this.campoNomeHud.setMaxLength(24);
        this.campoNomeHud.setValue(PvpHudClient.nomeHud);
        this.campoNomeHud.setResponder(novo -> PvpHudClient.nomeHud = novo);
        this.addRenderableWidget(this.campoNomeHud);

        this.campoComandoChat = new EditBox(this.font, centroX + 5, inicioY, 150, 18, Component.literal("Comando Tecla Z"));
        this.campoComandoChat.setMaxLength(60);
        this.campoComandoChat.setValue(PvpHudClient.comandoChat);
        this.campoComandoChat.setResponder(novo -> PvpHudClient.comandoChat = novo);
        this.addRenderableWidget(this.campoComandoChat);

        int yEsq = inicioY + 23;

        this.addRenderableWidget(Button.builder(
            Component.literal("HUD: " + simNao(PvpHudClient.hudAtivo) + " | Título: " + simNao(PvpHudClient.mostrarTitulo)),
            btn -> {
                if (PvpHudClient.hudAtivo && PvpHudClient.mostrarTitulo) PvpHudClient.mostrarTitulo = false;
                else if (PvpHudClient.hudAtivo) { PvpHudClient.hudAtivo = false; PvpHudClient.mostrarTitulo = true; }
                else { PvpHudClient.hudAtivo = true; PvpHudClient.mostrarTitulo = true; }
                btn.setMessage(Component.literal("HUD: " + simNao(PvpHudClient.hudAtivo) + " | Título: " + simNao(PvpHudClient.mostrarTitulo)));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]),
            btn -> {
                PvpHudClient.indiceCor = (PvpHudClient.indiceCor + 1) % PvpHudClient.NOMES_CORES.length;
                btn.setMessage(Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Tamanho: " + String.format("%.2fx", PvpHudClient.escalaTexto)),
            btn -> {
                PvpHudClient.escalaTexto += 0.25f;
                if (PvpHudClient.escalaTexto > 2.00f) PvpHudClient.escalaTexto = 0.50f;
                btn.setMessage(Component.literal("Tamanho: " + String.format("%.2fx", PvpHudClient.escalaTexto)));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Fundo: " + simNao(PvpHudClient.fundoEscuro) + " | Borda: " + simNao(PvpHudClient.bordaRoxa)),
            btn -> {
                if (PvpHudClient.fundoEscuro && PvpHudClient.bordaRoxa) PvpHudClient.bordaRoxa = false;
                else if (PvpHudClient.fundoEscuro) { PvpHudClient.fundoEscuro = false; PvpHudClient.bordaRoxa = true; }
                else { PvpHudClient.fundoEscuro = true; PvpHudClient.bordaRoxa = true; }
                btn.setMessage(Component.literal("Fundo: " + simNao(PvpHudClient.fundoEscuro) + " | Borda: " + simNao(PvpHudClient.bordaRoxa)));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Armadura: " + simNao(PvpHudClient.mostrarSlotsArmadura) + (PvpHudClient.armaduraVertical ? " (Vert)" : " (Horiz)")),
            btn -> {
                if (PvpHudClient.mostrarSlotsArmadura && !PvpHudClient.armaduraVertical) PvpHudClient.armaduraVertical = true;
                else if (PvpHudClient.mostrarSlotsArmadura) { PvpHudClient.mostrarSlotsArmadura = false; PvpHudClient.armaduraVertical = false; }
                else { PvpHudClient.mostrarSlotsArmadura = true; PvpHudClient.armaduraVertical = false; }
                btn.setMessage(Component.literal("Armadura: " + simNao(PvpHudClient.mostrarSlotsArmadura) + (PvpHudClient.armaduraVertical ? " (Vert)" : " (Horiz)")));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("FullBright: " + simNao(PvpHudClient.fullBright)),
            btn -> {
                PvpHudClient.fullBright = !PvpHudClient.fullBright;
                btn.setMessage(Component.literal("FullBright: " + simNao(PvpHudClient.fullBright)));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());

        yEsq += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Sprint: " + simNao(PvpHudClient.toggleSprint) + " | AutoGG: " + simNao(PvpHudClient.autoGg)),
            btn -> {
                if (PvpHudClient.toggleSprint && PvpHudClient.autoGg) PvpHudClient.autoGg = false;
                else if (PvpHudClient.toggleSprint) { PvpHudClient.toggleSprint = false; PvpHudClient.autoGg = true; }
                else { PvpHudClient.toggleSprint = true; PvpHudClient.autoGg = true; }
                btn.setMessage(Component.literal("Sprint: " + simNao(PvpHudClient.toggleSprint) + " | AutoGG: " + simNao(PvpHudClient.autoGg)));
            }
        ).bounds(centroX - 155, yEsq, 150, 19).build());
        int yDir = inicioY + 23;

        this.addRenderableWidget(Button.builder(
            Component.literal("FPS: " + simNao(PvpHudClient.mostrarFps) + " | Ping: " + simNao(PvpHudClient.mostrarPing)),
            btn -> {
                if (PvpHudClient.mostrarFps && PvpHudClient.mostrarPing) PvpHudClient.mostrarPing = false;
                else if (PvpHudClient.mostrarFps) { PvpHudClient.mostrarFps = false; PvpHudClient.mostrarPing = true; }
                else if (PvpHudClient.mostrarPing) PvpHudClient.mostrarPing = false;
                else { PvpHudClient.mostrarFps = true; PvpHudClient.mostrarPing = true; }
                btn.setMessage(Component.literal("FPS: " + simNao(PvpHudClient.mostrarFps) + " | Ping: " + simNao(PvpHudClient.mostrarPing)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Coords: " + simNao(PvpHudClient.mostrarCoords) + " | CPS: " + simNao(PvpHudClient.mostrarCps)),
            btn -> {
                if (PvpHudClient.mostrarCoords && PvpHudClient.mostrarCps) PvpHudClient.mostrarCps = false;
                else if (PvpHudClient.mostrarCoords) { PvpHudClient.mostrarCoords = false; PvpHudClient.mostrarCps = true; }
                else if (PvpHudClient.mostrarCps) PvpHudClient.mostrarCps = false;
                else { PvpHudClient.mostrarCoords = true; PvpHudClient.mostrarCps = true; }
                btn.setMessage(Component.literal("Coords: " + simNao(PvpHudClient.mostrarCoords) + " | CPS: " + simNao(PvpHudClient.mostrarCps)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Totens: " + simNao(PvpHudClient.mostrarTotens)),
            btn -> {
                PvpHudClient.mostrarTotens = !PvpHudClient.mostrarTotens;
                btn.setMessage(Component.literal("Totens: " + simNao(PvpHudClient.mostrarTotens)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Âncora: " + simNao(PvpHudClient.mostrarAncoras) + " | Glow: " + simNao(PvpHudClient.mostrarGlowstone)),
            btn -> {
                PvpHudClient.mostrarAncoras = !PvpHudClient.mostrarAncoras;
                PvpHudClient.mostrarGlowstone = PvpHudClient.mostrarAncoras;
                btn.setMessage(Component.literal("Âncora: " + simNao(PvpHudClient.mostrarAncoras) + " | Glow: " + simNao(PvpHudClient.mostrarGlowstone)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Obs: " + simNao(PvpHudClient.mostrarObs) + " | Crystal: " + simNao(PvpHudClient.mostrarCrystal)),
            btn -> {
                PvpHudClient.mostrarObs = !PvpHudClient.mostrarObs;
                PvpHudClient.mostrarCrystal = PvpHudClient.mostrarObs;
                btn.setMessage(Component.literal("Obs: " + simNao(PvpHudClient.mostrarObs) + " | Crystal: " + simNao(PvpHudClient.mostrarCrystal)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Gapple: " + simNao(PvpHudClient.mostrarGapple) + " | E-Gap: " + simNao(PvpHudClient.mostrarEgap)),
            btn -> {
                PvpHudClient.mostrarGapple = !PvpHudClient.mostrarGapple;
                PvpHudClient.mostrarEgap = PvpHudClient.mostrarGapple;
                btn.setMessage(Component.literal("Gapple: " + simNao(PvpHudClient.mostrarGapple) + " | E-Gap: " + simNao(PvpHudClient.mostrarEgap)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        yDir += 21;
        this.addRenderableWidget(Button.builder(
            Component.literal("Pérola: " + simNao(PvpHudClient.mostrarPerolas) + " | XP: " + simNao(PvpHudClient.mostrarXp)),
            btn -> {
                PvpHudClient.mostrarPerolas = !PvpHudClient.mostrarPerolas;
                PvpHudClient.mostrarXp = PvpHudClient.mostrarPerolas;
                btn.setMessage(Component.literal("Pérola: " + simNao(PvpHudClient.mostrarPerolas) + " | XP: " + simNao(PvpHudClient.mostrarXp)));
            }
        ).bounds(centroX + 5, yDir, 150, 19).build());

        int yRodape = yEsq + 23;

        this.addRenderableWidget(Button.builder(
            Component.literal("§b§lFPS Boost Máximo"),
            btn -> {
                PvpHudClient.aplicarFpsBoost(Minecraft.getInstance());
                btn.setMessage(Component.literal("§a§lFPS Otimizado!"));
            }
        ).bounds(centroX - 155, yRodape, 150, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("§d§lSalvar e Fechar"),
            btn -> this.onClose()
        ).bounds(centroX + 5, yRodape, 150, 20).build());
    }

    private String simNao(boolean valor) {
        return valor ? "§aSim" : "§cNão";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mouseX = event.x();
            double mouseY = event.y();
            if (mouseX >= PvpHudClient.posX - 5 && mouseX <= PvpHudClient.posX + 110 &&
                mouseY >= PvpHudClient.posY - 5 && mouseY <= PvpHudClient.posY + 140) {
                this.arrastando = 1;
                this.offsetX = (int) mouseX - PvpHudClient.posX;
                this.offsetY = (int) mouseY - PvpHudClient.posY;
                return true;
            }
            int larguraArmor = PvpHudClient.armaduraVertical ? 24 : 86;
            int alturaArmor = PvpHudClient.armaduraVertical ? 88 : 24;
            if (PvpHudClient.mostrarSlotsArmadura &&
                mouseX >= PvpHudClient.armorX && mouseX <= PvpHudClient.armorX + larguraArmor &&
                mouseY >= PvpHudClient.armorY && mouseY <= PvpHudClient.armorY + alturaArmor) {
                this.arrastando = 2;
                this.offsetX = (int) mouseX - PvpHudClient.armorX;
                this.offsetY = (int) mouseY - PvpHudClient.armorY;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.arrastando == 1) {
            PvpHudClient.posX = Math.max(4, (int) event.x() - this.offsetX);
            PvpHudClient.posY = Math.max(4, (int) event.y() - this.offsetY);
            return true;
        } else if (this.arrastando == 2) {
            PvpHudClient.armorX = Math.max(2, (int) event.x() - this.offsetX);
            PvpHudClient.armorY = Math.max(2, (int) event.y() - this.offsetY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.arrastando = 0;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        PvpHudClient.salvarConfig();
        super.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int centroX = this.width / 2;

        graphics.fill(centroX - 170, 12, centroX + 170, 232, 0xDD130722);
        graphics.fill(centroX - 171, 11, centroX + 171, 12, 0xFF9D4EDD);
        graphics.fill(centroX - 171, 232, centroX + 171, 233, 0xFF9D4EDD);
        graphics.fill(centroX - 171, 11, centroX - 170, 233, 0xFF9D4EDD);
        graphics.fill(centroX + 170, 11, centroX + 171, 233, 0xFF9D4EDD);

        graphics.fill(centroX - 170, 12, centroX + 170, 28, 0xFF3C096C);
        String titulo = "§d§lVORTEX CLIENT §7- Arraste o HUD com o mouse";
        graphics.text(this.font, titulo, centroX - (this.font.width(titulo) / 2), 16, 0xFFFFFFFF, true);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
