package com.branchapp.userrepo.configuration;

import com.branchapp.userrepo.model.GithubConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean(name = "githubconfig")
    GithubConfig githubConfig(@Value("${github.baseurl}") String baseUrl,
                              @Value("${github.ratelimit}") int rateLimit,
                                @Value("${github.cache.ttl}") int timeToLive) {
        return new GithubConfig(baseUrl, rateLimit, timeToLive);
    }
}
