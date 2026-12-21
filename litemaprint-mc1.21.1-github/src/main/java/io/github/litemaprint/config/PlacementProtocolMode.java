package io.github.litemaprint.config;

public enum PlacementProtocolMode {
    VANILLA_ROTATION("Xoay Vanilla (Gửi góc nhìn)"),
    CARPET_ACCURATE("Carpet Accurate (hitX mở rộng)"),
    SERVUX_PROTOCOL("Servux / Litematica Protocol");

    private final String label;

    PlacementProtocolMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public PlacementProtocolMode next() {
        PlacementProtocolMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
