package org.example.javamediaportal.service.exception;

public class ContentNotFoundException extends RuntimeException {
    public ContentNotFoundException(String type, Long id) {
        super(type + " with id " + id + " not found");
    }
}
