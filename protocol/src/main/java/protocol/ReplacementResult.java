package protocol;

import java.io.Serializable;
import java.util.List;

public record ReplacementResult(
		
	    String algorithmName,
	    int totalPageFaults,
	    List<StepSnapshot> steps) implements Serializable{

}
