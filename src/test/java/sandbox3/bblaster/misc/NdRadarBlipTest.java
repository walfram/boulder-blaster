package sandbox3.bblaster.misc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;

import jme3utilities.debug.PointVisualizer;

final class NdRadarBlipTest {

	private final NdRadarBlip blip = new NdRadarBlip(new DesktopAssetManager(true));

	@Test
	void isRedAboveTheGrid() {
		assertBlipAt(new Vector3f(3, 7, -5), ColorRGBA.Red);
	}

	@Test
	void isYellowBelowTheGrid() {
		assertBlipAt(new Vector3f(-3, -7, 5), ColorRGBA.Yellow);
	}

	@Test
	void canBeMovedAgain() {
		blip.moveTo(new Vector3f(3, 7, -5));

		assertBlipAt(new Vector3f(1, -2, 4), ColorRGBA.Yellow);
	}

	private void assertBlipAt(Vector3f position, ColorRGBA color) {
		blip.moveTo(position);
		blip.updateGeometricState();

		PointVisualizer marker = blip.descendantMatches(PointVisualizer.class).get(0);
		assertEquals(position, marker.getWorldTranslation());
		assertEquals(color, marker.copyColor(new ColorRGBA()));

		Geometry line = (Geometry) blip.getChild("line");
		assertEquals(color, line.getMaterial().getParamValue("Color"));
		assertClose(new Vector3f(position.x, 0, position.z), line.localToWorld(new Vector3f(), new Vector3f()));
		assertClose(position, line.localToWorld(new Vector3f(0, 1, 0), new Vector3f()));
	}

	private void assertClose(Vector3f expected, Vector3f actual) {
		assertTrue(expected.isSimilar(actual, 0.0001f), () -> "expected " + expected + " but was " + actual);
	}

}
