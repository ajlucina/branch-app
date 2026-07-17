package com.branchapp.userrepo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubUserResponse(
        String name,
        @JsonProperty("avatar_url")
        String avatarUrl,
        String location,
        String email,
        String url,
        @JsonProperty("created_at")
        String createdAt
) { }