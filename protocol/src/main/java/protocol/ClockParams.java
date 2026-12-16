package protocol;

import java.util.List;

public record ClockParams(
	List<Boolean> initialReferenceBits
) implements AlgorithmParams {
}
