public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    CLIENT("Client");

    private final String name;
    Category(String name) { this.name = name; }
    public String getName() { return name; }
}
