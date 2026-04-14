package the.alchemist.physproject.Screens;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.orbit.OrbitScreen;

public class MainMenuScreen implements Screen {
    private final Core core;

    public MainMenuScreen(Core core) {
        this.core = core;
    }

    @Override
    public void show() {
        TextureAtlas atlas = new TextureAtlas(Gdx.files.internal("atlas/customAtlas.atlas"));
        Skin skin = new Skin(atlas);
        BitmapFont white = new BitmapFont(Gdx.files.internal("fonts/white.fnt"), false);
        BitmapFont black = new BitmapFont(Gdx.files.internal("fonts/black.fnt"), false);

        FitViewport stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        Stage stage = new Stage(stageViewport);
        Gdx.input.setInputProcessor(stage);

        Table table = new Table(skin);
        table.setFillParent(true);
        table.center();




        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.WHITE);
        core.viewport.apply();
        core.batch.setProjectionMatrix(core.viewport.getCamera().combined);


        core.batch.begin();

        core.font.setColor(Color.RED);
        core.layout.setText(core.font, "Physics Project");
        core.font.draw(core.batch, core.layout, 0 - (core.layout.width / 2), 3);

        core.batch.end();

        if (Gdx.input.isTouched()) {
            core.setScreen(new OrbitScreen(core));
            dispose();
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

    }
}
