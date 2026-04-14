package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.MainMenuScreen;

public class OrbitScreen implements Screen {
    private final Core core;
    private static final double gravitationalConstant = 6.67E-11;
    private static final double astronomicalUnitInMeters = 149598000000d;

    private boolean sunEarthRescale = true;

    /**
     * Simulation Time Parameters
     */
    private float timeSeconds = 0f;
    private static final float tick = (float)1/1000;
    private static final double defaultSimSpeed = (double)3600*24;
    private double simSpeed = defaultSimSpeed;

    /**
     * Declares the Three Types of Scenarios that {@link OrbitScreen} can show
     */
    private enum OrbitScenario {
        sunEarth,
        earthMoon,
        manualAB
    }
    private OrbitScenario scenario = OrbitScenario.manualAB;
    private OrbitScenario previousCycleScenario;

    /**
     * Objects that {@link Core#camera} can focus on
     */
    private enum CenterObject {
        OBJECT_A,
        OBJECT_B,
        BARYCENTER
    }
    private CenterObject cameraCenterObject = CenterObject.BARYCENTER;

    private final OrbitObject earth, sun, moon, customizableObjectA, customizableObjectB;
    private OrbitObject objectA, objectB;
    private float aX, bX;
    private float aY, bY;
    private double aRadians = Math.PI, bRadians = 0d; //basically amount of the circle it has traveled, allows for logic without having the previous logical XY
    private Texture aTexture, bTexture;
    private double aRadiusMeters, bRadiusMeters;

    private float barycenterX, barycenterY;
    private final Texture barycenterTexture;

    private float backgroundX, backgroundY;
    private final Texture backgroundTexture;

    private final Texture orbitRingTexture;
    private float orbitRingScaleA, orbitRingScaleB;

    /*
     * Purely ManualAB stuff
     */
    private final int manualConstant_MinExponent = 16, manualConstant_MaxExponent = 34;
    private final double manualConstant_defaultMassKilograms = Math.pow(10, (manualConstant_MaxExponent + manualConstant_MinExponent) / 2d);
    private final int manualConstant_MinExponentSemiMajor = 3, manualConstant_MaxExponentSemiMajor = 13;
    private final double manualConstant_defaultSemiMajorAxisMeters = Math.pow(10, (manualConstant_MaxExponentSemiMajor + manualConstant_MinExponentSemiMajor) / 2d);
    private double manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;

    /*
     * Scene-2d Stuff
     */
    private static final boolean uiDebugMode = false;
    private Stage stage;
    private TextureAtlas atlas;
    private Skin skin;
    private TextureAtlas defaultAtlas;
    private Skin defaultSkin;
    private Table table;
    private BitmapFont white, black;
    private FitViewport stageViewport;
    private Table[] rows;

    /*
     * Scene-2d Actors
     */
    private TextButton scenarioButton;
    private TextButton cameraCenterButton;
    private float zoomSliderMult = 1f;
    private Label zoomLabel, simSpeedLabel;
    private Slider zoomSlider;
    private TextField simSpeedField;
    private TextButton menuButton;

    /*
     * Scene-2d Actors for OrbitScenario.ManualAB
     */
    private Label massLabelA, massLabelB, distanceLabel;
    private Slider massSliderA, massSliderB, distanceSlider;
    private Table manualTable, massTableA, massTableB, distanceTable;
    private boolean manualActorsRemoved = false;

    /*
     * Scene-2d Actors for OrbitScenario.SunEarth
     */
     private Label sunEarthLabel;
     private TextButton sunSizeDisableButton;

    /*
     * Finally, some statistics related stuff
     */
    private Table statisticsTable;
    private Label objectAStatsLabel;
    private Label objectBStatsLabel;
    private Label semiMajorAxisStatsLabel;
    private Label orbitPeriodStatsLabel;
    private Label simSpeedStatsLabel;

