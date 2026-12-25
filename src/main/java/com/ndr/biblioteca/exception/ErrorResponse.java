package com.ndr.biblioteca.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        int status,
        String mensaje,
        LocalDateTime timestamp
) {
}
