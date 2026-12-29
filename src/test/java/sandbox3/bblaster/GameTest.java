package sandbox3.bblaster;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.jme3.math.Transform;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.simsilica.lemur.Label;

import sandbox3.bblaster.boulders.CtBoulderHealth;

/**
 * Plays short scenes with the game's systems working together. All tests share one game, because each game takes a lot of
 * memory that is not freed afterwards. So a test cannot rely on how many boulders there are, or on their sizes.
 */
@TestInstance(Lifecycle.PER_CLASS)
final class GameTest {

	/** Outside the area where boulders are, so nothing else gets in the way. */
	private static final Vector3f FAR_AWAY = new Vector3f(0, 0, 20000);

	private final HeadlessGame game = new HeadlessGame();

	@BeforeAll
	void open() throws Exception {
		game.open();
	}

	@AfterAll
	void close() {
		game.close();
	}

	@Test
	void shotDamagesTheBoulderItHits() throws Exception {
		game.play(() -> {
			Spatial boulder = game.boulders().getFirst();
			float health = health(boulder);
			boulder.setLocalTranslation(FAR_AWAY);

			Spatial shot = shoot();
			game.collide();
			game.collide();

			assertEquals(health - Settings.projectileDamage, health(boulder));
			assertFalse(isInGame(shot));
		});
	}

	@Test
	void missedShotCannotHurtAnythingLater() throws Exception {
		game.play(() -> {
			Spatial shot = shoot();
			game.simulate(3.5f);
			assertFalse(isInGame(shot));

			Spatial boulder = game.boulders().getFirst();
			float health = health(boulder);
			boulder.setLocalTranslation(shot.getLocalTranslation());
			game.collide();

			assertEquals(health, health(boulder));
		});
	}

	@Test
	void totalCountsOnlyBoulders() throws Exception {
		game.play(() -> {
			StBoulders boulders = game.state(StBoulders.class);

			Spatial boulder = Collections.max(game.boulders(), Comparator.comparing(this::size));

			// follows one fragment down through the sizes
			while (size(boulder) > Settings.boulderMinRadius) {
				int before = boulders.boulderQuantity();
				game.destroy(boulder);
				assertEquals(before + 1, boulders.boulderQuantity());

				boulder = game.boulders().getLast();
			}

			// the smallest does not split
			int before = boulders.boulderQuantity();
			game.destroy(boulder);
			assertEquals(before - 1, boulders.boulderQuantity());
		});
	}

	@Test
	void targetPanelShowsDashesWithoutTarget() throws Exception {
		game.play(() -> {
			refreshPanel();
			assertEquals(4, dashes());

			Spatial boulder = game.boulders().getFirst();
			boulder.setLocalTranslation(game.getCamera().getLocation().add(game.getCamera().getDirection().mult(1000)));
			game.getRootNode().updateGeometricState();
			game.state(StTargetting.class).aquireTarget();
			Spatial target = game.state(StTargetting.class).currentTarget();
			refreshPanel();
			assertEquals(0, dashes());
			assertTrue(panelTexts().contains(target.getName()));

			game.destroy(target);
			refreshPanel();
			assertEquals(4, dashes());
			assertFalse(panelTexts().toString().contains("NaN"));
		});
	}

	@Test
	void radarReusesItsBlips() throws Exception {
		game.play(() -> {
			Node blips = (Node) ((Node) game.getRenderManager().getMainView("radar-view").getScenes().get(0)).getChild(
					"objects-wrap");
			List<Spatial> boulders = game.boulders();
			boulders.forEach(boulder -> boulder.setLocalTranslation(FAR_AWAY));

			showOnRadar(boulders.subList(0, 3));
			List<Spatial> first = List.copyOf(blips.getChildren());
			assertEquals(3, first.size());

			showOnRadar(boulders.subList(0, 3));
			assertSame(first.get(0), blips.getChild(0));
			assertSame(first.get(2), blips.getChild(2));

			boulders.get(0).setLocalTranslation(FAR_AWAY);
			boulders.get(1).setLocalTranslation(FAR_AWAY);
			showOnRadar(List.of());
			assertEquals(1, blips.getQuantity());

			showOnRadar(boulders.subList(0, 5));
			assertEquals(5, blips.getQuantity());
		});
	}

	private void showOnRadar(List<Spatial> boulders) {
		boulders.forEach(boulder -> boulder.setLocalTranslation(game.getCamera().getLocation().add(100, 100, 100)));
		game.state(StHudRadar.class).update(0);
	}

	private Spatial shoot() {
		game.state(StBlasters.class).spawnProjectiles(List.of(new Transform(FAR_AWAY)));
		return ((Node) game.getRootNode().getChild("projectiles")).getChildren().getLast();
	}

	private boolean isInGame(Spatial spatial) {
		return spatial.hasAncestor(game.getRootNode());
	}

	private float health(Spatial boulder) {
		return boulder.getControl(CtBoulderHealth.class).value();
	}

	private float size(Spatial boulder) {
		return boulder.getControl(CtBoulderHealth.class).max();
	}

	// without moving anything, so the target cannot be hit by another boulder
	private void refreshPanel() {
		game.state(StTargetting.class).update(0);
		game.getGuiNode().updateLogicalState(0);
	}

	private long dashes() {
		return panelTexts().stream().filter("-"::equals).count();
	}

	private List<String> panelTexts() {
		List<String> texts = new ArrayList<>();
		game.getGuiNode().getChild("hud-target").depthFirstTraversal(spatial -> {
			if (spatial instanceof Label label)
				texts.add(label.getText());
		});
		return texts;
	}

}
