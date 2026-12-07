package dev.aether;

import net.minecraft.client.gui.DrawContext;

public class FPSDisplay extends Module {
    private final NumberSetting x = addSetting(new NumberSetting("X", "X", 10, 0, 2000, 1));
    private final NumberSetting y = addSetting(new NumberSetting("Y", "Y", 10, 0, 2000, 1));
    public FPSDisplay() { super("FPSDisplay", "Shows FPS", Category.RENDER); }
    @Override public void onHudRender(DrawContext context, float tickDelta) {
        context.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), x.getInt(), y.getInt(), 0xFF00CED1);
    }
}
