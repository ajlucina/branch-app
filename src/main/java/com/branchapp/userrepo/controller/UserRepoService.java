package com.branchapp.userrepo.controller;

import com.branchapp.userrepo.model.UserRepoResponse;
import com.branchapp.userrepo.service.RepositoryService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.springframework.stereotype.Component;

@Component
@Path("/api")
public class UserRepoService {
    private final RepositoryService remoteRepository;

    public UserRepoService(RepositoryService remoteRepository){
        this.remoteRepository = remoteRepository;
    }

    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON)
    public UserRepoResponse getUser(@PathParam("username") String user,
                                    @QueryParam("refresh")
                                    @DefaultValue("false")
                                    boolean refresh) {

        return remoteRepository.getUser(user, refresh);
    }
}