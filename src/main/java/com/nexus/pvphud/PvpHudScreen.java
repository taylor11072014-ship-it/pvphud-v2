package com.nexus.pvphud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PvpHudScreen extends Screen {

    private EditBox campoNomeHud;

    public PvpHudScreen() {
        super(Component.literal("Vortex Client - Configurações"));
    }

    @Override
    protected void init() {
        int centroX = this.width / 2;
        int inicioY = 36;

        this.campoNomeHud = new EditBox(this.font, centroX - 155, inicioY, 150, 20, Component.literal("Nome do HUD"));
        this.campoNomeHud.setMaxLength(24);
        this.campoNomeHud.setValue(PvpHudClient.nomeHud);
        this.campoNomeHud.setResponder(novoTexto -> PvpHudClient.nomeHud = novoTexto);
        this.addRenderableWidget(this.campoNomeHud);

        this.addRenderableWidget(Button.builder(
            Component.literal("Título: " + simNao(PvpHudClient.mostrarTitulo)),
            btn -> {
                PvpHudClient.mostrarTitulo = !PvpHudClient.mostrarTitulo;
                btn.setMessage(Component.literal("Título: " + simNao(PvpHudClient.mostrarTitulo)));
            }
        ).bounds(centroX + 5, inicioY, 150, 20).build());

        int yEsq = inicioY + 26;

        this.addRenderableWidget(Button.builder(
            Component.literal("HUD Geral: " + simNao(PvpHudClient.hudAtivo)),
            btn -> {
                PvpHudClient.hudAtivo = !PvpHudClient.hudAtivo;
                btn.setMessage(Component.literal("HUD Geral: " + simNao(PvpHudClient.hudAtivo)));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]),
            btn -> {
                PvpHudClient.indiceCor = (PvpHudClient.indiceCor + 1) % PvpHudClient.NOMES_CORES.length;
                btn.setMessage(Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Tamanho: " + String.format("%.2fx", PvpHudClient.escalaTexto)),
            btn -> {
                PvpHudClient.escalaTexto += 0.25f;
                if (PvpHudClient.escalaTexto > 1.75f) {
                    PvpHudClient.escalaTexto = 0.75f;
                }
                btn.setMessage(Component.literal("Tamanho: " + String.format("%.2fx", PvpHudClient.escalaTexto)));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Fundo Escuro: " + simNao(PvpHudClient.fundoEscuro)),
            btn -> {
                PvpHudClient.fundoEscuro = !PvpHudClient.fundoEscuro;
                btn.setMessage(Component.literal("Fundo Escuro: " + simNao(PvpHudClient.fundoEscuro)));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Borda Neon: " + simNao(PvpHudClient.bordaRoxa)),
            btn -> {
                PvpHudClient.bordaRoxa = !PvpHudClient.bordaRoxa;
                btn.setMessage(Component.literal("Borda Neon: " + simNao(PvpHudClient.bordaRoxa)));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Slots Armadura: " + simNao(PvpHudClient.mostrarSlotsArmadura)),
            btn -> {
                PvpHudClient.mostrarSlotsArmadura = !PvpHudClient.mostrarSlotsArmadura;
                btn.setMessage(Component.literal("Slots Armadura: " + simNao(PvpHudClient.mostrarSlotsArmadura)));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());

        yEsq += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Lado: " + PvpHudClient.NOMES_LADOS_ARMADURA[PvpHudClient.ladoArmadura]),
            btn -> {
                PvpHudClient.ladoArmadura = (PvpHudClient.ladoArmadura + 1) % PvpHudClient.NOMES_LADOS_ARMADURA.length;
                btn.setMessage(Component.literal("Lado: " + PvpHudClient.NOMES_LADOS_ARMADURA[PvpHudClient.ladoArmadura]));
            }
        ).bounds(centroX - 155, yEsq, 150, 20).build());
        int yDir = inicioY + 26;

        this.addRenderableWidget(Button.builder(
            Component.literal("FPS: " + simNao(PvpHudClient.mostrarFps) + " | Ping: " + simNao(PvpHudClient.mostrarPing)),
            btn -> {
                if (PvpHudClient.mostrarFps && PvpHudClient.mostrarPing) {
                    PvpHudClient.mostrarPing = false;
                } else if (PvpHudClient.mostrarFps) {
                    PvpHudClient.mostrarFps = false;
                    PvpHudClient.mostrarPing = true;
                } else if (PvpHudClient.mostrarPing) {
                    PvpHudClient.mostrarPing = false;
                } else {
                    PvpHudClient.mostrarFps = true;
                    PvpHudClient.mostrarPing = true;
                }
                btn.setMessage(Component.literal("FPS: " + simNao(PvpHudClient.mostrarFps) + " | Ping: " + simNao(PvpHudClient.mostrarPing)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Coords: " + simNao(PvpHudClient.mostrarCoords) + " | CPS: " + simNao(PvpHudClient.mostrarCps)),
            btn -> {
                if (PvpHudClient.mostrarCoords && PvpHudClient.mostrarCps) {
                    PvpHudClient.mostrarCps = false;
                } else if (PvpHudClient.mostrarCoords) {
                    PvpHudClient.mostrarCoords = false;
                    PvpHudClient.mostrarCps = true;
                } else if (PvpHudClient.mostrarCps) {
                    PvpHudClient.mostrarCps = false;
                } else {
                    PvpHudClient.mostrarCoords = true;
                    PvpHudClient.mostrarCps = true;
                }
                btn.setMessage(Component.literal("Coords: " + simNao(PvpHudClient.mostrarCoords) + " | CPS: " + simNao(PvpHudClient.mostrarCps)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Totens: " + simNao(PvpHudClient.mostrarTotens)),
            btn -> {
                PvpHudClient.mostrarTotens = !PvpHudClient.mostrarTotens;
                btn.setMessage(Component.literal("Totens: " + simNao(PvpHudClient.mostrarTotens)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Âncora: " + simNao(PvpHudClient.mostrarAncoras) + " | Glow: " + simNao(PvpHudClient.mostrarGlowstone)),
            btn -> {
                PvpHudClient.mostrarAncoras = !PvpHudClient.mostrarAncoras;
                PvpHudClient.mostrarGlowstone = PvpHudClient.mostrarAncoras;
                btn.setMessage(Component.literal("Âncora: " + simNao(PvpHudClient.mostrarAncoras) + " | Glow: " + simNao(PvpHudClient.mostrarGlowstone)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Obs: " + simNao(PvpHudClient.mostrarObs) + " | Crystal: " + simNao(PvpHudClient.mostrarCrystal)),
            btn -> {
                PvpHudClient.mostrarObs = !PvpHudClient.mostrarObs;
                PvpHudClient.mostrarCrystal = PvpHudClient.mostrarObs;
                btn.setMessage(Component.literal("Obs: " + simNao(PvpHudClient.mostrarObs) + " | Crystal: " + simNao(PvpHudClient.mostrarCrystal)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Gapple: " + simNao(PvpHudClient.mostrarGapple) + " | E-Gap: " + simNao(PvpHudClient.mostrarEgap)),
            btn -> {
                PvpHudClient.mostrarGapple = !PvpHudClient.mostrarGapple;
                PvpHudClient.mostrarEgap = PvpHudClient.mostrarGapple;
                btn.setMessage(Component.literal("Gapple: " + simNao(PvpHudClient.mostrarGapple) + " | E-Gap: " + simNao(PvpHudClient.mostrarEgap)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        yDir += 22;
        this.addRenderableWidget(Button.builder(
            Component.literal("Pérola: " + simNao(PvpHudClient.mostrarPerolas) + " | XP: " + simNao(PvpHudClient.mostrarXp)),
            btn -> {
                PvpHudClient.mostrarPerolas = !PvpHudClient.mostrarPerolas;
                PvpHudClient.mostrarXp = PvpHudClient.mostrarPerolas;
                btn.setMessage(Component.literal("Pérola: " + simNao(PvpHudClient.mostrarPerolas) + " | XP: " + simNao(PvpHudClient.mostrarXp)));
            }
        ).bounds(centroX + 5, yDir, 150, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("§dConcluir e Voltar ao Jogo"),
            btn -> this.onClose()
        ).bounds(centroX - 100, yEsq + 28, 200, 20).build());
    }

    private String simNao(boolean valor) {
        return valor ? "§aSim" : "§cNão";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int centroX = this.width / 2;

        graphics.fill(centroX - 170, 14, centroX + 170, 245, 0xDD130722);
        graphics.fill(centroX - 171, 13, centroX + 171, 14, 0xFF9D4EDD);
        graphics.fill(centroX - 171, 245, centroX + 171, 246, 0xFF9D4EDD);
        graphics.fill(centroX - 171, 13, centroX - 170, 246, 0xFF9D4EDD);
        graphics.fill(centroX + 170, 13, centroX + 171, 246, 0xFF9D4EDD);

        graphics.fill(centroX - 170, 14, centroX + 170, 30, 0xFF3C096C);
        String titulo = "§d§lVORTEX CLIENT §7- Painel HUD";
        graphics.text(this.font, titulo, centroX - (this.font.width(titulo) / 2), 18, 0xFFFFFFFF, true);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
