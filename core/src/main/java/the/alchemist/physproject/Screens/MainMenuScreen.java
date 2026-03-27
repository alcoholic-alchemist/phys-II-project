package the.alchemist.physproject.Screens;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;

import the.alchemist.physproject.Core;
import the.alchemist.physproject.Screens.orbit.OrbitScreen;

public class MainMenuScreen implements Screen {
    private final Core core;

    public MainMenuScreen(Core core) {
        this.core = core;
        core.setScreen(null);
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLUE);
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
