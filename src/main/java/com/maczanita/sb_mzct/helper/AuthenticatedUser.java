package com.maczanita.sb_mzct.helper;

import com.maczanita.sb_mzct.security.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUser {

    public CustomUserDetails get() {
        return (CustomUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public Long getUserId() {
        return get().getId();
    }

    public Long getSucursalId() {
        return get().getSucursalId();
    }

    public String getRol() {
        return get().getRol();
    }
}
