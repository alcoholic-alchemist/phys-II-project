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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.MainMenuScreen;import the.alchemist.physproject.utils.StringFormatUtil;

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

    private FitViewport stageViewport;
    private Stage stage;

    Label carPosLabel;
    Slider carPosSlider;

    Label angleLabel;
    Slider angleSlider;

    Label velocityLabel;
    Slider velocitySlider;

    //Actual banked curves important variables
    private final float defaultTheta = (float)toRadians(30);
    private final float defaultVelocity = 27.77778f;
    private float theta = defaultTheta;
    private float velocity = defaultVelocity;

    private float radius = 0f;
    private static final float radiusMult = 200f;
    private float radiusPercentage = .5f;

    //Explosion logic
    private boolean shouldExplode = false;
    private boolean exploded;
    private float explodyRadius = radius;
    private static final float defaultExplosionTimer = 1.5f;
    private float explosionTimer = defaultExplosionTimer;
    private boolean shouldRenderExplode = false;

    // Statistics labels
    private Label statsMaxMinVelocityLabel;
    private Label statsCurrentRadiusLabel;
    private Label statsCurrentAngleLabel;
    private Label statsRampLabel;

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
        root.setFillParent(true);
        root.align(Align.bottomLeft);

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.knob = core.defaultSkin.getDrawable("default-slider-knob");
        sliderStyle.background = core.defaultSkin.getDrawable("default-slider");

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = core.font;
        labelStyle.fontColor = Color.BLACK;

        carPosSlider = new Slider(0f, 1f, 0.005f, false, sliderStyle);
        carPosSlider.setValue(0.5f);
        radiusPercentage = .5f;
        carPosSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                radiusPercentage = carPosSlider.getVisualValue();
        }});
        carPosLabel = new Label("", labelStyle);

        Table carPosTable = new Table(); carPosTable.center(); carPosTable.add(carPosLabel); carPosTable.row(); carPosTable.add(carPosSlider);

        angleSlider = new Slider(0f, (float)PI/3, (float)PI/36*2, false, sliderStyle);
        angleSlider.setValue((float)PI/6);
        theta = (float)PI/6;
        angleSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                theta = angleSlider.getVisualValue();
        }});
        angleLabel = new Label("", labelStyle);

        Table angleTable = new Table(); angleTable.center(); angleTable.add(angleLabel); angleTable.row(); angleTable.add(angleSlider);

        velocitySlider = new Slider(1f, 100f, 0.5f, false, sliderStyle);
        velocitySlider.setValue(defaultVelocity);
        velocity = defaultVelocity;
        velocitySlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                velocity = velocitySlider.getVisualValue();
        }});
        velocityLabel = new Label("", labelStyle);



        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = core.skin.getDrawable("buttonUp");
        textButtonStyle.down = core.skin.getDrawable("buttonDown");
        textButtonStyle.pressedOffsetX = 1f;
        textButtonStyle.pressedOffsetY = -1f;
        textButtonStyle.font = core.font;
        textButtonStyle.fontColor = Color.BLACK;

        TextButton rampButton = new TextButton("Set ramp to " + RampType.getNextRampType(currentRampType), textButtonStyle);
        rampButton.pad(20);
        rampButton.getLabel().setFontScale(1f);
        rampButton.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                currentRampType = RampType.getNextRampType(currentRampType);
                rampButton.setText("Set ramp to " + RampType.getNextRampType(currentRampType));
        }
        });

        Table velocityTable = new Table(); velocityTable.center(); velocityTable.add(velocityLabel); velocityTable.row(); velocityTable.add(velocitySlider);

        TextButton menuButton = new TextButton("Menu", textButtonStyle);
        menuButton.pad(20f);
        menuButton.getLabel().setFontScale(1f);
        menuButton.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                core.camera.zoom = 1f;
                core.setScreen(new MainMenuScreen(core));
                dispose();
        }});

        Table statisticsTable = new Table();
        statisticsTable.setBackground(core.defaultSkin.getDrawable("default-rect"));
        statisticsTable.setColor(124, 120 ,114, 0.7f);
        statisticsTable.bottom().right();

        statsCurrentAngleLabel = new Label("", labelStyle);
        statsCurrentRadiusLabel = new Label("", labelStyle);
        statsRampLabel = new Label("", labelStyle);
        statsMaxMinVelocityLabel = new Label("", labelStyle);

        statisticsTable.add(statsMaxMinVelocityLabel).left(); statisticsTable.row();
        statisticsTable.add(statsRampLabel).left(); statisticsTable.row();
        statisticsTable.add(statsCurrentAngleLabel).left(); statisticsTable.row();
        statisticsTable.add(statsCurrentRadiusLabel).left(); statisticsTable.row();

        statisticsTable.pack();

        root.add(statisticsTable).top().right().expand();

        root.row();

        Table subTable = new Table();
        subTable.left();

        subTable.add(menuButton).left().padLeft(20);

        subTable.row();

        subTable.add(carPosTable).pad(20f);
        subTable.add(angleTable).pad(20f);
        subTable.add(velocityTable).pad(20f);
        subTable.add(rampButton).pad(20f);

        root.add(subTable).left();

        stage.addActor(root);
    }

    private void inputs(float delta) {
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

        radius = (float)min(cos(theta)*rampLengthMeters, max(radiusPercentage * radiusMult, 0.05 * core.viewport.getWorldWidth() * worldToMeters));

        float velocityMax = (float) sqrt(radius * aGrav * tan(theta + atan(coefFriction)));
        float velocityMin = (float) sqrt(radius * aGrav * tan(theta - atan(coefFriction)));

        float rampLogicalX = rampDrawX * worldToMeters;
        float rampLogicalY = rampDrawY * worldToMeters;

        if (exploded) {
            explodyRadius = radius;
            exploded = false;
        }

        if (velocity > velocityMax) {
            explodyRadius = min((float)cos(theta)*rampLengthMeters, explodyRadius + 0.5f);
        }
        else if (velocity < velocityMin) {
            explodyRadius = max(0f, explodyRadius - 0.5f);
        } else {
            explodyRadius = radius;
        }

        float carLogicalX = rampLogicalX - explodyRadius;
        float carLogicalY = rampLogicalY + (float)(tan(theta) * explodyRadius);

        if (carLogicalX >= core.viewport.getWorldWidth() * worldToMeters * 0.95
            || carLogicalX <= core.viewport.getWorldWidth() * worldToMeters * 0.05
            || carLogicalY >= core.viewport.getWorldHeight() * worldToMeters * 0.95)
        {
                shouldExplode = true;
                exploded = false;
        } else {
            shouldExplode = false;
        }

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

        if (shouldExplode && explosionTimer > 0f) {
            if (explosionTimer == defaultExplosionTimer) explosionSound.play();
            shouldRenderExplode = true;
            explosionTimer -= delta;
        } else if (shouldExplode) {

            //explodyRadius = radius;
            explosionTimer = defaultExplosionTimer;
            shouldRenderExplode = false;
            exploded = true;
        } else {
            explosionTimer = defaultExplosionTimer;
            shouldRenderExplode = false;
        }

        previousRampType = currentRampType;

        angleLabel.setText("Angle = " + StringFormatUtil.formatDecimals(toDegrees(theta), 2) + " degrees");
        velocityLabel.setText("Velocity = " + StringFormatUtil.formatDecimals(velocity, 2) + "m/s");
        carPosLabel.setText("Radius = " + StringFormatUtil.formatDecimals(radius, 2) + "m");

        statsMaxMinVelocityLabel.setText("Max V: " + StringFormatUtil.formatDecimals(velocityMax, 2) + "m/s; Min V: " + StringFormatUtil.formatDecimals(velocityMin, 2) + "m/s");
        statsRampLabel.setText("Ramp Type: " + currentRampType + "; us: " + StringFormatUtil.formatDecimals(coefFriction, 3));
        statsCurrentRadiusLabel.setText("Radius: " + StringFormatUtil.formatDecimals(radius, 2) + "m");
        statsCurrentAngleLabel.setText("Incline: " + StringFormatUtil.formatDecimals(toDegrees(theta), 2) + " degrees");
    }

    private void draw(float delta) {
        ScreenUtils.clear(Color.SKY);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.camera.combined);
        core.camera.update();

        core.batch.begin();

        ramp.draw(core.batch);
        car.draw(core.batch);
        if (shouldRenderExplode) {
            explosion.draw(core.batch);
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
        stageViewport.update(width, height);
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
