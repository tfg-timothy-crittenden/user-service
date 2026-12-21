package com.timcritt.tfg.domain.exception;

public class UsernameChangeNotAllowedException extends IllegalArgumentException {

    public UsernameChangeNotAllowedException() {
        super("Username cannot be changed");
    }
}
