package com.branchapp.userrepo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public record UserRepoResponse(
        @JsonProperty("user_name") String userName,
        @JsonProperty("display_name") String displayName,
        @JsonProperty("avatar") String avatar,
        @JsonProperty("geo_location") String geoLocation,
        @JsonProperty("email") String email,
        @JsonProperty("url") String url,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("repos") List<UserRepository> repos
) {
    public record UserRepository(String name, String url) {}

    public static class Builder {
        private String userName;
        private String displayName;
        private String avatar;
        private String geoLocation;
        private String email;
        private String url;
        private String createdAt;
        private final List<UserRepository> repos = new ArrayList<>();

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder avatar(String avatar) {
            this.avatar = avatar;
            return this;
        }

        public Builder geoLocation(String geoLocation) {
            this.geoLocation = geoLocation;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder createdAt(String createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public void addUserRepository(String name, String url) {
            this.repos.add(new UserRepository(name, url));
        }

        public UserRepoResponse build() {
            return new UserRepoResponse(
                    this.userName,
                    this.displayName,
                    this.avatar,
                    this.geoLocation,
                    this.email,
                    this.url,
                    this.createdAt,
                    List.copyOf(this.repos)
            );
        }
    }
}