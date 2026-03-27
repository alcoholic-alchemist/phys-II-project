package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import the.alchemist.physproject.Core;

public class OrbitScreen implements Screen {
    private enum OrbitScenario {
        sunEarth,
        earthMoon,
        manualAB
    }

    private final Core core;

    private final OrbitObject earth;
    private final OrbitObject sun;
    private final OrbitObject moon;
    private final OrbitObject customizableObjectA;
    private final OrbitObject customizableObjectB;

    private OrbitScenario scenario = OrbitScenario.manualAB;
    private OrbitScenario previousCycleScenario;

    private OrbitObject objectA;
    private float aX;
    private float aY;
    private double aRadians = Math.PI; //basically amount of the circle it has travelled, allows for logic without having the previous logical XY
    private Texture aTexture;

    private OrbitObject objectB;
    private float bX;
    private float bY;
    private double bRadians = 0d;
    private Texture bTexture;

    private float barycenterX;
    private float barycenterY;
    private final Texture barycenterTexture;

    /**
     * Purely ManualAB stuff
     */
    private final double manualConstant_defaultMassKilograms = 5;
    private final double manualConstant_defaultSemiMajorAxisMeters = 500;
    private double manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;

    private boolean valuesSet = false;



    public OrbitScreen(Core core) {
        this.core = core;

        earth = new OrbitObject(new Texture(Gdx.files.internal("orbit/earth.png")), 6371*1000, 5.972E24d);
        sun = new OrbitObject(new Texture(Gdx.files.internal("orbit/sun.png")), 696340*1000,5);
        moon = new OrbitObject(new Texture(Gdx.files.internal("orbit/moon.png")), 1737*1000,5);
        customizableObjectA = new OrbitObject(new Texture(Gdx.files.internal("orbit/circleA.png")), 5000*1000, manualConstant_defaultMassKilograms);
        customizableObjectB = new OrbitObject(new Texture(Gdx.files.internal("orbit/circleB.png")), 5000*1000, manualConstant_defaultMassKilograms);

        barycenterTexture = new Texture(Gdx.files.internal("orbit/barycenter.png"));
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        inputs(delta);
        logic(delta);
        draw(delta);


    }

    private void inputs(float delta) {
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
            core.camera.zoom += (float)(0.5 * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
            core.camera.zoom -= (float)(0.5 * delta);
        }

        //TODO CONDITION TO MAKE SURE THAT ONLY WHEN PRESSED
        if (true && scenario == OrbitScenario.manualAB && previousCycleScenario == OrbitScenario.manualAB) {

            manual_semiMajorAxisMeters = 500;
        }
    }

    private void logic(float delta) {
        if (scenario != previousCycleScenario) {
            //reset everything
            manual_semiMajorAxisMeters = manualConstant_defaultSemiMajorAxisMeters;
            customizableObjectA.updateMassKilograms(manualConstant_defaultMassKilograms);
            customizableObjectB.updateMassKilograms(manualConstant_defaultMassKilograms);
            aRadians = Math.PI;
            bRadians = 0d;
        }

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

        double aToBarycenter = semiMajorAxisMeters * ( objectB.getMassKilograms() / (objectB.getMassKilograms()+objectA.getMassKilograms()) );
        double bToBaryCenter = semiMajorAxisMeters - aToBarycenter;

        aX = (float)(barycenterX + (Math.cos(aRadians) * aToBarycenter));
        aY = (float)(barycenterY + (Math.sin(aRadians) * aToBarycenter));

        bX = (float)(barycenterX + (Math.cos(bRadians) * bToBaryCenter));
        bY = (float)(barycenterY + (Math.sin(bRadians) * bToBaryCenter));

        previousCycleScenario = scenario;
    }

    private void draw(float delta) {
        ScreenUtils.clear(Color.BLACK);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.camera.combined);

        core.camera.position.set(core.viewport.getWorldWidth()/2f, core.viewport.getWorldHeight()/2f, 0f);
        core.camera.update();

        Sprite aSprite = new Sprite(aTexture);
        aSprite.setOriginCenter();
        aSprite.setCenter(aX, aY);
        aSprite.setScale(0.04f);

        Sprite bSprite = new Sprite(bTexture);
        bSprite.setOriginCenter();
        bSprite.setCenter(bX, bY);
        bSprite.setScale(0.04f);

        Sprite barycenterSprite = new Sprite(barycenterTexture);
        barycenterSprite.setOriginCenter();
        barycenterSprite.setCenter(barycenterX, barycenterY);
        barycenterSprite.setScale(0.04f);

        core.batch.begin();

        aSprite.draw(core.batch);
        bSprite.draw(core.batch);
        barycenterSprite.draw(core.batch);

        core.batch.end();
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
