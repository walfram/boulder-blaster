package sandbox3.bblaster.weapons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.jme3.math.Vector3f;

final class LeadShotTest {

	@Test
	void aimsAheadOfTheTarget() {
		// 3-4-5 triangle: after one second both are at (300, 0, 400)
		Vector3f direction = shot(new Vector3f(0, 0, 400), new Vector3f(300, 0, 0), 3).direction().orElseThrow();

		assertTrue(direction.isSimilar(new Vector3f(0.6f, 0, 0.8f), 0.0001f), () -> "was " + direction);
	}

	@Test
	void aimsStraightAtTargetThatStandsStill() {
		assertEquals(Vector3f.UNIT_Z, shot(new Vector3f(0, 0, 400), new Vector3f(), 3).direction().orElseThrow());
	}

	@Test
	void reachesFurtherWhenTheTargetComesCloser() {
		Vector3f offset = new Vector3f(0, 0, 1700);

		assertTrue(shot(offset, new Vector3f(0, 0, -100), 3).direction().isPresent());
		assertTrue(shot(offset, new Vector3f(), 3).direction().isEmpty());
	}

	@Test
	void cannotHitTargetThatGetsAway() {
		assertTrue(shot(new Vector3f(0, 0, 400), new Vector3f(0, 0, 600), 1000).direction().isEmpty());
		assertTrue(shot(new Vector3f(0, 0, 400), new Vector3f(600, 0, 0), 1000).direction().isEmpty());
	}

	@Test
	void hasNoDirectionForTargetAtTheGun() {
		assertTrue(shot(new Vector3f(), new Vector3f(), 3).direction().isEmpty());
	}

	private LeadShot shot(Vector3f offset, Vector3f velocity, float lifetime) {
		return new LeadShot(offset, velocity, 500, lifetime);
	}

}
