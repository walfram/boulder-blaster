package sandbox3.bblaster.misc;

import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

/**
 * Screen position of a square marker, which is on the target when the target is visible, and otherwise on the edge of
 * the screen in the direction to turn to.
 */
public final class EdgeMarker {

	private final Camera camera;
	private final float size;

	public EdgeMarker(Camera camera, float size) {
		this.camera = camera;
		this.size = size;
	}

	/** Returns the lower left corner of the marker. */
	public Vector3f position(Vector3f target) {
		float maxX = (camera.getWidth() - size) * 0.5f;
		float maxY = (camera.getHeight() - size) * 0.5f;
		Vector3f center = new Vector3f(maxX, maxY, 0f);

		Vector3f offset = target.subtract(camera.getLocation());

		if (offset.dot(camera.getDirection()) > 0f) {
			Vector3f onScreen = camera.getScreenCoordinates(target).subtract(size * 0.5f, size * 0.5f, 0f);

			if (Math.abs(onScreen.x - maxX) <= maxX && Math.abs(onScreen.y - maxY) <= maxY)
				return onScreen.setZ(0f);
		}

		float right = -offset.dot(camera.getLeft());
		float up = offset.dot(camera.getUp());

		// exactly behind, any direction is equally good
		if (right == 0f && up == 0f)
			return center.setY(0f);

		float scale = Math.min(maxX / Math.abs(right), maxY / Math.abs(up));
		return center.add(right * scale, up * scale, 0f);
	}

}
