package com.example.doodle.support;

/** Simple exception types for 400/404 mapping. */
public class Exceptions {
    public static class NotFoundException extends RuntimeException { public NotFoundException(String m){super(m);} }
    public static class BadRequestException extends RuntimeException { public BadRequestException(String m){super(m);} }
}
