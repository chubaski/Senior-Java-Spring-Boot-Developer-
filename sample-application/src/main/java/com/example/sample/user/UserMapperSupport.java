package com.example.sample.user;

import java.util.Arrays;
import java.util.List;

public final class UserMapperSupport {

    private UserMapperSupport() {
    }

    public static List<String> rolesFromCsv(String roles) {
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
