package games.rednblack.hyperlap2d.example;

import com.artemis.ComponentMapper;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import games.rednblack.editor.renderer.SceneConfiguration;
import games.rednblack.editor.renderer.SceneLoader;
import games.rednblack.editor.renderer.components.MainItemComponent;
import games.rednblack.editor.renderer.utils.ItemWrapper;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class HyperLap2DExample extends ApplicationAdapter {
    private SceneLoader mSceneLoader;
    private Viewport mViewport;
    private Camera mCamera;

    // Component mapper for accessing MainItemComponent
    private ComponentMapper<MainItemComponent> mainItemMapper;

    // Cycling variables - store entity IDs
    private int note4_0_entity;
    private int note2_0D_entity;
    private int note2_0U_entity;

    private float elapsedTime = 0f;
    private int currentIndex = 0;
    private final float CYCLE_INTERVAL = 2.0f; // 2 seconds

    @Override
    public void create() {
        //Create a basic camera and a viewport
        mCamera = new OrthographicCamera();
        mViewport = new ExtendViewport(360, 640, 0, 0, mCamera);

        //Initialize HyperLap2D's SceneLoader, all assets will be loaded here
        mSceneLoader = new SceneLoader(new SceneConfiguration());

        //Load the desired scene with custom viewport
        mSceneLoader.loadScene("MainScene", mViewport);

        //Initialize component mapper
        mainItemMapper = mSceneLoader.getEngine().getMapper(MainItemComponent.class);

        //Get root Entity and create the main `ItemWrapper` object
        ItemWrapper root = new ItemWrapper(mSceneLoader.getRoot(), mSceneLoader.getEngine());

        //Retrieve the C3-4-0 entity from root
        ItemWrapper c3_4_0 = root.getChild("C3-4-0");

        //Access child components of C3-4-0 (nested children) and store their entity IDs
        ItemWrapper note4_0_wrapper = c3_4_0.getChild("4-0");
        ItemWrapper note2_0D_wrapper = c3_4_0.getChild("2-0D");
        ItemWrapper note2_0U_wrapper = c3_4_0.getChild("2-0U");

        // Get entity IDs
        note4_0_entity = note4_0_wrapper.getEntity();
        note2_0D_entity = note2_0D_wrapper.getEntity();
        note2_0U_entity = note2_0U_wrapper.getEntity();

        //Initialize visibility - show only the first one
        showNoteAtIndex(0);
    }

    /**
     * Shows the note at the specified index and hides the others
     * Uses MainItemComponent's visible field to control visibility
     */
    private void showNoteAtIndex(int index) {
        // Get the MainItemComponents for each entity
        MainItemComponent mainItem4_0 = mainItemMapper.get(note4_0_entity);
        MainItemComponent mainItem2_0D = mainItemMapper.get(note2_0D_entity);
        MainItemComponent mainItem2_0U = mainItemMapper.get(note2_0U_entity);

        // Hide all notes first
        if (mainItem4_0 != null) mainItem4_0.visible = false;
        if (mainItem2_0D != null) mainItem2_0D.visible = false;
        if (mainItem2_0U != null) mainItem2_0U.visible = false;

        // Show the selected note
        switch (index) {
            case 0:
                if (mainItem4_0 != null) mainItem4_0.visible = true;
                break;
            case 1:
                if (mainItem2_0D != null) mainItem2_0D.visible = true;
                break;
            case 2:
                if (mainItem2_0U != null) mainItem2_0U.visible = true;
                break;
        }
    }

    @Override
    public void render() {
        mCamera.update(); //Update camera

        //Clear screen
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.15f, 1.0f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //Cycle through notes every 2 seconds
        elapsedTime += Gdx.graphics.getDeltaTime();
        if (elapsedTime >= CYCLE_INTERVAL) {
            elapsedTime = 0f;
            currentIndex = (currentIndex + 1) % 3; // Cycle through 0, 1, 2
            showNoteAtIndex(currentIndex);
        }

        //Apply ViewPort and update SceneLoader's ECS engine
        mViewport.apply();
        mSceneLoader.getEngine().process();
    }

    @Override
    public void resize(int width, int height) {
        mViewport.update(width, height);
        if (width != 0 && height != 0)
            mSceneLoader.resize(width, height);
    }

    @Override
    public void dispose() {
        mSceneLoader.dispose();
    }
}
