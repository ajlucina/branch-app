package com.branchapp.userrepo.exception;

public class UserNotFoundException extends RuntimeException {
    private String user;
    public UserNotFoundException(String user) {
        super("User Not Found");
    }

    public String getUser(){
        return user;
    }
}
