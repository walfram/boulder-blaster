package sandbox3.bblaster;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial.CullHint;
import com.jme3.ui.Picture;

/** Shows where to put the crosshair, so that the blasters hit the moving target. */
public final class StHudLead extends BaseAppState {

	private static final float SIZE = 48f;

	private final Node hud = new Node("hud-lead");

	public StHudLead(Node guiNode) {
		guiNode.attachChild(hud);
	}

	@Override
	protected void initialize(Application app) {
		Picture reticle = new Picture("lead-reticle");
		reticle.setImage(app.getAssetManager(), "textures/crosshair/crosshair094.png", true);
		reticle.getMaterial().setColor("Color", ColorRGBA.Orange);
		reticle.setWidth(SIZE);
		reticle.setHeight(SIZE);
		reticle.setLocalTranslation(-SIZE * 0.5f, -SIZE * 0.5f, 0f);

		hud.attachChild(reticle);
		hud.setCullHint(CullHint.Always);
	}

	@Override
	public void update(float tpf) {
		super.update(tpf);

		hud.setCullHint(CullHint.Always);
		getState(StTargetting.class).leadDirection().ifPresent(this::show);
	}

	private void show(Vector3f direction) {
		Camera camera = getApplication().getCamera();

		// behind the camera
		if (direction.dot(camera.getDirection()) <= 0f)
			return;

		// shots fly parallel to the line from the camera through the crosshair, so only the direction matters here
		Vector3f position = camera.getScreenCoordinates(camera.getLocation().add(direction.mult(1000f)));

		// parts outside the screen are not drawn
		hud.setLocalTranslation(position.setZ(1f));
		hud.setCullHint(CullHint.Never);
	}

	@Override
	protected void cleanup(Application app) {
	}

	@Override
	protected void onEnable() {
	}

	@Override
	protected void onDisable() {
	}

}
