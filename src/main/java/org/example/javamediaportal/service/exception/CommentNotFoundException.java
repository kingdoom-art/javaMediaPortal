package org.example.javamediaportal.service.exception;

public class CommentNotFoundException extends RuntimeException {
    public CommentNotFoundException(String id) {
        super("Comment with id " + id + " not found");
    }
}
