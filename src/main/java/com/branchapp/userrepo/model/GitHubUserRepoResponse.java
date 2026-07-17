package com.branchapp.userrepo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubUserRepoResponse(String name,
                                     @JsonProperty("html_url") String url) {
}
