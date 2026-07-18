package com.branchapp.userrepo.configuration;

import com.branchapp.userrepo.model.GithubConfig;
import com.branchapp.userrepo.util.RateLimiter;
import org.springframework.stereotype.Component;

@Component
public class GitHubRateLimiter extends RateLimiter<String> {

    public GitHubRateLimiter(GithubConfig githubConfig){
        super(githubConfig.rateLimit(), 60);
    }
}
