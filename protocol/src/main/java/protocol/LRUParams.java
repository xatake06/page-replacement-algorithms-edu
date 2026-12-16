package protocol;

import java.util.List;

public record LRUParams(
		List<Integer> initialCallOrder
	) implements AlgorithmParams {
}
