package com.branchapp.userrepo.client;

import com.branchapp.userrepo.model.GitHubUserRepoResponse;
import com.branchapp.userrepo.model.GitHubUserResponse;
import feign.Param;
import feign.RequestLine;

import java.util.List;

public interface GitHubClient {

    @RequestLine("GET /{user}")
    GitHubUserResponse getGithubUser(@Param("user") String user);

    @RequestLine("GET /{user}/repos")
    List<GitHubUserRepoResponse> getGithubUserRepos(@Param("user") String user);
}
