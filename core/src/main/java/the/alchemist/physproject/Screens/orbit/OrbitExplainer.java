package the.alchemist.physproject.Screens.orbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import the.alchemist.physproject.Core;

public class OrbitExplainer implements Screen {
    private final Core core;
    public OrbitExplainer(Core core) {
        this.core = core;
    }

    private Stage stage;
    private FitViewport stageViewport;

    private TextButton skipButton;
    private TextButton nextButton;

    private boolean nextButtonPressed = false;
    private boolean lastPhoto = false;

    Texture[] photos;
    private static final int photoAmount = 7;
    private int currentPhoto = 0;

    Sprite currentPhotoSprite;

    @Override
    public void show() {
        stageViewport = new FitViewport(core.viewport.getWorldWidth(), core.viewport.getWorldHeight());
        stage = new Stage(stageViewport);

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = core.skin.getDrawable("buttonUp");
        textButtonStyle.down = core.skin.getDrawable("buttonDown");
        textButtonStyle.pressedOffsetX = 1f;
        textButtonStyle.pressedOffsetY = -1f;
        textButtonStyle.font = core.font;
        textButtonStyle.fontColor = Color.BLACK;

        nextButton = new TextButton("Next", textButtonStyle);
        nextButton.pad(20f);
        nextButton.getLabel().setFontScale(1f);
        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nextButtonPressed = true;
            }
        });

        skipButton = new TextButton("Skip", textButtonStyle);
        skipButton.pad(20f);
        skipButton.getLabel().setFontScale(1f);
        skipButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                core.camera.zoom = 1f;
                core.setScreen(new OrbitScreen(core));
                dispose();
            }
        });

        Table root = new Table(core.skin);
        root.setFillParent(true);
        root.align(Align.bottomRight);
        root.add(skipButton).pad(20f);
        root.add(nextButton).pad(20f);

        stage.addActor(root);

        Gdx.input.setInputProcessor(stage);

        photos = new Texture[photoAmount];
        photos[0] = new Texture("orbit/explainer/0.jpg");
        photos[1] = new Texture("orbit/explainer/1.jpg");
        photos[2] = new Texture("orbit/explainer/2.jpg");
        photos[3] = new Texture("orbit/explainer/3.jpg");
        photos[4] = new Texture("orbit/explainer/4.jpg");
        photos[5] = new Texture("orbit/explainer/5.jpg");
        photos[6] = new Texture("orbit/explainer/6.jpg");



        currentPhotoSprite = new Sprite(photos[0]);
    }

    @Override
    public void render(float delta) {
        stage.act();

        if (lastPhoto) {
            nextButton.setText("Finish");

            skipButton.remove();
        }

        if (nextButtonPressed && !lastPhoto) {
            nextButtonPressed = false;
            currentPhoto = currentPhoto + 1;
            currentPhotoSprite.setTexture(photos[currentPhoto]);
            if (currentPhoto + 1 == photos.length) {
                lastPhoto = true;
            }
        } else if (nextButtonPressed && lastPhoto) {
            nextButtonPressed = false;
            core.camera.zoom = 1f;
            core.setScreen(new OrbitScreen(core));
            dispose();
        }

        currentPhotoSprite.setCenter(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2);


        ScreenUtils.clear(Color.WHITE);
        core.camera.position.set(core.viewport.getWorldWidth() / 2, core.viewport.getWorldHeight() / 2, 0);
        core.camera.update();

        core.batch.begin();
        currentPhotoSprite.draw(core.batch);
        core.batch.end();

        stage.draw();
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
        for (Texture photo : photos) {
            photo.dispose();
        }
    }
}
