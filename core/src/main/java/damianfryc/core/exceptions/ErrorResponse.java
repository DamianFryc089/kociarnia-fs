package damianfryc.core.exceptions;

public record ErrorResponse(
        String message,
        long timestamp,
        Object details
) {
}