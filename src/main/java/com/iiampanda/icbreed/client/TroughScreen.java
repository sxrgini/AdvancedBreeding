package com.iiampanda.icbreed.client;

import com.iiampanda.icbreed.block.TroughMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Six food slots, nothing else. */
public class TroughScreen extends AbstractContainerScreen<TroughMenu> {
    private static final Identifier BG = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public TroughScreen(TroughMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 131);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, BG, x, y, 0.0F, 0.0F, this.imageWidth, 35, 256, 256);
        g.blit(RenderPipelines.GUI_TEXTURED, BG, x, y + 35, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
        g.fill(x + 7 + 6 * 18, y + 17, x + 7 + 9 * 18, y + 35, 0xFFC6C6C6);
    }
}
