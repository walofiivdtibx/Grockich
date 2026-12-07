package dev.aether;

public class Aether {
    public static final String NAME = "Aether";
    public static final String VERSION = "1.0.0";
    public static ModuleManager MODULE_MANAGER;

    public static void init() {
        MODULE_MANAGER = new ModuleManager();
        MODULE_MANAGER.init();
    }
}
