package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import the.alchemist.physproject.Core;

public class OrbitScreen implements Screen {
    private final Core core;

    private static final double gravitationalConstant = 6.67E-11;

    // Simulation parameter related stuff...
    private float timeSeconds = 0f;
    private static final float tick = (float)1/500;
    private double simSpeed = (double)86400/24;

    private enum OrbitScenario {
        sunEarth,
        earthMoon,
        manualAB
    }
    private OrbitScenario scenario = OrbitScenario.manualAB;
    private OrbitScenario previousCycleScenario;

    private final OrbitObject earth, sun, moon, customizableObjectA, customizableObjectB;

    private OrbitObject objectA, objectB;
    private float aX, bX;
    private float aY, bY;
    private double aRadians = Math.PI, bRadians = 0d; //basically amount of the circle it has traveled, allows for logic without having the previous logical XY
    private Texture aTexture, bTexture;
    private double aRadiusMeters, bRadiusMeters;

    private float barycenterX;
    private float barycenterY;
    private final Texture barycenterTexture;

    private float backgroundX;
    private float backgroundY;
    private final Texture backgroundTexture;

    /**
     * Purely ManualAB stuff
     */
    private final double manualConstant_defaultMassKilograms = 10E24;
    private final double manualConstant_defaultSemiMajorAxisMeters = (50000 * 1000);
    private double manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;

    /**
     * Scene-2d Stuff
     */
    private Stage stage;
    private TextureAtlas atlas;
    private Skin skin;
    private Table table;
    private BitmapFont white, black;
    private FitViewport stageViewport;

    private TextButton scenarioButton;
    //private Slider zoomSlider;

    public OrbitScreen(Core core) {
        this.core = core;

        earth = new OrbitObject(new Texture(Gdx.files.internal("orbit/earth.png")), 6371*1000, 5.972E24d);
        sun = new OrbitObject(new Texture(Gdx.files.internal("orbit/sun.png")), 696340*1000,2E30d);
        moon = new OrbitObject(new Texture(Gdx.files.internal("orbit/moon.png")), 1737*1000,7.346E22d);
        customizableObjectA = new OrbitObject(new Texture(Gdx.files.internal("orbit/circleA.png")), 5000*1000, manualConstant_defaultMassKilograms);
        customizableObjectB = new OrbitObject(new Texture(Gdx.files.internal("orbit/circleB.png")), 5000*1000, manualConstant_defaultMassKilograms);

        barycenterTexture = new Texture(Gdx.files.internal("orbit/barycenter.png"));
        backgroundTexture = new Texture(Gdx.files.internal("orbit/background.jpg"));


    }

