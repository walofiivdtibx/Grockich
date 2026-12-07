import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private final Map<Category, Panel> panels = new HashMap<>();
    private static final int W = 120;
    private static final int H = 16;

    public ClickGuiScreen() {
        super(Text.literal("Aether"));
        int x = 20;
        for (Category c : Category.values()) {
            panels.put(c, new Panel(c, x, 30));
            x += W + 10;
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);
        for (Panel p : panels.values()) p.render(ctx, mx, my);
        ctx.drawTextWithShadow(textRenderer, "AETHER", 5, height - 12, 0xFF00CED1);
        super.render(ctx, mx, my, delta);
    }

    @Override public boolean mouseClicked(double mx, double my, int btn) {
        for (Panel p : panels.values()) if (p.click(mx, my, btn)) return true;
        return super.mouseClicked(mx, my, btn);
    }

    @Override public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        for (Panel p : panels.values()) if (p.drag(mx, my)) return true;
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override public boolean mouseReleased(double mx, double my, int btn) {
        for (Panel p : panels.values()) p.dragging = false;
        return super.mouseReleased(mx, my, btn);
    }

    @Override public boolean shouldPause() { return false; }

    class Panel {
        Category cat;
        int x, y;
        boolean open = true, dragging;
        int offX, offY;

        Panel(Category cat, int x, int y) { this.cat = cat; this.x = x; this.y = y; }

        void render(DrawContext ctx, int mx, int my) {
            List<Module> mods = Aether.MODULE_MANAGER.getModulesByCategory(cat);
            ctx.fill(x, y, x + W, y + H, 0xFF1A1A1A);
            ctx.fill(x, y + H - 1, x + W, y + H, 0xFF00CED1);
            ctx.drawCenteredTextWithShadow(textRenderer, cat.getName(), x + W/2, y + 4, 0xFFFFFFFF);

            if (!open) return;
            int cy = y + H;
            for (Module m : mods) {
                boolean hov = mx >= x && mx <= x+W && my >= cy && my <= cy+H;
                ctx.fill(x, cy, x+W, cy+H, hov ? 0xFF333333 : 0xFF252525);
                ctx.drawTextWithShadow(textRenderer, m.getName(), x+4, cy+4, m.isEnabled() ? 0xFF00CED1 : 0xFF888888);
                cy += H;

                if (m.isEnabled()) {
                    for (Setting<?> s : m.getSettings()) {
                        ctx.fill(x, cy, x+W, cy+H, 0xFF1F1F1F);
                        String t = s.getName() + ": ";
                        if (s instanceof BooleanSetting b) t += b.getValue() ? "ON" : "OFF";
                        else if (s instanceof NumberSetting n) t += String.format("%.1f", n.getValue());
                        else if (s instanceof ModeSetting mo) t += mo.getValue();
                        ctx.drawTextWithShadow(textRenderer, t, x+6, cy+4, 0xFFAAAAAA);
                        cy += H;
                    }
                }
            }
        }

        boolean click(double mx, double my, int btn) {
            if (mx >= x && mx <= x+W && my >= y && my <= y+H) {
                if (btn == 1) { open = !open; return true; }
                if (btn == 0) { dragging = true; offX = (int)(mx-x); offY = (int)(my-y); return true; }
            }
            if (!open) return false;
            List<Module> mods = Aether.MODULE_MANAGER.getModulesByCategory(cat);
            int cy = y + H;
            for (Module m : mods) {
                if (mx >= x && mx <= x+W && my >= cy && my <= cy+H && btn == 0) {
                    m.toggle(); return true;
                }
                cy += H;
                if (m.isEnabled()) {
                    for (Setting<?> s : m.getSettings()) {
                        if (mx >= x && mx <= x+W && my >= cy && my <= cy+H) {
                            if (s instanceof BooleanSetting b) { b.toggle(); return true; }
                            if (s instanceof ModeSetting mo) { mo.cycle(); return true; }
                        }
                        cy += H;
                    }
                }
            }
            return false;
        }

        boolean drag(double mx, double my) {
            if (dragging) { x = (int)(mx-offX); y = (int)(my-offY); return true; }
            return false;
        }
    }
}
