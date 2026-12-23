package org.example.javamediaportal.service.exception;

public class InvalidCommentParentException extends RuntimeException {
    public InvalidCommentParentException(String id) {
        super("Comment " + id + " does not belong to the requested content");
    }
}
