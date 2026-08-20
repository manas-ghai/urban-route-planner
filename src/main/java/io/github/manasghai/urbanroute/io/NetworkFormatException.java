package io.github.manasghai.urbanroute.io;

import java.io.Serial;

/** Indicates invalid stop or connection data in an input network. */
public final class NetworkFormatException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public NetworkFormatException(String message) {
        super(message);
    }

    public NetworkFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
