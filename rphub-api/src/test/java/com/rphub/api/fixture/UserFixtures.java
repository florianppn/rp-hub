package com.rphub.api.fixture;

import com.rphub.api.entity.User;
import com.rphub.api.enums.Role;

import java.util.UUID;

public class UserFixtures {

    public static User createUser(Role role) {
        return new User(UUID.randomUUID().toString(), role);
    }

}
