package com.branchapp.userrepo.mapper;

import com.branchapp.userrepo.exception.UserRepoErrorCode;
import com.branchapp.userrepo.model.ErrorResponse;
import feign.FeignException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GithubServerErrorMapper implements ExceptionMapper<FeignException> {

    @Override
    public Response toResponse(FeignException ex) {

        var errorCode = (ex.status() == 404)
                        ? UserRepoErrorCode.USER_NOT_FOUND
                        : UserRepoErrorCode.HTTP_EXCEPTION;

        var errorStatus = (ex.status() == 404)
                        ? Response.Status.NOT_FOUND
                        : Response.Status.INTERNAL_SERVER_ERROR;

        var errorResponse = new ErrorResponse.Builder()
                .errorCode(errorCode)
                .build();

        return Response.status(errorStatus)
                .entity(errorResponse)
                .build();
    }
}