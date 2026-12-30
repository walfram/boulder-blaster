package sandbox3.bblaster.weapons;

import java.util.Optional;

import com.jme3.math.Vector3f;

/**
 * A shot at a target that moves in a straight line.
 *
 * @param offset   from the gun to the target
 * @param velocity of the target
 * @param speed    of the shot
 * @param lifetime how long the shot flies, in seconds
 */
public record LeadShot(Vector3f offset, Vector3f velocity, float speed, float lifetime) {

	/** Returns the direction to shoot in to hit the target, or nothing if the shot cannot reach it. */
	public Optional<Vector3f> direction() {
		double time = flightTime();

		// also false for NaN, when the target is faster than the shot and gets away
		if (time > 0 && time <= lifetime)
			return Optional.of(offset.add(velocity.mult((float) time)).normalizeLocal());

		return Optional.empty();
	}

	// solves |offset + velocity * time| = speed * time
	private double flightTime() {
		double closing = -offset.dot(velocity);
		double distanceSquared = offset.lengthSquared();
		double speeds = (double) speed * speed - velocity.lengthSquared();

		return distanceSquared / (Math.sqrt(closing * closing + speeds * distanceSquared) + closing);
	}

}
