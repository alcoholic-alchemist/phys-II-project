package the.alchemist.physproject.Screens.bankcurve;

import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.sun.org.apache.xpath.internal.res.XPATHErrorResources_de;
import the.alchemist.physproject.Core;

import static java.lang.Math.*;

public class BankedCurvesScreen implements Screen {
    private final Core core;

    private static final float aGrav = 9.8f;

    private final float metersToWorld;
    private final float worldToMeters;

    /*
     * Simulation Time Parameters
     */
    private static final double defaultSimSpeed = 1d;
    private double simSpeed = defaultSimSpeed;

    private RampType currentRampType = RampType.DRY_ASPHALT;
    private RampType previousRampType = null;
    private final Ramp dryAsphalt;
    private final Ramp wetAsphalt;
    private final Ramp ice;

    private Sprite ramp;
    private Sprite car;
    private Sprite explosion;

    private Sound explosionSound;

    private boolean shouldExplode = false;

    private FitViewport stageViewport;
    private Stage stage;
    Slider carPosSlider;
    Slider angleSlider;
    Slider velocitySlider;

    //Actual banked curves important variables
    private final float defaultTheta = (float)toRadians(0.1);
    private final float defaultVelocity = 27.77778f;
    private float theta = defaultTheta;
    private float velocity = defaultVelocity;

    private float radius = 0f;
    private static final float radiusMult = 200f;
    private float radiusPercentage = .5f;

    public BankedCurvesScreen(Core core) {
        this.core = core;
        dryAsphalt = new Ramp(new Texture(Gdx.files.internal("curves/dryAsphalt.png")), 0.8d);
        wetAsphalt = new Ramp(new Texture(Gdx.files.internal("curves/wetAsphalt.png")), 0.44d);
        ice = new Ramp(new Texture(Gdx.files.internal("curves/icy.png")), 0.15d);

        metersToWorld = (core.viewport.getWorldWidth() / 200f);
        worldToMeters = 1f / metersToWorld;
    }

    @Override
    public void show() {
        car = new Sprite(new Texture(Gdx.files.internal("curves/car.png")));
        explosion = new Sprite(new Texture(Gdx.files.internal("curves/explosion.png")));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal("curves/carCrash.mp3"));
        ramp = new Sprite(dryAsphalt.getTexture());

        stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);


        Table root = new Table(core.skin);
        root.align(Align.bottomLeft);

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.knob = core.defaultSkin.getDrawable("default-slider-knob");
        sliderStyle.background = core.defaultSkin.getDrawable("default-slider");

        carPosSlider = new Slider(0f, 1f, 0.005f, false, sliderStyle);
        carPosSlider.setValue(0.5f);
        radiusPercentage = .5f;
        carPosSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                radiusPercentage = carPosSlider.getVisualValue();
        }});

        angleSlider = new Slider(0f, (float)PI/2, (float)PI/36, false, sliderStyle);
        angleSlider.setValue((float)PI/4);
        theta = (float)PI/4;
        angleSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                theta = angleSlider.getVisualValue();
        }});

        velocitySlider = new Slider(1f, 100f, 0.5f, false, sliderStyle);
        velocitySlider.setValue(defaultVelocity);
        velocity = defaultVelocity;
        velocitySlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                velocity = velocitySlider.getVisualValue();
        }});

        root.add(carPosSlider).pad(20f);
        root.add(angleSlider).pad(20f);
        root.add(velocitySlider).pad(20f);

        stage.addActor(root);
    }

    private void inputs(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            currentRampType = RampType.getNextRampType(currentRampType);
            System.out.println(currentRampType);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            shouldExplode = true;
        }
    }

    private void logic(float delta) {
        stage.act(delta);

        core.camera.position.set(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2, 0);
        core.camera.zoom = 1f;

        double coefFriction;

        switch (currentRampType) {
            case DRY_ASPHALT:
                ramp.setTexture(dryAsphalt.getTexture());
                coefFriction = dryAsphalt.getCoefficientFriction();
                break;
            case WET_ASPHALT:
                ramp.setTexture(wetAsphalt.getTexture());
                coefFriction = wetAsphalt.getCoefficientFriction();
                break;
            default:
                ramp.setTexture(ice.getTexture());
                coefFriction = ice.getCoefficientFriction();
        }

        if (previousRampType != currentRampType) {
            //theta = getSafeAngle()
        }

        // DETERMINE MAX RADIUS (IN WORLD UNITS) WITH RAMP ANGLE
        float rampDrawX = core.viewport.getWorldWidth();
        float rampDrawY = 0f;

        float dx = (float)cos(theta);
        float dy = (float)sin(theta);

        float tx = (dx > 0)
            ? (0 - rampDrawX) / dx
            : Float.POSITIVE_INFINITY;

        float ty = (dy > 0)
            ? (core.viewport.getWorldHeight() - rampDrawY) / dy
            : Float.POSITIVE_INFINITY;

        float rampLengthMeters = min(abs(tx) * worldToMeters, abs(ty) * worldToMeters);
        // END



        radius = (float)cos(theta)*rampLengthMeters * radiusPercentage;
        radius = Math.min((float)cos(theta)*rampLengthMeters, radiusPercentage * radiusMult);

        double velocityMax = sqrt(radius * aGrav * tan(theta + atan(coefFriction)));
        double velocityMin = sqrt(radius * aGrav * tan(theta - atan(coefFriction)));

        System.out.println(velocityMax + " " + velocityMinx);
        if (velocity > velocityMax || velocity < velocityMin) {
            shouldExplode = true;
        }

        float rampLogicalX = rampDrawX * worldToMeters;
        float rampLogicalY = rampDrawY * worldToMeters;

        float carLogicalX = rampLogicalX - radius;
        float carLogicalY = rampLogicalY + (float)(tan(theta) * radius);

        float carDrawX = carLogicalX * metersToWorld;
        float carDrawY = carLogicalY * metersToWorld;

        float thetaDegrees = (float)toDegrees(theta);

        ramp.setScale(1000);
        ramp.setOrigin(ramp.getWidth(), ramp.getHeight());
        ramp.setOriginBasedPosition(rampDrawX, rampDrawY);
        ramp.setRotation(-abs(thetaDegrees));

        car.setScale(5);
        car.setOrigin(car.getWidth() / 2, 0);
        car.setOriginBasedPosition(carDrawX, carDrawY);
        car.setRotation(-abs(thetaDegrees));

        explosion.setCenter(carDrawX, carDrawY);
        explosion.setScale(5);



        previousRampType = currentRampType;
    }

    private void draw(float delta) {
        ScreenUtils.clear(Color.SKY);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.camera.combined);
        core.camera.update();

        core.batch.begin();

        ramp.draw(core.batch);
        car.draw(core.batch);
        if (shouldExplode) {
            explosion.draw(core.batch);
            explosionSound.play();
            shouldExplode =  false;
        }

        core.batch.end();

        stage.draw();
    }

    @Override
    public void dispose() {
        dryAsphalt.dispose();
        wetAsphalt.dispose();
        ice.dispose();

        ramp.getTexture().dispose();
        car.getTexture().dispose();
        explosion.getTexture().dispose();

        explosionSound.dispose();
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
}
