package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;

public class OrbitScreen implements Screen {
    private final Core core;

    private static final double gravitationalConstant = 6.67E-11;

    // Simulation parameter related stuff...
    private float timeSeconds = 0f;
    private static final float tick = (float)1/1000;
    private double simSpeed = (double)3600*24;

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
    private TextureAtlas defaultAtlas;
    private Skin defaultSkin;
    private Table table;
    private BitmapFont white, black;
    private FitViewport stageViewport;

    private Table[] rows;

    private TextButton scenarioButton;

    private TextButton cameraCenterButton;
    private enum CenterObject {
        OBJECT_A,
        OBJECT_B,
        BARYCENTER
    }
    private CenterObject cameraCenterObject = CenterObject.BARYCENTER;

    private Label zoomLabel, massLabelA, massLabelB;
    private Slider zoomSlider, massSliderA, massSliderB;
    private float zoomSliderMult = 1f;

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

        defaultAtlas = new TextureAtlas(Gdx.files.internal("orbit/atlas/uiskin.atlas"));
        defaultSkin = new Skin(defaultAtlas);

        white = new BitmapFont(Gdx.files.internal("fonts/white.fnt"), false);
        black = new BitmapFont(Gdx.files.internal("fonts/black.fnt"), false);

        stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        stage = new Stage(stageViewport);

        Gdx.input.setInputProcessor(stage);

        table = new Table(skin);
        table.setFillParent(true);
        table.top().left();

        Label.LabelStyle zoomLabelStyle = new Label.LabelStyle();
        zoomLabelStyle.font = white;
        zoomLabel = new Label("Camera Zoom Multiplier = " + zoomSliderMult + "x", zoomLabelStyle);

        Slider.SliderStyle zoomSliderStyle = new Slider.SliderStyle();
        zoomSliderStyle.background = defaultSkin.getDrawable("default-slider");
        zoomSliderStyle.knob = defaultSkin.getDrawable("default-slider-knob");
        zoomSlider = new Slider(0.05f, 2f, 0.05f, false, zoomSliderStyle);
        zoomSlider.setValue(1f);


        massLabelA = new Label("Object A Mass = " + String.format("%.2f", customizableObjectA.getMassKilograms()), zoomLabelStyle);

        massSliderA = new Slider(5f, 100000f, 5f, false, zoomSliderStyle);

        massSliderA.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
            float value = massSliderA.getVisualValue() * 5E10f;

