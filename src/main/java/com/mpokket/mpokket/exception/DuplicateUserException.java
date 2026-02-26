package com.mpokket.mpokket.exception;

public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String id) {
        super("User already exists with id: " + id);
    }
}