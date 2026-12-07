import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, defaultValue);
        this.modes = Arrays.asList(modes);
    }

    public void cycle() {
        int i = modes.indexOf(value);
        setValue(modes.get((i + 1) % modes.size()));
    }

    public boolean is(String mode) {
        return value.equalsIgnoreCase(mode);
    }
}
