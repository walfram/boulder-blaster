package sandbox3.bblaster.misc;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Line;

import common.material.MtlUnshaded;
import jme3utilities.debug.PointVisualizer;

/** One object on the radar: a marker, and a line from it to the radar's grid. Can be moved, so it can be reused. */
public final class NdRadarBlip extends Node {

	private final PointVisualizer marker;
	private final Geometry line;

	public NdRadarBlip(AssetManager assetManager) {
		super("radar-blip");

		marker = new PointVisualizer(assetManager, 5, ColorRGBA.Red, null);
		attachChild(marker);

		// one unit high, scaled to the height of the marker
		line = new Geometry("line", new Line(new Vector3f(), Vector3f.UNIT_Y));
		line.setMaterial(new MtlUnshaded(assetManager, ColorRGBA.Red));
		attachChild(line);
	}

	public void moveTo(Vector3f position) {
		ColorRGBA color = position.y > 0 ? ColorRGBA.Red : ColorRGBA.Yellow;

		marker.setLocalTranslation(position);
		marker.setColor(color);

		line.setLocalTranslation(position.x, 0, position.z);
		line.setLocalScale(1, position.y, 1);
		line.getMaterial().setColor("Color", color);
	}

}
