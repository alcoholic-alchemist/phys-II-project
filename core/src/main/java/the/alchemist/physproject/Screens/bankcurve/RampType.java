package the.alchemist.physproject.Screens.bankcurve;

public enum RampType {
    DRY_ASPHALT("Dry Asphalt"),
    WET_ASPHALT("Wet Asphalt"),
    ICE("Icy");

    private final String displayName;

    RampType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static RampType getNextRampType(RampType currentRampType) {
        return values()[(currentRampType.ordinal() + 1) % values().length];
    }
}
