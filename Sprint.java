public class Sprint extends Module {
    public Sprint() { super("Sprint", "Auto sprint", Category.MOVEMENT); }
    @Override public void onTick() {
        if (mc.player != null && mc.player.forwardSpeed > 0 && !mc.player.isSneaking())
            mc.player.setSprinting(true);
    }
}
