package com.nexus.pvphud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PvpHudScreen extends Screen {

    public PvpHudScreen() {
        super(Component.literal("Configuração PVP HUD"));
    }

    @Override
    protected void init() {
        int centroX = this.width / 2;
        int inicioY = 42;

        // Coluna Esquerda (Ativar/Desativar itens)
        this.addRenderableWidget(Button.builder(textoBool("HUD Geral", PvpHudClient.hudAtivo), b -> {
            PvpHudClient.hudAtivo = !PvpHudClient.hudAtivo;
            b.setMessage(textoBool("HUD Geral", PvpHudClient.hudAtivo));
        }).bounds(centroX - 155, inicioY, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Totens", PvpHudClient.mostrarTotens), b -> {
            PvpHudClient.mostrarTotens = !PvpHudClient.mostrarTotens;
            b.setMessage(textoBool("Totens", PvpHudClient.mostrarTotens));
        }).bounds(centroX - 155, inicioY + 24, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Âncoras", PvpHudClient.mostrarAncoras), b -> {
            PvpHudClient.mostrarAncoras = !PvpHudClient.mostrarAncoras;
            b.setMessage(textoBool("Âncoras", PvpHudClient.mostrarAncoras));
        }).bounds(centroX - 155, inicioY + 48, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Glowstone", PvpHudClient.mostrarGlowstone), b -> {
            PvpHudClient.mostrarGlowstone = !PvpHudClient.mostrarGlowstone;
            b.setMessage(textoBool("Glowstone", PvpHudClient.mostrarGlowstone));
        }).bounds(centroX - 155, inicioY + 72, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Pérolas", PvpHudClient.mostrarPerolas), b -> {
            PvpHudClient.mostrarPerolas = !PvpHudClient.mostrarPerolas;
            b.setMessage(textoBool("Pérolas", PvpHudClient.mostrarPerolas));
        }).bounds(centroX - 155, inicioY + 96, 150, 20).build());

        // Coluna Direita (Mais itens, Cor e Posição)
        this.addRenderableWidget(Button.builder(textoBool("Maçãs", PvpHudClient.mostrarMacas), b -> {
            PvpHudClient.mostrarMacas = !PvpHudClient.mostrarMacas;
            b.setMessage(textoBool("Maçãs", PvpHudClient.mostrarMacas));
        }).bounds(centroX + 5, inicioY, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Frascos XP", PvpHudClient.mostrarXp), b -> {
            PvpHudClient.mostrarXp = !PvpHudClient.mostrarXp;
            b.setMessage(textoBool("Frascos XP", PvpHudClient.mostrarXp));
        }).bounds(centroX + 5, inicioY + 24, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Armadura", PvpHudClient.mostrarArmadura), b -> {
            PvpHudClient.mostrarArmadura = !PvpHudClient.mostrarArmadura;
            b.setMessage(textoBool("Armadura", PvpHudClient.mostrarArmadura));
        }).bounds(centroX + 5, inicioY + 48, 150, 20).build());

        this.addRenderableWidget(Button.builder(textoBool("Fundo Escuro", PvpHudClient.fundoEscuro), b -> {
            PvpHudClient.fundoEscuro = !PvpHudClient.fundoEscuro;
            b.setMessage(textoBool("Fundo Escuro", PvpHudClient.fundoEscuro));
        }).bounds(centroX + 5, inicioY + 72, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]), b -> {
            PvpHudClient.indiceCor = (PvpHudClient.indiceCor + 1) % PvpHudClient.NOMES_CORES.length;
            b.setMessage(Component.literal("Cor: " + PvpHudClient.NOMES_CORES[PvpHudClient.indiceCor]));
        }).bounds(centroX + 5, inicioY + 96, 150, 20).build());

        // Controles de Posição X e Y
        this.addRenderableWidget(Button.builder(Component.literal("◀ Esquerda"), b -> PvpHudClient.posX = Math.max(0, PvpHudClient.posX - 10))
            .bounds(centroX - 155, inicioY + 126, 73, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Direita ▶"), b -> PvpHudClient.posX += 10)
            .bounds(centroX - 78, inicioY + 126, 73, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("▲ Cima"), b -> PvpHudClient.posY = Math.max(0, PvpHudClient.posY - 10))
            .bounds(centroX + 5, inicioY + 126, 73, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("▼ Baixo"), b -> PvpHudClient.posY += 10)
            .bounds(centroX + 82, inicioY + 126, 73, 20).build());

        // Botão Fechar
        this.addRenderableWidget(Button.builder(Component.literal("Concluído"), b -> this.onClose())
            .bounds(centroX - 75, inicioY + 154, 150, 20).build());
    }

    private Component textoBool(String nome, boolean estado) {
        return Component.literal(nome + ": " + (estado ? "§aON" : "§cOFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int centroX = this.width / 2;

        // Título no topo
        graphics.centeredText(this.font, "§d§l⚡ PAINEL PVP HUD ⚡", centroX, 18, 0xFFFFFFFF);

        // Caixa de Créditos no rodapé
        int boxY = 224;
        graphics.fill(centroX - 155, boxY, centroX + 155, boxY + 28, 0x99000000);
        graphics.centeredText(this.font, "§d§lCRÉDITOS", centroX, boxY + 4, 0xFFFFFFFF);
        graphics.centeredText(this.font, "§7Criado por: §f§ltaylor §8| §cYouTube: §f@taylorU_U", centroX, boxY + 16, 0xFFFFFFFF);
    }
}
