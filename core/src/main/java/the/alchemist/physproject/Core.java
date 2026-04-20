package the.alchemist.physproject;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import the.alchemist.physproject.Screens.MainMenuScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Core extends Game {

    public SpriteBatch batch;
	public FitViewport viewport;
    public GlyphLayout layout;
    public OrthographicCamera camera;

    // Scene 2D related stuff
    private TextureAtlas customTextureAtlas;
    public Skin skin;
    public BitmapFont font;

    private TextureAtlas defaultAtlas;
    public Skin defaultSkin;


	public void create() {
		batch = new SpriteBatch();
        camera = new OrthographicCamera();
		viewport = new FitViewport(2560, 1440, camera);
        layout = new GlyphLayout();

        // Scene 2D initialization
        customTextureAtlas = new TextureAtlas(Gdx.files.internal("atlas/customAtlas.atlas"));
        skin = new Skin(customTextureAtlas);
        font = new BitmapFont(Gdx.files.internal("fonts/white.fnt"), false);

        defaultAtlas = new TextureAtlas(Gdx.files.internal("atlas/uiskin.atlas"));
        defaultSkin = new Skin(defaultAtlas);

		this.setScreen(new MainMenuScreen(this));
	}

	public void render() {super.render();}

	public void dispose() {
		batch.dispose();

        customTextureAtlas.dispose();
        skin.dispose();

        font.dispose();
        defaultAtlas.dispose();
        defaultSkin.dispose();
	}
}
