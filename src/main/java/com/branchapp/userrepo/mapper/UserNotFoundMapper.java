package com.branchapp.userrepo.mapper;

import com.branchapp.userrepo.exception.UserNotFoundException;
import com.branchapp.userrepo.exception.UserRepoErrorCode;
import com.branchapp.userrepo.model.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class UserNotFoundMapper implements ExceptionMapper<UserNotFoundException> {

    @Override
    public Response toResponse(UserNotFoundException ex) {

        var errorResponse = new ErrorResponse.Builder()
                .errorCode(UserRepoErrorCode.USER_NOT_FOUND)
                .build();

        return Response.status(Response.Status.NOT_FOUND)
                .entity(errorResponse)
                .build();
    }
}
