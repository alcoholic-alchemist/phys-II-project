package the.alchemist.physproject.Screens.bankcurve;

import com.badlogic.gdx.graphics.Texture;

public class Ramp {
    private final Texture rampTexture;
    private final double coefficientFriction;

    public Ramp(Texture rampTexture, double coefficientFriction) {
        this.rampTexture = rampTexture;
        this.coefficientFriction = coefficientFriction;
    }

    public Texture getRampTexture() {
        return rampTexture;
    }

    public double getCoefficientFriction() {
        return coefficientFriction;
    }

    public void dispose() {
        rampTexture.dispose();
    }
}
