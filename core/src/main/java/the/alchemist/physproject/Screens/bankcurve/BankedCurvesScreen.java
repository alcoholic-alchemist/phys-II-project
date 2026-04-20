package the.alchemist.physproject.Screens.bankcurve;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;

public class BankedCurvesScreen implements Screen {
    private final Core core;

    /*
     * Simulation Time Parameters
     */
    private float timeSeconds = 0f;
    private static final float tick = (float)1/1000;
    private static final double defaultSimSpeed = 1d;
    private double simSpeed = defaultSimSpeed;

    private enum RampType {
        DRY_ASPHALT,
        WET_ASPHALT,
        ICE
    }
    private RampType currentRampType = RampType.DRY_ASPHALT;
    private RampType previousRampType = null;
    private final Ramp dryAsphalt;
    private final Ramp wetAsphalt;
    private final Ramp ice;
    private Ramp ramp;

    private Sprite car;
    private Sprite background;
    private Sprite explosion;

    private FitViewport stageViewport;
    private Stage stage;

    // Logical Variables
    private double theta;

    public BankedCurvesScreen(Core core) {
        this.core = core;
        dryAsphalt = new Ramp(new Texture(""), 0.1d);
        wetAsphalt = new Ramp(new Texture(""), 0.1d);
        ice = new Ramp(new Texture(""), 0.1d);
    }

    @Override
    public void show() {
        car = new Sprite(new Texture("curves/carTexture.png"));
        background = new Sprite(new Texture("curves/backgroundTexture.png"));
        explosion = new Sprite(new Texture("curves/explosionTexture.png"));

        stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        stage = new Stage(stageViewport);
    }

    private void inputs(float delta) {

    }
    private void logic(float delta) {
        timeSeconds += delta;

        switch (currentRampType) {
            case DRY_ASPHALT:
                ramp = dryAsphalt;
                break;
            case WET_ASPHALT:
                ramp = wetAsphalt;
                break;
            default:
                ramp = ice;
        }

        if (previousRampType != currentRampType) {
            theta = getSafeAngle()
        }

        previousRampType = currentRampType;
    }
    private void draw(float delta) {

    }

    @Override
    public void render(float delta) {
        inputs(delta);
        logic(delta);
        draw(delta);
    }

    @Override
    public void resize(int width, int height) {
        core.viewport.update(width, height);
        stageViewport.update(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        dryAsphalt.dispose();
        wetAsphalt.dispose();
        ice.dispose();

        car.getTexture().dispose();
        background.getTexture().dispose();
        ramp.getTexture().dispose();
    }
}
