package common.collision;

import com.jme3.bounding.BoundingBox;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.Axis;

public class InfiniteCollidable extends BoundingBox {

	// indexed by axis, each plane contains its axis: X is in X-Z, Y is in Y-Z, Z is in X-Z
	// X and Z have the same plane, because the ground plane contains both
	private static final Vector3f[] COLLIDABLE_EXTENTS = new Vector3f[] {
			new Vector3f(Float.POSITIVE_INFINITY, 0f, Float.POSITIVE_INFINITY),
			new Vector3f(0f, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
			new Vector3f(Float.POSITIVE_INFINITY, 0f, Float.POSITIVE_INFINITY) };

	public InfiniteCollidable() {
		this(new Vector3f(), Float.POSITIVE_INFINITY, 0, Float.POSITIVE_INFINITY);
	}

	public InfiniteCollidable(Vector3f center) {
		this(center, Float.POSITIVE_INFINITY, 0, Float.POSITIVE_INFINITY);
	}

	private InfiniteCollidable(Vector3f center, float xExtent, float yExtent, float zExtent) {
		super(center, xExtent, yExtent, zExtent);
	}

	/**
	 * An infinite plane that contains the given axis, not one that faces along it. Probably meant for dragging an object
	 * along that axis with the mouse, where the plane catches the cursor.
	 */
	public InfiniteCollidable(Vector3f center, Axis axis) {
		this(center, COLLIDABLE_EXTENTS[axis.index()]);
	}

	public InfiniteCollidable(Vector3f center, Vector3f extents) {
		this(center, extents.x, extents.y, extents.z);
	}

}
