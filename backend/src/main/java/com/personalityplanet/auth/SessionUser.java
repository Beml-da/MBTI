package com.personalityplanet.auth;

import com.personalityplanet.entity.AppUser;

public record SessionUser(long id, String username, String email, AppUser.Role role) {
    static SessionUser from(AppUser account) {
        return new SessionUser(account.getId(), account.getUsername(), account.getEmail(), account.getRole());
    }
}
