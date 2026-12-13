package com.etiqa.dp.common.exception;

/** Record does not exist, or belongs to someone else (we do not reveal which). Maps to the 404 page. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
