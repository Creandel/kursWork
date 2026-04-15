package ru.ssau.todo.exception;

public class CommentEditException extends RuntimeException {
    public CommentEditException() {
        super("You can not edit this comment");
    }
}
