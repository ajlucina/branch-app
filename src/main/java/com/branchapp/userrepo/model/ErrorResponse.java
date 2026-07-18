package com.branchapp.userrepo.model;

import com.branchapp.userrepo.exception.UserRepoErrorCode;

public record ErrorResponse(String code, String message) {
    public static class Builder{
        private String code;
        private String message;

        public Builder errorCode(UserRepoErrorCode userRepoErrorCode){
            this.code = userRepoErrorCode.getCode();
            this.message = userRepoErrorCode.getDescription();
            return this;
        }

        public ErrorResponse build(){
            return new ErrorResponse(this.code, this.message);
        }
    }
}
