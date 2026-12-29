package sandbox3.bblaster.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.jme3.asset.AssetManager;
import com.jme3.asset.DesktopAssetManager;

import jme3utilities.debug.PointVisualizer;

final class NdSpeederDTest {

	private final AssetManager assets = new DesktopAssetManager(true);

	@Test
	void showsMarkersOnlyWhenAsked() {
		assertTrue(new NdSpeederD(assets, true).descendantMatches(PointVisualizer.class).stream().allMatch(
				PointVisualizer::isEnabled));
		assertFalse(new NdSpeederD(assets, false).descendantMatches(PointVisualizer.class).stream().anyMatch(
				PointVisualizer::isEnabled));
	}

	@Test
	void hiddenMarkersKeepTheSpawnPoints() {
		NdSpeederD shown = new NdSpeederD(assets, true);
		NdSpeederD hidden = new NdSpeederD(assets, false);

		assertEquals(
				shown.getControl(CtShipBlasterProjectiles.class).transforms(),
				hidden.getControl(CtShipBlasterProjectiles.class).transforms());
		assertEquals(
				shown.getControl(CtShipMissiles.class).transforms(),
				hidden.getControl(CtShipMissiles.class).transforms());
		assertEquals(
				shown.getControl(CtShipEmissions.class).offsets(),
				hidden.getControl(CtShipEmissions.class).offsets());
	}

}
