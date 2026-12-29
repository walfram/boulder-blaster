package common.misc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

final class PercentOfTest {

	@ParameterizedTest(name = "{2} in {0}..{1} is {3}")
	@CsvSource({
			"0, 10, 0, 0",
			"0, 10, 2.5, 0.25",
			"0, 10, 10, 1",
			"0, 10, -5, -0.5",
			"0, 10, 15, 1.5",
			"10, 0, 5, 0.5",
			"5, 5, 5, 0",
			"5, 5, 7, 0" })
	void measuresTheValueInTheRange(float min, float max, float value, float expected) {
		assertEquals(expected, new PercentOf(min, max, value).value(), 0.0001f);
	}

}
