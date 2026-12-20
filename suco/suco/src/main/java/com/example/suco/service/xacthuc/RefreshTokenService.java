package com.example.suco.service.xacthuc;

import com.example.suco.model.RefreshTokens;
import com.example.suco.model.enums.RefreshTokenType;
import com.example.suco.repository.xacthuc.RefreshTokenRepository;
import com.example.suco.security.TokenProvider;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RefreshTokenService {

        private final RefreshTokenRepository refreshTokenRepository;

        private final TokenProvider tokenProvider;

        private final JwtDecoder jwtDecoder;

        public RefreshTokenService(
                        RefreshTokenRepository refreshTokenRepository,
                        TokenProvider tokenProvider,
                        JwtDecoder jwtDecoder) {

                this.refreshTokenRepository = refreshTokenRepository;
                this.tokenProvider = tokenProvider;
                this.jwtDecoder = jwtDecoder;
        }

        public String refreshAccessToken(String refreshTokenValue) {

                // 1. Decode và xác thực chữ ký, thời hạn JWT
                Jwt jwt = jwtDecoder.decode(refreshTokenValue);

                // 2. Kiểm tra issuer
                if (jwt.getIssuer() == null
                                || !"suco-backend".equals(jwt.getIssuer().toString())) {
                        throw new RuntimeException("JWT issuer không hợp lệ");
                }

                // 3. Chỉ chấp nhận Refresh Token
                if (!"REFRESH".equals(jwt.getClaimAsString("type"))) {
                        throw new RuntimeException("Không phải Refresh Token");
                }

                // 4. Kiểm tra loại tài khoản
                if (!RefreshTokenType.USER.name().equals(
                                jwt.getClaimAsString("accountType"))) {
                        throw new RuntimeException("Account type không hợp lệ");
                }

                String jti = jwt.getId();

                if (jti == null || jti.isBlank()) {
                        throw new RuntimeException("Refresh token không có jti");
                }

                // 5. Tìm JTI trong database
                RefreshTokens refreshToken = refreshTokenRepository
                                .findByJti(jti)
                                .orElseThrow(() -> new RuntimeException("Refresh token không tồn tại"));

                // 6. Kiểm tra UID
                if (!jwt.getSubject().equals(refreshToken.getAccountId())) {
                        throw new RuntimeException("Refresh token UID không hợp lệ");
                }

                // 7. Kiểm tra loại tài khoản trong database
                if (refreshToken.getAccountType() != RefreshTokenType.USER) {
                        throw new RuntimeException("Refresh token account type không hợp lệ");
                }

                // 8. Kiểm tra hạn sử dụng trong database
                if (refreshToken.getExpiresAt() == null
                                || !refreshToken.getExpiresAt().isAfter(Instant.now())) {
                        throw new RuntimeException("Refresh token đã hết hạn");
                }

                // 9. Cấp Access Token mới
                return tokenProvider.generateAccessToken(
                                refreshToken.getAccountId(),
                                refreshToken.getRole());
        }

        @Transactional
        public void deleteOldRefreshToken(
                        String accountId,
                        RefreshTokenType accountType) {
                refreshTokenRepository.deleteByAccountIdAndAccountType(
                                accountId,
                                accountType);
        }
}