    @Override
    public void show() {

        atlas = new TextureAtlas(Gdx.files.internal("orbit/atlas/button.atlas"));
        skin = new Skin(atlas);

        white = new BitmapFont(Gdx.files.internal("fonts/white.fnt"), false);
        black = new BitmapFont(Gdx.files.internal("fonts/black.fnt"), false);

        stageViewport = new FitViewport(16, 9);
        stage = new Stage();

        Gdx.input.setInputProcessor(stage);

        table = new Table(skin);

        table.setFillParent(true);

        //zoomSlider = new Slider(0f, 100f, 1f, false, skin);

        TextButton.TextButtonStyle scenarioButtonStyle = new TextButton.TextButtonStyle();
        scenarioButtonStyle.up = skin.getDrawable("button");
        scenarioButtonStyle.down = skin.getDrawable("buttonDown");
        scenarioButtonStyle.pressedOffsetX = 1f;
        scenarioButtonStyle.pressedOffsetY = -1f;
        scenarioButtonStyle.font = black;
        scenarioButton = new TextButton("Change Scenario", scenarioButtonStyle);
        scenarioButton.pad(20f);
        scenarioButton.getLabel().setFontScale(1f);

        scenarioButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                scenario = getNextOrbitScenario();
            }
        });

        table.add(scenarioButton).pad(20);
        // table.debug();
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {

        inputs(delta);
        logic(delta);
        draw(delta);




    }

    private void inputs(float delta) {

        stage.act();






        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            scenario = OrbitScenario.sunEarth;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.O)) {
            scenario = OrbitScenario.earthMoon;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            scenario = OrbitScenario.manualAB;
        }
        if(Gdx.input.isTouched()) {
            Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0f);
            touch = core.viewport.getCamera().unproject(touch);
            System.out.println(touch.x + " " + touch.y);
        }

        if(Gdx.input.isKeyPressed(Input.Keys.EQUALS)) {
            core.camera.zoom += (float)(100000 * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
            core.camera.zoom = Math.max(core.camera.zoom - (100000 * delta), 1);
        }

        //TODO CONDITION TO MAKE SURE THAT ONLY WHEN PRESSED
        if (false && scenario == OrbitScenario.manualAB && previousCycleScenario == OrbitScenario.manualAB) {

            manual_semiMajorAxisMeters = 500;
        }
    }

    private void logic(float delta) {
        //Pre-logic resets
        if (scenario != previousCycleScenario) {
            manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;
            customizableObjectA.updateMassKilograms(manualConstant_defaultMassKilograms);
            customizableObjectB.updateMassKilograms(manualConstant_defaultMassKilograms);
            aRadians = Math.PI;
            bRadians = 0d;
        }

        timeSeconds += delta;

        double semiMajorAxisMeters;

        switch (scenario) {
            case sunEarth:
                objectA = sun;
                objectB = earth;
                semiMajorAxisMeters = 149598000000d;
                break;
            case earthMoon:
                objectA = earth;
                objectB = moon;
                semiMajorAxisMeters = 384400000d;
                break;
            default:
                objectA = customizableObjectA;
                objectB = customizableObjectB;
                semiMajorAxisMeters = manual_semiMajorAxisMeters;
                break;
        }
        aTexture = objectA.getTexture();
        bTexture = objectB.getTexture();

        barycenterX = core.viewport.getWorldWidth() / 2;
        barycenterY = core.viewport.getWorldHeight() / 2;

        backgroundX = core.viewport.getWorldWidth() / 2;
        backgroundY = core.viewport.getWorldHeight() / 2;

        double aToBarycenter = semiMajorAxisMeters * ( objectB.getMassKilograms() / (objectB.getMassKilograms()+objectA.getMassKilograms()) );
        double bToBaryCenter = semiMajorAxisMeters - aToBarycenter;



        while(timeSeconds > tick) {
            timeSeconds -= tick;

            //both orbit clockwise around it at same period, just different radius, therefore only one periodSeconds value is needed.
            double periodSeconds = Math.sqrt(4 * Math.pow(Math.PI, 2) * Math.pow(aToBarycenter, 3) / (gravitationalConstant * objectB.getMassKilograms()));
            double periodTick = periodSeconds / tick;

            aRadians -= (((2*Math.PI) / periodTick) * simSpeed);
            bRadians -= (((2*Math.PI) / periodTick) * simSpeed);
        }


        aX = (float)(barycenterX + (Math.cos(aRadians) * aToBarycenter));
        aY = (float)(barycenterY + (Math.sin(aRadians) * aToBarycenter));

        bX = (float)(barycenterX + (Math.cos(bRadians) * bToBaryCenter));
        bY = (float)(barycenterY + (Math.sin(bRadians) * bToBaryCenter));

        aRadiusMeters = objectA.getRadiusMeters();
        bRadiusMeters = objectB.getRadiusMeters();

        //Post-logic resets
        if (scenario != previousCycleScenario) {
            core.camera.zoom = (float)((2f * Math.max(aToBarycenter + aRadiusMeters, bToBaryCenter + bRadiusMeters))/core.viewport.getWorldHeight());
        }

        previousCycleScenario = scenario;
    }

    private void draw(float delta) {
        //System.out.println(core.camera.zoom);
        ScreenUtils.clear(Color.BLACK);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.camera.combined);

        core.camera.position.set(barycenterX, barycenterY, 0f);
        core.camera.update();

        Sprite aSprite = new Sprite(aTexture);
        aSprite.setOriginCenter();
        aSprite.setCenter(aX, aY);
        aSprite.setScale((float)(2*aRadiusMeters/aTexture.getWidth()));

        Sprite bSprite = new Sprite(bTexture);
        bSprite.setOriginCenter();
        bSprite.setCenter(bX, bY);
        bSprite.setScale((float)(2*bRadiusMeters/bTexture.getWidth()));

        Sprite barycenterSprite = new Sprite(barycenterTexture);
        barycenterSprite.setOriginCenter();
        barycenterSprite.setCenter(barycenterX, barycenterY);
        barycenterSprite.setScale(
            (float)Math.min(
                40 * core.camera.zoom,
                Math.max(2*bRadiusMeters/barycenterTexture.getWidth(), 2*aRadiusMeters/barycenterTexture.getWidth())));

        Sprite backgroundSprite = new Sprite(backgroundTexture);
        backgroundSprite.setOriginCenter();
        backgroundSprite.setCenter(backgroundX, backgroundY);
        backgroundSprite.setScale(core.camera.zoom);

        core.batch.begin();

        backgroundSprite.draw(core.batch);
        aSprite.draw(core.batch);
        bSprite.draw(core.batch);
        barycenterSprite.draw(core.batch);



        core.batch.end();

        stage.draw();
    }

    private OrbitScenario getNextOrbitScenario() {
        switch(scenario) {
            case manualAB:
                return OrbitScenario.sunEarth;
            case sunEarth:
                return OrbitScenario.earthMoon;
            default:
                return OrbitScenario.manualAB;
        }
    }

    @Override
    public void resize(int width, int height) {
        core.viewport.update(width, height);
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
        earth.getTexture().dispose();
        sun.getTexture().dispose();
        moon.getTexture().dispose();

        objectA.getTexture().dispose();
        objectB.getTexture().dispose();

        aTexture.dispose();
        bTexture.dispose();

        backgroundTexture.dispose();
        barycenterTexture.dispose();
    }

    private class OrbitObject {
        private Texture texture;
        private double radius;
        private double mass;

        private OrbitObject(Texture objectTexture, double objectMeanRadiusMeters, double mass) {
            this.texture = objectTexture;
            this.radius = objectMeanRadiusMeters;
            this.mass = mass;
        }

        private Texture getTexture() {
            return texture;
        }

        private double getRadiusMeters() {
            return radius;
        }

        private double getMassKilograms() {
            return mass;
        }

        private void updateMassKilograms(double mass) {
            this.mass = mass;
        }
    }
}
