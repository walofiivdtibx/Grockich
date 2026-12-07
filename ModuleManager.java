import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        register(new KillAura());
        register(new Sprint());
        register(new FullBright());
        register(new FPSDisplay());
        register(new ClickGuiModule());
    }

    private void register(Module m) { modules.add(m); }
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
