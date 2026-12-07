import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AetherClient implements ClientModInitializer {
    public static ModuleManager MODULES;
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        MODULES = new ModuleManager();
        MODULES.init();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aether.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Aether"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            MODULES.onTick();
        });

        HudRenderCallback.EVENT.register((ctx, tc) -> MODULES.onHudRender(ctx, tc.getTickDelta(false)));

        System.out.println("[Aether] Loaded");
    }
}
