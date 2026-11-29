package dev.noxclient.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Cosmetics shop was removed with the first-party cosmetic modules. */
public class ShopScreen extends Screen {
    public ShopScreen() { this(null); }
    public ShopScreen(Screen parent) { super(Component.literal("NOX Shop")); }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float dt) {
        super.extractRenderState(g,mx,my,dt);
        Gui.textCenter(g,font,"Cosmetics are not part of the competitor rebuild",width/2,height/2-8,0xFFE8E8F0);
        Gui.textCenter(g,font,"NOX is now focused on DonutSMP intel, combat and automation",width/2,height/2+8,0xFF9A9AAE);
    }
}
