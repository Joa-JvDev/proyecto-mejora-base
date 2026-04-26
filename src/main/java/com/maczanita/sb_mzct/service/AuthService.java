package com.maczanita.sb_mzct.service;

import com.maczanita.sb_mzct.dto.request.AuthRequest;
import com.maczanita.sb_mzct.dto.request.RefreshRequest;
import com.maczanita.sb_mzct.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);
    AuthResponse refreshToken(RefreshRequest request);

}
