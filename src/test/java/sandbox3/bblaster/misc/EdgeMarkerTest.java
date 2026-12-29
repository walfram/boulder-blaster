package sandbox3.bblaster.misc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

final class EdgeMarkerTest {

	private final Camera camera = new Camera(1600, 800);

	EdgeMarkerTest() {
		camera.setFrustumPerspective(45, 2, 1, 32768);
		camera.setLocation(new Vector3f(100, 50, -20));
		camera.lookAtDirection(new Vector3f(1, 0.5f, 2).normalizeLocal(), Vector3f.UNIT_Y);
	}

	@Test
	void isCenteredOnVisibleTarget() {
		Vector3f target = target(100, 50, 1000);
		Vector3f screen = camera.getScreenCoordinates(target);

		Vector3f marker = new EdgeMarker(camera, 72).position(target);

		assertEquals(screen.x - 36, marker.x, 0.01f);
		assertEquals(screen.y - 36, marker.y, 0.01f);
	}

	// the marker is 72 wide, so its corner can be at 0..1528 and 0..728
	@ParameterizedTest(name = "right {0}, up {1}, ahead {2}")
	@CsvSource({
			"800, 0, -1500, 1528, 364",
			"-800, 0, -1500, 0, 364",
			"0, 800, -1500, 764, 728",
			"0, -800, -1500, 764, 0",
			"5000, 0, 1000, 1528, 364",
			"0, -5000, 1000, 764, 0",
			"500, 500, -1000, 1128, 728" })
	void isOnTheEdgeInTheDirectionToTurn(float right, float up, float ahead, float x, float y) {
		Vector3f marker = new EdgeMarker(camera, 72).position(target(right, up, ahead));

		assertEquals(x, marker.x, 0.5f);
		assertEquals(y, marker.y, 0.5f);
	}

	@Test
	void staysOnScreenForTargetAtTheCamera() {
		Vector3f marker = new EdgeMarker(camera, 72).position(camera.getLocation().clone());

		assertTrue(marker.x >= 0 && marker.x <= 1528 && marker.y >= 0 && marker.y <= 728, () -> "was " + marker);
	}

	private Vector3f target(float right, float up, float ahead) {
		return camera.getLocation().add(camera.getLeft().mult(-right)).add(camera.getUp().mult(up)).add(
				camera.getDirection().mult(ahead));
	}

}
