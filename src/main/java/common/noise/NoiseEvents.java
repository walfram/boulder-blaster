package common.noise;

import com.simsilica.event.EventType;

public interface NoiseEvents {

	EventType<NoiseSettings> noiseChange = EventType.create("noiseChange", NoiseSettings.class);
	
}
