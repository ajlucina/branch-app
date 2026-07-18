package com.branchapp.userrepo.mapper;

import com.branchapp.userrepo.exception.RateLimitException;
import com.branchapp.userrepo.exception.UserRepoErrorCode;
import com.branchapp.userrepo.model.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class RateLimitExceptionMapper implements ExceptionMapper<RateLimitException> {

    @Override
    public Response toResponse(RateLimitException ex) {

        var errorResponse = new ErrorResponse.Builder()
                .errorCode(UserRepoErrorCode.RATE_LIMIT_EXCEEDED)
                .build();

        return Response.status(Response.Status.TOO_MANY_REQUESTS)
                    .entity(errorResponse)
                    .build();
    }
}
