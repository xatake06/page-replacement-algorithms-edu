package protocol;

import java.io.Serializable;

public record ReplacementResponse(
    boolean success,
    String errorMessage,
    ReplacementResult result
) implements Serializable {

    public static ReplacementResponse ok(ReplacementResult result) {
        return new ReplacementResponse(true, null, result);
    }

    public static ReplacementResponse error(String message) {
        return new ReplacementResponse(false, message, null);
    }
}
