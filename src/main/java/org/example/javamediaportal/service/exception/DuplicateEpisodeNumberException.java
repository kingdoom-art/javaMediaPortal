package org.example.javamediaportal.service.exception;

public class DuplicateEpisodeNumberException extends RuntimeException {
    public DuplicateEpisodeNumberException(Integer number) {
        super("Duplicate episode number: " + number);
    }
}