    public OrbitScreen(Core core) {
        this.core = core;

        earth = new OrbitObject(new Texture(Gdx.files.internal("orbit/earth.png")), 6371*1000, 5.972E24d);
        sun = new OrbitObject(new Texture(Gdx.files.internal("orbit/sunReal.png")), 696340*1000,2E30d);
        moon = new OrbitObject(new Texture(Gdx.files.internal("orbit/moon.png")), 1737*1000,7.346E22d);
        customizableObjectA = new OrbitObject(new Texture(Gdx.files.internal("orbit/manualObjectA.png")), 5000*1000, manualConstant_defaultMassKilograms);
        customizableObjectB = new OrbitObject(new Texture(Gdx.files.internal("orbit/manualObjectB.png")), 5000*1000, manualConstant_defaultMassKilograms);

        barycenterTexture = new Texture(Gdx.files.internal("orbit/barycenter.png"));
        backgroundTexture = new Texture(Gdx.files.internal("orbit/background.jpg"));

        orbitRingTexture = new Texture(Gdx.files.internal("orbit/orangeThing.png"));
    }

    @Override
    public void show() {

        //Base ui features register
        atlas = new TextureAtlas(Gdx.files.internal("atlas/customAtlas.atlas"));
        skin = new Skin(atlas);
        defaultAtlas = new TextureAtlas(Gdx.files.internal("atlas/uiskin.atlas"));
        defaultSkin = new Skin(defaultAtlas);
        white = new BitmapFont(Gdx.files.internal("fonts/white.fnt"), false);
        black = new BitmapFont(Gdx.files.internal("fonts/black.fnt"), false);

        //Stage and Table register
        stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);

        table = new Table(skin);
        table.setFillParent(true);
        table.top().left();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = white;
        zoomLabel = new Label("Camera Zoom Multiplier = " + zoomSliderMult + "x", labelStyle);
        massLabelA = new Label("Green Mass = " + String.format("%.3E", customizableObjectA.getMassKilograms()) + "Kg", labelStyle);
        massLabelB = new Label("Orange Mass = " + String.format("%.3E", customizableObjectB.getMassKilograms()) + "Kg", labelStyle);
        distanceLabel = new Label("Semimajor Axis = " + String.format("%.3E", manual_semiMajorAxisMeters) + "m", labelStyle);
        sunEarthLabel = new Label("Sun and Earth Size Exaggerated to be Visible ", labelStyle);

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = defaultSkin.getDrawable("default-slider");
        sliderStyle.knob = defaultSkin.getDrawable("default-slider-knob");

        zoomSlider = new Slider(0.05f, 2f, 0.05f, false, sliderStyle);
        zoomSlider.setValue(1f);
        massSliderA = new Slider(0.005f, 100f, 0.005f, false, sliderStyle);
        massSliderA.setValue(massSliderA.getMaxValue() / 2);
        massSliderB = new Slider(0.005f, 100f, 0.005f, false, sliderStyle);
        massSliderB.setValue(massSliderB.getMaxValue() / 2);
        distanceSlider = new Slider(0.005f, 100f, 0.005f, false, sliderStyle);
        distanceSlider.setValue(distanceSlider.getMaxValue() / 2);

