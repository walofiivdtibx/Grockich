import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FullBright extends Module {
    public FullBright() { super("FullBright", "Full brightness", Category.RENDER); }
    @Override public void onEnable() {
        if (mc.player != null)
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false));
    }
    @Override public void onDisable() {
        if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
    @Override public void onTick() {
        if (mc.player != null && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION))
            onEnable();
    }
}
