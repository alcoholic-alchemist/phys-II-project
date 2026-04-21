package the.alchemist.physproject.Screens.bankcurve;

import com.badlogic.gdx.graphics.Texture;

/**
 * Wrapper of things for a Ramp Type, its Texture for the {@link BankedCurvesScreen}, and its coefficient of friction.
 */
public class Ramp {
    private final Texture rampTexture;
    private final double coefficientFriction;

    public Ramp(Texture rampTexture, double coefficientFriction) {
        this.rampTexture = rampTexture;
        this.coefficientFriction = coefficientFriction;
    }

    public Texture getTexture() {
        return rampTexture;
    }

    public double getCoefficientFriction() {
        return coefficientFriction;
    }

    public void dispose() {
        rampTexture.dispose();
    }
}
