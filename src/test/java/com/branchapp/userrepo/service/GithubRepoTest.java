package com.branchapp.userrepo.service;

import com.branchapp.userrepo.client.ClientUtil;
import com.branchapp.userrepo.client.GitHubClient;
import com.branchapp.userrepo.configuration.GitHubCache;
import com.branchapp.userrepo.configuration.GitHubRateLimiter;
import com.branchapp.userrepo.model.GitHubUserResponse;
import com.branchapp.userrepo.model.GithubConfig;
import com.branchapp.userrepo.model.UserRepoResponse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Collections;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class GithubRepoMethodSourceTest {

    @MockBean
    private GitHubCache gitHubCache;

    @MockBean
    private GitHubRateLimiter gitHubRateLimiter;

    @MockBean
    private GitHubClient gitHubClient;

    @Autowired
    private GithubConfig githubConfig;

    private static Stream<Arguments> provideUserScenarios() {
        return Stream.of(
                Arguments.of("Cache hit scenario", "octocat", true, false, "The Octocat"),
                Arguments.of("Cache miss, fetch remote", "ajlucina", false, false, "AJ Lucina"),
                Arguments.of("Force refresh bypasses cache", "jdoe", true, true, "John Doe")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideUserScenarios")
    void getUser_ParameterizedTest(String description, String username, boolean isCached, boolean refresh, String expectedName) {
        try (MockedStatic<ClientUtil> mockedClientUtil = mockStatic(ClientUtil.class)) {
            mockedClientUtil.when(() -> ClientUtil.createClient(anyString(), eq(GitHubClient.class)))
                    .thenReturn(gitHubClient);

            var githubRepo = new GithubRepo(githubConfig, gitHubCache, gitHubRateLimiter);

            setupMocks(username, isCached, refresh, expectedName);

            UserRepoResponse result = githubRepo.getUser(username, refresh);

            assertThat(result.userName()).isEqualTo(username);
            assertThat(result.displayName()).isEqualTo(expectedName);

            verifyInteractions(username, isCached, refresh);
        }
    }

    private void setupMocks(String username, boolean isCached, boolean refresh, String name) {
        if (isCached && !refresh) {
            when(gitHubCache.get(username)).thenReturn(
                    new UserRepoResponse.Builder().userName(username).displayName(name).build());
        } else {
            when(gitHubCache.get(username)).thenReturn(null);
            when(gitHubClient.getGithubUser(username)).thenReturn(
                    new GitHubUserResponse(name, "url", "loc", "email", "url", "2026-01-01"));
            when(gitHubClient.getGithubUserRepos(username)).thenReturn(Collections.emptyList());
        }
    }

    private void verifyInteractions(String username, boolean isCached, boolean refresh) {
        verify(gitHubCache, atLeastOnce()).get(username);

        if (!isCached || refresh) {
            verify(gitHubCache, times(1)).put(eq(username), any(UserRepoResponse.class));
        } else {
            verify(gitHubCache, never()).put(eq(username), any(UserRepoResponse.class));
        }
    }


}