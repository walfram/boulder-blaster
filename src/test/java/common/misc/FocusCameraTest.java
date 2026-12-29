package common.misc;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.FloatBuffer;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.jme3.bounding.BoundingSphere;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer.Type;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Sphere;
import com.jme3.util.BufferUtils;

final class FocusCameraTest {

	@ParameterizedTest(name = "{0}x{1}, {2} degrees")
	@CsvSource({ "1600, 800, 45", "1600, 800, 100", "600, 1000, 45", "600, 1000, 100" })
	void fitsWholeObjectInView(int width, int height, float fieldOfView) {
		Geometry box = new Geometry("box", new Box(10, 4, 6));
		box.setLocalTranslation(100, 50, 20);

		Geometry sphere = new Geometry("sphere", new Sphere(16, 16, 10));
		sphere.setModelBound(new BoundingSphere(10, new Vector3f()));
		sphere.setLocalTranslation(60, 0, 0);

		Node group = new Node("group away from its origin");
		group.attachChild(box.clone());
		group.attachChild(sphere.clone());

		assertFits(box, width, height, fieldOfView);
		assertFits(sphere, width, height, fieldOfView);
		assertFits(group, width, height, fieldOfView);
	}

	private void assertFits(Spatial target, int width, int height, float fieldOfView) {
		target.updateGeometricState();

		Camera camera = new Camera(width, height);
		camera.setFrustumPerspective(fieldOfView, (float) width / height, 0.1f, 32768f);
		camera.setLocation(new Vector3f(10, 200, -300));
		camera.lookAt(new Vector3f(), Vector3f.UNIT_Y);

		new FocusCamera(camera).focusOn(target);

		target.depthFirstTraversal(spatial -> {
			if (spatial instanceof Geometry geometry)
				assertVisible(geometry, camera);
		});
	}

	private void assertVisible(Geometry geometry, Camera camera) {
		FloatBuffer positions = (FloatBuffer) geometry.getMesh().getBuffer(Type.Position).getData();

		for (Vector3f vertex : BufferUtils.getVector3Array(positions)) {
			Vector3f world = geometry.localToWorld(vertex, new Vector3f());
			Vector3f screen = camera.getScreenCoordinates(world);

			boolean ahead = world.subtract(camera.getLocation()).dot(camera.getDirection()) > 0;
			boolean inside = screen.x >= -0.1f && screen.x <= camera.getWidth() + 0.1f && screen.y >= -0.1f
					&& screen.y <= camera.getHeight() + 0.1f;

			assertTrue(ahead && inside, () -> geometry.getName() + " is cut off at " + screen);
		}
	}

}
