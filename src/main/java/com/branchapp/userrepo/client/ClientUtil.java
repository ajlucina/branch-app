package com.branchapp.userrepo.client;

import feign.Feign;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;

public final class ClientUtil {
    private static final JacksonEncoder ENCODER = new JacksonEncoder();
    private static final JacksonDecoder DECODER = new JacksonDecoder();

    private ClientUtil() { }

    public static <T> T createClient(String baseUrl, Class<T> clientClass) {
        return Feign.builder()
                .encoder(ENCODER)
                .decoder(DECODER)
                .target(clientClass, baseUrl);
    }

}
