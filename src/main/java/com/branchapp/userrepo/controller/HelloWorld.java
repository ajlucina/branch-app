package com.branchapp.userrepo.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.springframework.stereotype.Component;

@Component
@Path("/api")
public class HelloWorld {

    @GET
    @Path("/hello}")
    public String getUser() {
        return "Hello World";
    }
}