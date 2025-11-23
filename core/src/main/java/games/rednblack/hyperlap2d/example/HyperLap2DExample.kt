package games.rednblack.hyperlap2d.example

import com.artemis.ComponentMapper
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.Viewport
import games.rednblack.editor.renderer.SceneConfiguration
import games.rednblack.editor.renderer.SceneLoader
import games.rednblack.editor.renderer.components.MainItemComponent
import games.rednblack.editor.renderer.utils.ItemWrapper

/** [com.badlogic.gdx.ApplicationListener] implementation shared by all platforms. */
class HyperLap2DExample : ApplicationAdapter() {
    private var mSceneLoader: SceneLoader? = null
    private var mViewport: Viewport? = null
    private var mCamera: Camera? = null

    // Component mapper for accessing MainItemComponent
    private var mainItemMapper: ComponentMapper<MainItemComponent>? = null

    // Cycling variables - store entity IDs
    private var note4_0_entity = 0
    private var note2_0D_entity = 0
    private var note2_0U_entity = 0

    private var elapsedTime = 0f
    private var currentIndex = 0
    private val CYCLE_INTERVAL = 2.0f // 2 seconds

    override fun create() {
        //Create a basic camera and a viewport
        mCamera = OrthographicCamera()
        mViewport = ExtendViewport(360f, 640f, 0f, 0f, mCamera)

        //Initialize HyperLap2D's SceneLoader, all assets will be loaded here
        mSceneLoader = SceneLoader(SceneConfiguration())

        //Load the desired scene with custom viewport
        mSceneLoader!!.loadScene("MainScene", mViewport)

        //Initialize component mapper
        mainItemMapper = mSceneLoader!!.engine.getMapper(MainItemComponent::class.java)

        //Get root Entity and create the main `ItemWrapper` object
        val root = ItemWrapper(mSceneLoader!!.root, mSceneLoader!!.engine)

        //Retrieve the C3-4-0 entity from root
        val c3_4_0 = root.getChild("C3-4-0")

        //Access child components of C3-4-0 (nested children) and store their entity IDs
        val note4_0_wrapper = c3_4_0.getChild("4-0")
        val note2_0D_wrapper = c3_4_0.getChild("2-0D")
        val note2_0U_wrapper = c3_4_0.getChild("2-0U")

        // Get entity IDs
        note4_0_entity = note4_0_wrapper.entity
        note2_0D_entity = note2_0D_wrapper.entity
        note2_0U_entity = note2_0U_wrapper.entity

        //Initialize visibility - show only the first one
        showNoteAtIndex(0)
    }

    /**
     * Shows the note at the specified index and hides the others
     * Uses MainItemComponent's visible field to control visibility
     */
    private fun showNoteAtIndex(index: Int) {
        // Get the MainItemComponents for each entity
        val mainItem4_0 = mainItemMapper!![note4_0_entity]
        val mainItem2_0D = mainItemMapper!![note2_0D_entity]
        val mainItem2_0U = mainItemMapper!![note2_0U_entity]

        // Hide all notes first
        if (mainItem4_0 != null) mainItem4_0.visible = false
        if (mainItem2_0D != null) mainItem2_0D.visible = false
        if (mainItem2_0U != null) mainItem2_0U.visible = false

        // Show the selected note
        when (index) {
            0 -> if (mainItem4_0 != null) mainItem4_0.visible = true
            1 -> if (mainItem2_0D != null) mainItem2_0D.visible = true
            2 -> if (mainItem2_0U != null) mainItem2_0U.visible = true
        }
    }

    override fun render() {
        mCamera!!.update() //Update camera

        //Clear screen
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.15f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        //Cycle through notes every 2 seconds
        elapsedTime += Gdx.graphics.deltaTime
        if (elapsedTime >= CYCLE_INTERVAL) {
            elapsedTime = 0f
            currentIndex = (currentIndex + 1) % 3 // Cycle through 0, 1, 2
            showNoteAtIndex(currentIndex)
        }

        //Apply ViewPort and update SceneLoader's ECS engine
        mViewport!!.apply()
        mSceneLoader!!.engine.process()
    }

    override fun resize(width: Int, height: Int) {
        mViewport!!.update(width, height)
        if (width != 0 && height != 0) mSceneLoader!!.resize(width, height)
    }

    override fun dispose() {
        mSceneLoader!!.dispose()
    }
}
