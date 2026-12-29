package sandbox3.bblaster;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.jme3.scene.Geometry;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;

import sandbox3.bblaster.misc.CtCollision;

final class StCollisionTest {

	private final StCollision collisions = new StCollision();

	/** Every reported hit, as "who was hit by whom". */
	private final List<String> hits = new ArrayList<>();

	@Test
	void bothSidesOfCollisionAreTold() {
		register(solid("a", 0), solid("b", 1));

		collisions.update(0);

		assertEquals(List.of("b by a", "a by b"), hits);
	}

	@Test
	void shotRegisteredFirstHitsOnlyOne() {
		register(shot(0), solid("left", -1.5f), solid("right", 1.5f));

		collisions.update(0);

		assertEquals(List.of("left by shot"), hits);
	}

	@Test
	void shotRegisteredLastHitsOnlyOne() {
		register(solid("left", -1.5f), solid("right", 1.5f), shot(0));

		collisions.update(0);

		assertEquals(List.of("left by shot"), hits);
	}

	@Test
	void unregisteredObjectHitsNothing() {
		Spatial gone = solid("gone", 0);
		register(gone, solid("a", 1));

		collisions.unregister(gone);
		collisions.update(0);
		collisions.update(0);

		assertEquals(List.of(), hits);
	}

	private void register(Spatial... spatials) {
		for (Spatial spatial : spatials)
			collisions.register(spatial);

		// new objects take part from the next update on
		collisions.update(0);
	}

	private Spatial solid(String name, float x) {
		Spatial spatial = box(name, x);
		spatial.addControl(new CtCollision((other, collision) -> hits.add(name + " by " + other.getName())));
		return spatial;
	}

	private Spatial shot(float x) {
		Spatial spatial = box("shot", x);
		spatial.addControl(new CtCollision((other, collision) -> collisions.unregister(spatial)));
		return spatial;
	}

	private Spatial box(String name, float x) {
		Spatial spatial = new Geometry(name, new Box(1, 1, 1));
		spatial.setLocalTranslation(x, 0, 0);
		spatial.updateGeometricState();
		return spatial;
	}

}
