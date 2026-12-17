package com.personalityplanet.auth;

import java.util.List;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.personalityplanet.entity.AppUser;
import com.personalityplanet.mapper.AppUserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AuthService implements UserDetailsService {
    private final AppUserMapper users;
    private final PasswordEncoder passwords;

    AuthService(AppUserMapper users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    SessionUser register(Registration input) {
        var account = new AppUser();
        account.setUsername(input.username());
        account.setEmail(input.email());
        account.setPasswordHash(passwords.encode(input.password()));
        // The database assigns USER and enforces both unique keys, including concurrent registrations.
        users.insert(account);
        return new SessionUser(account.getId(), account.getUsername(), account.getEmail(), AppUser.Role.USER);
    }

    @Transactional
    public boolean changePassword(long userId, PasswordChange input) {
        // 串行校验同一账号的改密请求，防止两个请求都以旧密码通过验证。
        users.lockAccount(userId);
        var account = users.selectById(userId);
        if (account == null || !passwords.matches(input.currentPassword(), account.getPasswordHash())) {
            return false;
        }
        return users.update(null, Wrappers.<AppUser>lambdaUpdate()
                .eq(AppUser::getId, userId)
                .set(AppUser::getPasswordHash, passwords.encode(input.newPassword()))) == 1;
    }

    @Override
    public AccountDetails loadUserByUsername(String identifier) {
        SFunction<AppUser, String> field = identifier.contains("@") ? AppUser::getEmail : AppUser::getUsername;
        AppUser account = users.selectOne(Wrappers.<AppUser>lambdaQuery().eq(field, identifier));
        if (account == null) throw new UsernameNotFoundException("账号或密码不正确");
        return new AccountDetails(account);
    }

    static final class AccountDetails extends User implements AccountPrincipal {
        final SessionUser user;

        @Override
        public long accountId() { return user.id(); }

        AccountDetails(AppUser account) {
            super(account.getUsername(), account.getPasswordHash(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name())));
            user = SessionUser.from(account);
        }
    }
}
