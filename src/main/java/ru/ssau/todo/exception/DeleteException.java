package ru.ssau.todo.exception;

public class DeleteException extends RuntimeException {
    public DeleteException() {
        super("You can not delete these");
    }
}
