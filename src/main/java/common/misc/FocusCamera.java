package common.misc;

import com.jme3.bounding.BoundingSphere;
import com.jme3.bounding.BoundingVolume;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Spatial;

import jme3utilities.MyCamera;

// TODO refactor name to better reflect purpose
public final class FocusCamera {

	private final Camera camera;

	public FocusCamera(Camera camera) {
		this.camera = camera;
	}

	// https://stackoverflow.com/questions/2866350/move-camera-to-fit-3d-scene
	public void focusOn(Spatial target) {
		BoundingVolume worldBound = target.getWorldBound();
		Vector3f center = worldBound.getCenter();

		// the bound can be a box or a sphere, merging gives a sphere around either
		float radius = ((BoundingSphere) new BoundingSphere(0, center).merge(worldBound)).getRadius();

		// the sphere has to fit in the narrower direction of the view
		float tanY = FastMath.tan(MyCamera.fovY(camera) / 2f);
		float tanX = tanY * camera.getWidth() / camera.getHeight();
		float halfAngle = FastMath.atan(Math.min(tanX, tanY));

		float distance = radius / FastMath.sin(halfAngle);

		Vector3f offset = camera.getDirection().negate().mult(distance);

		Vector3f location = center.add(offset);

		camera.setLocation(location);
		camera.lookAt(center, Vector3f.UNIT_Y);
	}

}