            customizableObjectA.updateMassKilograms(value);
            massLabelA.setText("Object A Mass = " + String.format("%.3E", value));
            }});

        zoomSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                zoomSliderMult = zoomSlider.getVisualValue();

                zoomLabel.setText("Camera Zoom Multiplier = " + String.format("%.2f", zoomSliderMult) + "x");
        }});


        TextButton.TextButtonStyle scenarioButtonStyle = new TextButton.TextButtonStyle();
        scenarioButtonStyle.up = skin.getDrawable("button");
        scenarioButtonStyle.down = skin.getDrawable("buttonDown");
        scenarioButtonStyle.pressedOffsetX = 1f;
        scenarioButtonStyle.pressedOffsetY = -1f;
        scenarioButtonStyle.font = black;

        scenarioButton = new TextButton("Change Scenario to " + getOrbitScenarioGoodName(getNextOrbitScenario()), scenarioButtonStyle);
        scenarioButton.pad(20f);
        scenarioButton.getLabel().setFontScale(1f);

        cameraCenterButton = new TextButton("Center Camera On " + getCenterObjectGoodName(getNextCenterObject(), scenario), scenarioButtonStyle);
        cameraCenterButton.pad(20f);
        cameraCenterButton.getLabel().setFontScale(1f);

        cameraCenterButton.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
            cameraCenterObject = getNextCenterObject();
            }});

        scenarioButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                scenario = getNextOrbitScenario();
            }
        });





        // Table adding


        rows = new Table[]{new Table(), new Table(), new Table()};

        rows[0].left();
        rows[0].add(scenarioButton).pad(20);
        rows[0].add(cameraCenterButton).pad(20).left().expandX();
        table.add(rows[0]).growX();

        table.row();

        //table.add(zoomLabel).padTop(20).padLeft(20).padRight(20);
        rows[1].center().left();
        rows[1].add(zoomLabel).padTop(20).padLeft(20).padRight(20);
        rows[1].add(massLabelA).padTop(20).padLeft(20).padRight(20);
        rows[1].row();
        rows[1].add(zoomSlider).padBottom(20).padLeft(20).padRight(20);
        rows[1].add(massSliderA).padBottom(20).padLeft(20).padRight(20);

        table.add(rows[1]).growX();

        table.row();

       // table.add(zoomSlider).padBottom(20).padLeft(20).padRight(20);

       /* rows[2].left();
        rows[2].add(zoomSlider).padBottom(20).padLeft(20).padRight(20);
        table.add(rows[2]).growX();*/

        table.debug();

        for (Table row : rows) {
            row.debug();
        }

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {

        inputs(delta);
        logic(delta);
        draw(delta);




    }

    private void inputs(float delta) {

        scenarioButton.setText("Change Scenario to " + getOrbitScenarioGoodName(getNextOrbitScenario()));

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
        /*if(Gdx.input.isTouched()) {
            Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0f);
            touch = core.viewport.getCamera().unproject(touch);
            System.out.println(touch.x + " " + touch.y);
        }*/

        if(Gdx.input.isKeyPressed(Input.Keys.EQUALS)) {
            core.camera.zoom += (float)(100000 * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
            core.camera.zoom = Math.max(core.camera.zoom - (100000 * delta), 1);
        }
    }

    private void logic(float delta) {

        //Pre-logic resets
        if (scenario != previousCycleScenario) {
            zoomSliderMult = 1.0f;
            zoomSlider.setValue(1.0f);
            zoomLabel.setText("Camera Zoom Multiplier = " + String.format("%.2f", 1.0f) + "x");

            manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;
            customizableObjectA.updateMassKilograms(manualConstant_defaultMassKilograms);
            customizableObjectB.updateMassKilograms(manualConstant_defaultMassKilograms);
            aRadians = Math.PI;
            bRadians = 0d;

            cameraCenterObject = CenterObject.BARYCENTER;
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
            double periodSeconds = Math.sqrt(((4 * Math.pow(Math.PI, 2) * Math.pow(semiMajorAxisMeters, 3)) / (gravitationalConstant * (objectB.getMassKilograms() + objectA.getMassKilograms()))));
            double angularVelocity = (2 * Math.PI) / periodSeconds;

            aRadians -= angularVelocity * tick * simSpeed;
            bRadians -= angularVelocity * tick * simSpeed;


        }

        aX = (float)(barycenterX + (Math.cos(aRadians) * aToBarycenter));
        aY = (float)(barycenterY + (Math.sin(aRadians) * aToBarycenter));

        bX = (float)(barycenterX + (Math.cos(bRadians) * bToBaryCenter));
        bY = (float)(barycenterY + (Math.sin(bRadians) * bToBaryCenter));

        aRadiusMeters = objectA.getRadiusMeters();
        bRadiusMeters = objectB.getRadiusMeters();

        core.camera.zoom = (float)(zoomSliderMult * ((2f * Math.max(aToBarycenter + aRadiusMeters, bToBaryCenter + bRadiusMeters))/core.viewport.getWorldHeight()));

        switch(cameraCenterObject) {
            case OBJECT_A:
                core.camera.position.set(aX, aY, 0);
                break;
            case OBJECT_B:
                core.camera.position.set(bX, bY, 0);
                break;
            default:
                core.camera.position.set(barycenterX, barycenterY, 0);
        }



        cameraCenterButton.setText("Center Camera On " + getCenterObjectGoodName(getNextCenterObject(), scenario));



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

        //backgroundSprite.draw(core.batch);
        aSprite.draw(core.batch);
        bSprite.draw(core.batch);
        barycenterSprite.draw(core.batch);



        core.batch.end();

        stage.draw();
    }

    private String getOrbitScenarioGoodName(OrbitScenario orbitScenario) {
        switch (orbitScenario) {
            case sunEarth:
                return "\"" + "Sun and Earth" + "\"";
            case earthMoon:
                return "\"" + "Earth and Moon" + "\"";
            default:
                return "Manual Mode";
        }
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

    private String getCenterObjectGoodName(CenterObject centerObject, OrbitScenario currentScenario) {
        switch(centerObject) {
            case OBJECT_A:
                switch(currentScenario) {
                    case sunEarth:
                        return "the Sun";
                    case earthMoon:
                        return "the Earth";
                    default:
                        return "Object A";
                }
            case OBJECT_B:
                switch(currentScenario) {
                    case sunEarth:
                        return "the Earth";
                    case earthMoon:
                        return "the Moon";
                    default:
                        return "Object B";
                }
            default:
                return "the Barycenter";
        }
    }

    private CenterObject getNextCenterObject() {
        switch (cameraCenterObject) {
            case BARYCENTER:
                return CenterObject.OBJECT_A;
            case OBJECT_A:
                return CenterObject.OBJECT_B;
            default:
                return CenterObject.BARYCENTER;
        }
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
        earth.dispose();
        sun.dispose();
        moon.dispose();
        objectA.dispose();
        objectB.dispose();

        aTexture.dispose();
        bTexture.dispose();

        backgroundTexture.dispose();
        barycenterTexture.dispose();
    }

    private class OrbitObject {
        private final Texture texture;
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

        private void setRadiusMeters(double radiusMeters) {
            this.radius = radiusMeters;
        }

        private double getMassKilograms() {
            return mass;
        }

        private void updateMassKilograms(double mass) {
            this.mass = mass;
        }

        private void dispose() {
            texture.dispose();
        }
    }
}
