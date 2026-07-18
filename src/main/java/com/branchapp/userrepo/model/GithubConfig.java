package com.branchapp.userrepo.model;

public record GithubConfig(String baseUrl, int rateLimit, int ttl) { }
