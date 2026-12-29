package common.misc;

public final class PercentOf {

	private final float min;
	private final float max;
	private final float value;

	public PercentOf(float min, float max, float value) {
		this.min = min;
		this.max = max;
		this.value = value;
	}

	/** 0 at the minimum and 1 at the maximum. Values outside the range give less than 0 or more than 1. */
	public float value() {
		// an empty range has no parts to measure
		if (min == max)
			return 0f;

		return (value - min) / (max - min);
	}
	
}