        massSliderA.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                double exp = MathUtils.lerp(manualConstant_MinExponent, manualConstant_MaxExponent, massSliderA.getVisualValue() / massSliderA.getMaxValue());
                customizableObjectA.updateMassKilograms(Math.pow(10, exp));
                massLabelA.setText("Green Mass = " + String.format("%.3E", customizableObjectA.getMassKilograms()) + "Kg");
        }});

        massSliderB.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                double exp = MathUtils.lerp(manualConstant_MinExponent, manualConstant_MaxExponent, massSliderB.getVisualValue() / massSliderB.getMaxValue());
                customizableObjectB.updateMassKilograms(Math.pow(10, exp));
                massLabelB.setText("Orange Mass = " + String.format("%.3E", customizableObjectB.getMassKilograms()) + "Kg");
        }});

        distanceSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                double exp = MathUtils.lerp(manualConstant_MinExponentSemiMajor, manualConstant_MaxExponentSemiMajor, distanceSlider.getVisualValue() / distanceSlider.getMaxValue());
                manual_semiMajorAxisMeters = Math.pow(10, exp);
                distanceLabel.setText("Semimajor Axis = " + String.format("%.3E", manual_semiMajorAxisMeters) + "m");
        }});

        massTableA = new Table(); massTableA.center(); massTableA.add(massLabelA); massTableA.row(); massTableA.add(massSliderA);
        massTableB = new Table(); massTableB.center(); massTableB.add(massLabelB); massTableB.row(); massTableB.add(massSliderB);
        distanceTable = new Table(); distanceTable.center(); distanceTable.add(distanceLabel); distanceTable.row(); distanceTable.add(distanceSlider);

        manualTable = new Table(); manualTable.center(); manualTable.add(massTableA).pad(10).growX(); manualTable.add(massTableB).pad(10).growX(); manualTable.add(distanceTable).pad(10).growX();

        /*manualTable.center(); manualTable.add(massLabelA).padRight(10); manualTable.add(massLabelB).padLeft(10).padRight(10); manualTable.add(distanceLabel).padLeft(10);
        manualTable.row(); manualTable.add(massSliderA, massSliderB, distanceSlider);*/

        zoomSlider.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                zoomSliderMult = zoomSlider.getVisualValue();
                zoomLabel.setText("Camera Zoom Multiplier = " + String.format("%.2f", zoomSliderMult) + "x");
        }});

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.getDrawable("buttonUp");
        textButtonStyle.down = skin.getDrawable("buttonDown");
        textButtonStyle.pressedOffsetX = 1f;
        textButtonStyle.pressedOffsetY = -1f;
        textButtonStyle.font = black;

        scenarioButton = new TextButton("Change Scenario to " + getOrbitScenarioGoodName(getNextOrbitScenario()), textButtonStyle);
        scenarioButton.pad(20f);
        scenarioButton.getLabel().setFontScale(1f);

        cameraCenterButton = new TextButton("Center Camera on " + getCenterObjectGoodName(getNextCenterObject(), scenario), textButtonStyle);
        cameraCenterButton.pad(20f);
        cameraCenterButton.getLabel().setFontScale(1f);

        menuButton = new TextButton("Main Menu", textButtonStyle);
        menuButton.pad(20f);
        menuButton.getLabel().setFontScale(1f);

        sunSizeDisableButton = new TextButton("Disable",textButtonStyle);
        sunSizeDisableButton.pad(20f);
        sunSizeDisableButton.getLabel().setFontScale(1f);

        cameraCenterButton.addListener(new ChangeListener() {
        @Override
            public void changed(ChangeEvent event, Actor actor) {
                cameraCenterObject = getNextCenterObject();
            }
        });

        scenarioButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                scenario = getNextOrbitScenario();
            }
        });

        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                core.setScreen(new MainMenuScreen(core));
                dispose();
            }
        });

        sunSizeDisableButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (sunEarthRescale) {
                    sunEarthLabel.setText("Sun and Earth Size NOT Exaggerated");
                    sunSizeDisableButton.setText("Enable");
                    sunEarthRescale = false;
                } else {
                    sunEarthLabel.setText("Sun and Earth Size Exaggerated to be Visible ");
                    sunSizeDisableButton.setText("Disable");
                    sunEarthRescale = true;
                }
            }
        });

        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = white;
        textFieldStyle.fontColor = Color.WHITE;
        textFieldStyle.background = defaultSkin.getDrawable("textfield");
        simSpeedField = new TextField("", textFieldStyle);
        simSpeedField.setMessageText("Enter sim speed (seconds/second)");

        simSpeedLabel = new Label("Sim Speed = " + String.format("%.2f", simSpeed / 60 / 60 / 24) + " earth days per second", labelStyle);

        simSpeedField.setTextFieldListener((textField, c) -> {
            try {
                simSpeed = Double.parseDouble(textField.getText());
                simSpeedLabel.setText("Sim Speed = " + secondsToBestTimeUnit(simSpeed, "%.2f") + " per second");
            } catch (NumberFormatException e) {
                simSpeedLabel.setText("ERROR: Only use numbers in simulation speed input!");
                simSpeedField.setText("");
            }
        });

        rows = new Table[]{new Table(), new Table()};

        rows[0].left();
        rows[0].add(scenarioButton).pad(20).padRight(10);
        rows[0].add(cameraCenterButton).pad(20).padLeft(10).left().expandX();
        rows[0].add(manualTable).growX();
        table.add(rows[0]).growX();

        table.row();

        rows[1].center().left();
        rows[1].add(zoomLabel).padTop(20).padLeft(20).padRight(20);
        rows[1].add(simSpeedLabel).padTop(20).padLeft(20).padRight(20);
        rows[1].row();
        rows[1].add(zoomSlider).padBottom(20).padLeft(20).padRight(20);
        rows[1].add(simSpeedField).padBottom(20).padLeft(20).padRight(20);
        table.add(rows[1]).growX();

        table.row();

        table.add(menuButton).bottom().left().expand();

        statisticsTable = new Table();
        statisticsTable.setBackground(defaultSkin.getDrawable("default-rect"));
        statisticsTable.setColor(124, 120 ,114, 0.7f);
        statisticsTable.bottom().right();

        objectAStatsLabel = new Label("", labelStyle);
        objectBStatsLabel = new Label("", labelStyle);
        semiMajorAxisStatsLabel = new Label("", labelStyle);
        orbitPeriodStatsLabel = new Label("", labelStyle);
        simSpeedStatsLabel = new Label("", labelStyle);

        statisticsTable.add(objectAStatsLabel).left(); statisticsTable.row();
        statisticsTable.add(objectBStatsLabel).left(); statisticsTable.row();
        statisticsTable.add(semiMajorAxisStatsLabel).left(); statisticsTable.row();
        statisticsTable.add(orbitPeriodStatsLabel).left(); statisticsTable.row();
        statisticsTable.add(simSpeedStatsLabel).left();

        statisticsTable.pack();

        table.add(statisticsTable).bottom().right().pad(20f);

        if (uiDebugMode) {
            table.debug();
            manualTable.debug();
            for (Table row : rows) {
                row.debug();
            }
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
        cameraCenterButton.setText("Center Camera on " + getCenterObjectGoodName(getNextCenterObject(), scenario));

        zoomLabel.setText("Camera Zoom Multiplier = " + String.format("%.2f", zoomSliderMult) + "x");
        massLabelA.setText("Green Mass = " + String.format("%.3E", customizableObjectA.getMassKilograms()) + "Kg");
        massLabelB.setText("Orange Mass = " + String.format("%.3E", customizableObjectB.getMassKilograms()) + "Kg");

        distanceLabel.setText("Semimajor Axis = " + String.format("%.3E", manual_semiMajorAxisMeters) + "m");

        stage.act();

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

            massSliderA.setValue(massSliderA.getMaxValue() / 2);
            massLabelA.setText("Green Mass = " + String.format("%.3E", customizableObjectA.getMassKilograms()) + "Kg");

            massSliderB.setValue(massSliderB.getMaxValue() / 2);
            massLabelB.setText("Orange Mass = " + String.format("%.3E", customizableObjectB.getMassKilograms()) + "Kg");

            distanceSlider.setValue(distanceSlider.getMaxValue() / 2 );
            distanceLabel.setText(("Semimajor Axis = " + String.format("%.3E", manual_semiMajorAxisMeters) + "m"));

            aRadians = Math.PI;
            bRadians = 0d;

            cameraCenterObject = CenterObject.BARYCENTER;

            simSpeed = defaultSimSpeed;
            simSpeedField.setText("");
            simSpeedLabel.setText("Sim Speed = " + secondsToBestTimeUnit(simSpeed, "%.2f") + " per second");

            if (scenario == OrbitScenario.sunEarth) {
                manualTable.add(sunEarthLabel);
                manualTable.add(sunSizeDisableButton).padLeft(20f);
            } else {
                sunEarthLabel.remove();
            }
        }

        if (scenario != OrbitScenario.manualAB && !manualActorsRemoved) {
            massTableA.remove(); massTableB.remove(); distanceTable.remove();
            manualActorsRemoved = true;
        } else if (scenario == OrbitScenario.manualAB && manualActorsRemoved) {
            manualTable.add(massTableA).growX().padRight(10); manualTable.add(massTableB).growX().padLeft(10).padRight(10); manualTable.add(distanceTable).growX().padLeft(10);
            manualActorsRemoved = false;
        }

        timeSeconds += delta;

        double semiMajorAxisMeters;

        switch (scenario) {
            case sunEarth:
                objectA = sun;
                objectB = earth;
                semiMajorAxisMeters = astronomicalUnitInMeters;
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

        //both orbit clockwise around it at same period, just different radius, therefore only one periodSeconds value is needed.
        double periodSeconds = Math.sqrt(((4 * Math.pow(Math.PI, 2) * Math.pow(semiMajorAxisMeters, 3)) / (gravitationalConstant * (objectB.getMassKilograms() + objectA.getMassKilograms()))));
        double angularVelocity = (2 * Math.PI) / periodSeconds;

        while(timeSeconds > tick) {
            timeSeconds -= tick;

            aRadians -= angularVelocity * tick * simSpeed;
            bRadians -= angularVelocity * tick * simSpeed;

        }

        aX = (float)(barycenterX + (Math.cos(aRadians) * aToBarycenter));
        aY = (float)(barycenterY + (Math.sin(aRadians) * aToBarycenter));

        bX = (float)(barycenterX + (Math.cos(bRadians) * bToBaryCenter));
        bY = (float)(barycenterY + (Math.sin(bRadians) * bToBaryCenter));

        if (scenario == OrbitScenario.sunEarth && sunEarthRescale) {
            aRadiusMeters = (5 * objectA.getRadiusMeters());
            bRadiusMeters = (150 * objectB.getRadiusMeters());
        } else {
            aRadiusMeters = objectA.getRadiusMeters();
            bRadiusMeters = objectB.getRadiusMeters();
        }

        orbitRingScaleA = (float)(aToBarycenter * 2);
        orbitRingScaleB = (float)(bToBaryCenter * 2);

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

        //Scene 2d text updates
        cameraCenterButton.setText("Center Camera on " + getCenterObjectGoodName(getNextCenterObject(), scenario));
        objectAStatsLabel.setText
            ("Name: " + getCenterObjectGoodName(CenterObject.OBJECT_A, scenario) + "; Mass: " + String.format("%.3E", objectA.getMassKilograms())
                + "Kg; Km to Barycenter: " + String.format("%.3E", aToBarycenter / 1000) + "Km");
        objectBStatsLabel.setText
            ("Name: " + getCenterObjectGoodName(CenterObject.OBJECT_B, scenario) + "; Mass: " + String.format("%.3E", objectB.getMassKilograms())
                + "Kg; Km to Barycenter: " + String.format("%.3E", bToBaryCenter / 1000) + "Km");
        semiMajorAxisStatsLabel.setText("Semimajor Axis (r): " + String.format("%.3E", semiMajorAxisMeters) + "m (" + String.format("%.3E", semiMajorAxisMeters / astronomicalUnitInMeters) + " au)");
        orbitPeriodStatsLabel.setText("Orbital Period: " + secondsToBestTimeUnit(periodSeconds, "%.3f"));
        simSpeedStatsLabel.setText("Simulation Speed: " + secondsToBestTimeUnit(simSpeed, "%.2f") + "; One orbit takes " + secondsToBestTimeUnit(periodSeconds / simSpeed, "%.2f") + " of real time");

        previousCycleScenario = scenario;
    }

    private void draw(float delta) {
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

        Sprite orbitRingASprite = new Sprite(orbitRingTexture);
        Sprite orbitRingBSprite = new Sprite(orbitRingTexture);
        orbitRingASprite.setOriginCenter();
        orbitRingBSprite.setOriginCenter();
        orbitRingASprite.setCenter(barycenterX, barycenterY);
        orbitRingBSprite.setCenter(barycenterX, barycenterY);
        orbitRingASprite.setScale(orbitRingScaleA / orbitRingTexture.getWidth());
        orbitRingBSprite.setScale(orbitRingScaleB / orbitRingTexture.getWidth());

        statisticsTable.setPosition(
            stage.getWidth() - statisticsTable.getWidth() - 10f,
            10f
        );

        core.batch.begin();

        //backgroundSprite.draw(core.batch);
        orbitRingASprite.draw(core.batch);
        orbitRingBSprite.draw(core.batch);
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
                        return "Green";
                }
            case OBJECT_B:
                switch(currentScenario) {
                    case sunEarth:
                        return "the Earth";
                    case earthMoon:
                        return "the Moon";
                    default:
                        return "Orange";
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

        orbitRingTexture.dispose();
    }

    private String secondsToBestTimeUnit(double valueSeconds, String stringFormat) {
        if (valueSeconds < 60) {
            return String.format(stringFormat, valueSeconds) + " seconds";
        }
        else if (valueSeconds < 60 * 60) {
            return String.format(stringFormat, valueSeconds / 60) + " minutes";
        }
        else if (valueSeconds < 60 * 60 * 24) {
            return String.format(stringFormat, valueSeconds / 60 / 60) + " hours";
        }
        else if (valueSeconds < 60 * 60 * 24 * 365.25) {
            return String.format(stringFormat, valueSeconds / 60 / 60 / 24) + " earth days";
        }
        else {
            return String.format(stringFormat, valueSeconds / 60 / 60 / 24 / 365.25) + " earth years";
        }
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
