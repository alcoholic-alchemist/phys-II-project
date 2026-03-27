package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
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
    private final OrbitObject objectA;
    private final OrbitObject objectB;
    
    private OrbitScenario scenario = OrbitScenario.manualAB;

    private float aDrawX;
    private float aDrawY;
    private float aPercentageAroundRevolution; //basically amount of the circle it has travelled, allows for logic without having the previous logical XY
    private Texture aTexture;

    private float bDrawX;
    private float bDrawY;
    private float bPercentageAroundRevolution;
    private Texture bTexture;

    private float barycenterDrawX;
    private float barycenterDrawY;
    private final Texture barycenterTexture;

    private OrbitScenario previousCycleScenario;

    private boolean valuesSet = false;

    public OrbitScreen(Core core) {
        this.core = core;

        earth = new OrbitObject(new Texture(Gdx.files.internal("earth.png")), 6371*1000, 5.972E24d);
        sun = new OrbitObject(new Texture(Gdx.files.internal("sun.png")), 696340*1000,5);
        moon = new OrbitObject(new Texture(Gdx.files.internal("moon.png")), 1737*1000,5);
        objectA = new OrbitObject(new Texture(Gdx.files.internal("circleA.png")), 5000*1000,5);
        objectB = new OrbitObject(new Texture(Gdx.files.internal("circleB.png")), 5000*1000,5);
        barycenterTexture = new Texture(Gdx.files.internal("barycenter.png"));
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
    }

    private void logic(float delta) {

        OrbitObject aObject;
        OrbitObject bObject;
        double semiMajor;

        switch (scenario) {
            case sunEarth:
                aObject = sun;
                bObject = earth;
                semiMajor = 149597870700d;
                break;
            case earthMoon:
                aObject = earth;
                bObject = moon;
                semiMajor = 384400000d;
                break;
            default:
                aObject = objectA;
                bObject = objectB;
                semiMajor = 500d; //TODO
                break;
        }

        aTexture = aObject.getTexture();
        bTexture = bObject.getTexture(); 

        double aToBarycenter = semiMajor*(bObject.getMassKilograms()/(bObject.getMassKilograms()+aObject.getMassKilograms()));
        double bToBaryCenter 

        previousCycleScenario = scenario;
        
    }

    private void draw(float delta) {
        ScreenUtils.clear(Color.WHITE);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.viewport.getCamera().combined);

        core.batch.begin();
        core.batch.draw(aTexture, aDrawX, aDrawY);
        core.batch.draw(bTexture, bDrawX, bDrawY);
        core.batch.draw(barycenterTexture, barycenterDrawX, barycenterDrawY);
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

        private void updateMassKilograms(float mass) {
            this.mass = mass;
        }
    }
}
