package protocol;

import java.io.Serializable;
import java.util.List;

public record StepSnapshot(
		
		int stepCount,
		int page,
		List<Integer> frames,
		boolean pageFault) implements Serializable{
	
}
