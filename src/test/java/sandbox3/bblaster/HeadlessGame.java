package sandbox3.bblaster;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.function.Executable;

import com.jme3.app.state.AppState;
import com.jme3.collision.CollisionResult;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;
import com.jme3.system.NullContext;

import sandbox3.bblaster.misc.CtCollision;
import sandbox3.bblaster.weapons.CtDamagePayload;

/** The real game without a window, sound or input. */
final class HeadlessGame extends BoulderBlasterApp implements AutoCloseable {

	private static final float FRAME = 1f / 60f;

	private final CompletableFuture<Boolean> started = new CompletableFuture<>();

	HeadlessGame() {
		super(false);
	}

	void open() throws Exception {
		AppSettings settings = new AppSettings(true);
		settings.setAudioRenderer(null);
		setSettings(settings);

		// draws nothing, but does not say so, because Lemur skips its input setup when it knows that there is no window
		context = new NullContext() {
			@Override
			public Type getType() {
				return Type.Display;
			}
		};
		context.setSettings(settings);
		context.setSystemListener(this);
		context.create(false);

		started.get(30, TimeUnit.SECONDS);
	}

	@Override
	public void simpleUpdate(float tpf) {
		started.complete(true);
	}

	@Override
	public void handleError(String message, Throwable error) {
		started.completeExceptionally(error);
		stop(false);
	}

	/** Runs a whole scenario on the game's thread, so no other frames happen in between. */
	void play(Executable scenario) throws Exception {
		CompletableFuture<Boolean> finished = new CompletableFuture<>();

		enqueue(() -> {
			try {
				scenario.execute();
				finished.complete(true);
			} catch (Throwable failure) {
				// the engine would take a failed assertion for a crash, and stop the game for the other tests too
				finished.completeExceptionally(failure);
			}
		});

		finished.get(30, TimeUnit.SECONDS);
	}

	/** Moves the game forward. Only for use inside {@link #play}. */
	void simulate(float seconds) {
		for (float time = 0; time < seconds; time += FRAME) {
			stateManager.update(FRAME);
			rootNode.updateLogicalState(FRAME);
			guiNode.updateLogicalState(FRAME);
			rootNode.updateGeometricState();
			guiNode.updateGeometricState();
		}
	}

	/** Checks for collisions without moving anything. */
	void collide() {
		rootNode.updateGeometricState();
		state(StCollision.class).update(0);
	}

	<T extends AppState> T state(Class<T> type) {
		return stateManager.getState(type);
	}

	List<Spatial> boulders() {
		return state(StBoulders.class).objectsNear(new Vector3f(), Float.POSITIVE_INFINITY);
	}

	void destroy(Spatial boulder) {
		Node bomb = new Node("bomb");
		bomb.addControl(new CtDamagePayload(Float.MAX_VALUE));
		boulder.getControl(CtCollision.class).collideWith(bomb, new CollisionResult());
	}

	@Override
	public void close() {
		stop(false);
	}

}
