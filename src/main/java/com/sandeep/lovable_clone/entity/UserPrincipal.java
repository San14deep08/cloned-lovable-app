package com.sandeep.lovable_clone.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;


@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
public class UserPrincipal implements UserDetails {
    final User user;
    List<GrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.user=user;
    }
    public UserPrincipal(User user, List<GrantedAuthority> authorities) {
        this.user=user;
        this.authorities=authorities;
    }

    @Override
    public  List<GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }
}
