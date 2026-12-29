package common.vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.jme3.math.Vector3f;

final class RoundedVector3fTest {

	@Test
	void roundsAllThreeCoordinates() {
		Vector3f rounded = new RoundedVector3f(new Vector3f(1.26f, -1.24f, 7.77f), 10f).round();

		assertTrue(rounded.isSimilar(new Vector3f(1.3f, -1.2f, 7.8f), 0.0001f), () -> "was " + rounded);
	}

	@Test
	void leavesTheSourceUnchanged() {
		Vector3f source = new Vector3f(1.26f, 1.26f, 1.26f);

		new RoundedVector3f(source, 10f).round();

		assertEquals(new Vector3f(1.26f, 1.26f, 1.26f), source);
	}

}
