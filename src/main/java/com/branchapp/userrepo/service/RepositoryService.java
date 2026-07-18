package com.branchapp.userrepo.service;

import com.branchapp.userrepo.model.UserRepoResponse;

public interface RepositoryService {
    UserRepoResponse getUser(String user, boolean refresh);
}
