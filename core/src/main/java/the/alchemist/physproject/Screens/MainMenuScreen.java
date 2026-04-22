package the.alchemist.physproject.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.bankcurve.BankedCurvesScreen;
import the.alchemist.physproject.Screens.bankcurve.RampType;
import the.alchemist.physproject.Screens.orbit.OrbitExplainer;
import the.alchemist.physproject.Screens.orbit.OrbitScreen;

public class MainMenuScreen implements Screen {
    private final Core core;

    private Stage stage;

    private Sprite backgroundSprite;
    private Sprite orbitScreenSprite;
    private Sprite bankedCurvesScreenSprite;

    public MainMenuScreen(Core core) {
        this.core = core;
    }

    @Override
    public void show() {
        FitViewport stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = core.font;
        labelStyle.fontColor = Color.GOLD;
        Label label = new Label("Physics Project - Oliver Klein\nClick Which Centripetal Force Sim You Wish to Use", labelStyle);
        label.setAlignment(Align.center);
        label.setFontScale(2.5f);

        Table table = new Table(core.skin);
        table.align(Align.top);
        table.setFillParent(true);

        table.add(label).pad(20f);
        table.row();

        stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);

        stage.addActor(table);

        backgroundSprite = new Sprite(new Texture(Gdx.files.internal("menu/menuBackground.png")));
        orbitScreenSprite = new Sprite(new Texture(Gdx.files.internal("menu/orbitScreen1.png")));
        bankedCurvesScreenSprite = new Sprite(new Texture(Gdx.files.internal("menu/curvesScreen.png")));
    }

    private void inputs(float delta) {
        if (Gdx.input.isTouched()) {
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0f);
            core.camera.unproject(touchPos);
            if (touchPos.x > core.viewport.getWorldWidth() / 2) {
                core.camera.zoom = 1f;
                core.setScreen(new OrbitExplainer(core));
                dispose();
            } else if (touchPos.x < core.viewport.getWorldWidth() / 2) {
                core.camera.zoom = 1f;
                core.setScreen(new BankedCurvesScreen(core));
                dispose();
            }
        }
    }

    private void logic (float delta) {
        stage.act(delta);

        core.camera.position.set(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2, 0);

        backgroundSprite.setOriginCenter();
        backgroundSprite.setCenter(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2);
        backgroundSprite.setScale(core.camera.zoom);

        orbitScreenSprite.setOriginCenter();
        orbitScreenSprite.setCenter(3*core.viewport.getWorldWidth() / 4, core.viewport.getWorldHeight() / 2);
        orbitScreenSprite.setScale(core.camera.zoom*4);

        bankedCurvesScreenSprite.setOriginCenter();
        bankedCurvesScreenSprite.setCenter(core.viewport.getWorldWidth() / 4, core.viewport.getWorldHeight() / 2);
        bankedCurvesScreenSprite.setScale(core.camera.zoom * 4);
    }

    private void draw (float delta) {
        ScreenUtils.clear(Color.BLACK);

        core.viewport.apply();
        core.batch.setProjectionMatrix(core.viewport.getCamera().combined);

        core.batch.begin();

        backgroundSprite.draw(core.batch);
        orbitScreenSprite.draw(core.batch);
        bankedCurvesScreenSprite.draw(core.batch);

        core.batch.end();

        stage.draw();
    }

    @Override
    public void dispose() {
        backgroundSprite.getTexture().dispose();
        orbitScreenSprite.getTexture().dispose();
        bankedCurvesScreenSprite.getTexture().dispose();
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
