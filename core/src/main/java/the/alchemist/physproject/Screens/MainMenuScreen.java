package the.alchemist.physproject.Screens;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.orbit.OrbitScreen;

public class MainMenuScreen implements Screen {
    private final Core core;

    private Stage stage;

    public MainMenuScreen(Core core) {
        this.core = core;
    }

    @Override
    public void show() {
        FitViewport stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());


        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = core.font;
        labelStyle.fontColor = Color.RED;
        Label label = new Label("Physics Project - Oliver Klein", labelStyle);

        Table table = new Table(core.skin);
        table.setFillParent(true);
        table.center();

        table.add(label).pad(20f).expand();

        stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);

        stage.addActor(table);
    }

    private void inputs(float delta) {
        stage.act();

        if (Gdx.input.isTouched()) {
            core.setScreen(new OrbitScreen(core));
            dispose();
        }
    }

    private void logic (float delta) {

    }

    private void draw (float delta) {
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.viewport.getCamera().combined);

        ScreenUtils.clear(Color.WHITE);

        core.batch.begin();



        core.batch.end();

        stage.draw();
    }

    @Override
    public void dispose() {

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
