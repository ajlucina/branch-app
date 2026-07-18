package com.branchapp.userrepo.exception;

public enum UserRepoErrorCode {
    USER_NOT_FOUND("User Not Found", "400"),
    RATE_LIMIT_EXCEEDED("Rate Limit Exceeded", "429"),
    HTTP_EXCEPTION("Server Error", "500");

    private final String description;
    private final String code;

    UserRepoErrorCode(String description, String code){
        this.description = description;
        this.code = code;
    }

    public String getDescription(){
        return this.description;
    }

    public String getCode(){
        return this.code;
    }
}
