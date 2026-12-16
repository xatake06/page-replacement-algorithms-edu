package protocol;

import java.io.Serializable;
import java.util.List;

public record ReplacementRequest(
		List<Integer> initialFrames,
	    List<Integer> referenseSequence,
	    AlgorithmParams params
	) implements Serializable {
}
