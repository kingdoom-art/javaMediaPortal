package org.example.javamediaportal.service.exception;

import java.util.UUID;

public class ContentNotFoundException extends RuntimeException {
    public ContentNotFoundException(String type, UUID id) {
        super(type + " with id " + id + " not found");
    }
}
