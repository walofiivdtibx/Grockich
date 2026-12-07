import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AetherClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        Aether.init();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aether.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.aether"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            Aether.MODULE_MANAGER.onTick();
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            Aether.MODULE_MANAGER.onHudRender(context, tickCounter.getTickDelta(false));
        });

        System.out.println("[Aether] Initialized v" + Aether.VERSION);
    }
}
