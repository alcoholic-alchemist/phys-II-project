package the.alchemist.physproject.Screens;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.orbit.OrbitScreen;

public class MainMenuScreen implements Screen {
    private final Core core;

    private Stage stage;
    private Sprite backgroundSprite;

    public MainMenuScreen(Core core) {
        this.core = core;
    }

    @Override
    public void show() {
        FitViewport stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());


        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = core.font;
        labelStyle.fontColor = Color.RED;
        Label label = new Label("Physics Project - Oliver Klein\nPress Any Key to Start...", labelStyle);
        label.setFontScale(3f);

        Table table = new Table(core.skin);
        table.setFillParent(true);
        table.center();

        table.debug();
        table.add(label).pad(20f).expand();

        stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);

        stage.addActor(table);

        backgroundSprite = new Sprite(new Texture(Gdx.files.internal("menu/menuBackground.png")));
    }

    private void inputs(float delta) {
        stage.act();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            core.setScreen(new OrbitScreen(core));
            dispose();
        }
    }

    private void logic (float delta) {
        core.camera.position.set(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2, 0);

        backgroundSprite.setOriginCenter();
        backgroundSprite.setCenter(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2);
        System.out.println(core.camera.zoom);
        backgroundSprite.setScale(core.camera.zoom);
    }

    private void draw (float delta) {
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.viewport.getCamera().combined);

        ScreenUtils.clear(Color.WHITE);

        core.batch.begin();

        backgroundSprite.draw(core.batch);

        core.batch.end();

        stage.draw();
    }

    @Override
    public void dispose() {
        backgroundSprite.getTexture().dispose();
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
