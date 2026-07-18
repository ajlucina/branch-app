package com.branchapp.userrepo.configuration;

import com.branchapp.userrepo.model.GithubConfig;
import com.branchapp.userrepo.model.UserRepoResponse;
import com.branchapp.userrepo.util.TtlCache;
import org.springframework.stereotype.Component;

@Component
public class GitHubCache extends TtlCache<String, UserRepoResponse> {

    public GitHubCache(GithubConfig githubConfig){
        super(githubConfig.ttl());
    }
}
