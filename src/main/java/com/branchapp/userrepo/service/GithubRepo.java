package com.branchapp.userrepo.service;

import com.branchapp.userrepo.client.ClientUtil;
import com.branchapp.userrepo.client.GitHubClient;
import com.branchapp.userrepo.configuration.GitHubCache;
import com.branchapp.userrepo.configuration.GitHubRateLimiter;
import com.branchapp.userrepo.exception.RateLimitException;
import com.branchapp.userrepo.exception.UserNotFoundException;
import com.branchapp.userrepo.model.GitHubUserResponse;
import com.branchapp.userrepo.model.GithubConfig;
import com.branchapp.userrepo.model.UserRepoResponse;
import org.springframework.stereotype.Service;


@Service
public class GithubRepo implements RepositoryService {

    private final GitHubClient gitHubClient;
    private final GitHubCache gitHubCache;
    private final GitHubRateLimiter gitHubRateLimiter;

    private final static String rateLimitKey = "githubApiLimitKey";

    public GithubRepo(GithubConfig githubConfig, GitHubCache gitHubCache, GitHubRateLimiter gitHubRateLimiter) {
        this.gitHubCache = gitHubCache;
        this.gitHubRateLimiter = gitHubRateLimiter;
        this.gitHubClient = ClientUtil.createClient(githubConfig.baseUrl(), GitHubClient.class);
    }

    @Override
    public UserRepoResponse getUser(String user, boolean refresh) {

        var userRepoResponse = gitHubCache.get(user);
        return !refresh && userRepoResponse != null
                ? userRepoResponse
                : getUserFromGithub(user);
    }

    private UserRepoResponse getUserFromGithub(String user) {
        if(gitHubRateLimiter.exceededRequests(rateLimitKey))
            throw new RateLimitException("Rate Limit Exceeded");

        var githubUser = getGithubUser(user);
        var gitHubRepoList = gitHubClient.getGithubUserRepos(user);

        var userResponse = new UserRepoResponse.Builder()
                .userName(user)
                .displayName(githubUser.name())
                .avatar(githubUser.avatarUrl())
                .geoLocation(githubUser.location())
                .email(githubUser.email())
                .url(githubUser.url())
                .createdAt(githubUser.createdAt());

        if (gitHubRepoList != null) {
            gitHubRepoList.forEach(gitRepo -> userResponse.addUserRepository(gitRepo.name(), gitRepo.url()));
        }

        var userRepoResponse = userResponse.build();
        gitHubCache.put(user, userRepoResponse);

        return userRepoResponse;
    }

    private GitHubUserResponse getGithubUser(String user){
        var gitHubUserResponse = gitHubClient.getGithubUser(user);

        if (gitHubUserResponse == null)
            throw new UserNotFoundException("User Not Found");

        return gitHubUserResponse;
    }
}