package algorithms;

import java.util.ArrayList;
import java.util.List;

import protocol.ReplacementResult;

public interface PageReplacementAlgorithm {
	
	String getName();
	
	String getDescription();
	
	ReplacementResult run(List<Integer> referenseSequence, List<Integer> initialFrames);
	
	default ReplacementResult run(List<Integer> referenseSequence, int frames) {
		List<Integer> emptyFrames = new ArrayList<>();
		for (int i = 0; i < frames; i++) {
			emptyFrames.add(-1);
		}
		return run(referenseSequence, emptyFrames);
	};
	

}
