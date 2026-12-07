import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        modules.add(new KillAura());
        modules.add(new Sprint());
        modules.add(new FullBright());
        modules.add(new ClickGuiModule());
    }

    public List<Module> getModules() { return modules; }
    public List<Module> getModulesByCategory(Category c) {
        return modules.stream().filter(m -> m.getCategory() == c).collect(Collectors.toList());
    }
    public void onTick() {
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }
    public void onHudRender(net.minecraft.client.gui.DrawContext ctx, float delta) {
        for (Module m : modules) if (m.isEnabled()) m.onHudRender(ctx, delta);
    }
}
