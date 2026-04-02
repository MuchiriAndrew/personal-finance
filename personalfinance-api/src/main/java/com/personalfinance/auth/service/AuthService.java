package com.personalfinance.auth.service;

import java.time.Instant;
import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.personalfinance.auth.dto.AuthResponse;
import com.personalfinance.auth.dto.AuthUserResponse;
import com.personalfinance.auth.dto.ForgotPasswordRequest;
import com.personalfinance.auth.dto.LoginRequest;
import com.personalfinance.auth.dto.LogoutRequest;
import com.personalfinance.auth.dto.RefreshTokenRequest;
import com.personalfinance.auth.dto.RegisterRequest;
import com.personalfinance.auth.dto.ResendVerificationRequest;
import com.personalfinance.auth.dto.ResetPasswordRequest;
import com.personalfinance.auth.entity.EmailVerificationToken;
import com.personalfinance.auth.entity.PasswordResetToken;
import com.personalfinance.auth.entity.RefreshToken;
import com.personalfinance.auth.repository.EmailVerificationTokenRepository;
import com.personalfinance.auth.repository.PasswordResetTokenRepository;
import com.personalfinance.auth.repository.RefreshTokenRepository;
import com.personalfinance.security.jwt.JwtService;
import com.personalfinance.user.entity.Role;
import com.personalfinance.user.entity.User;
import com.personalfinance.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final TokenService tokenService;
    private final ResendEmailService resendEmailService;
    private final long refreshTokenExpiration;
    private final long verificationTokenExpiration;
    private final long passwordResetTokenExpiration;
    private final String frontendBaseUrl;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            RefreshTokenRepository refreshTokenRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            TokenService tokenService,
            ResendEmailService resendEmailService,
            @org.springframework.beans.factory.annotation.Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpiration,
            @org.springframework.beans.factory.annotation.Value("${app.auth.verification-token-expiration:86400000}") long verificationTokenExpiration,
            @org.springframework.beans.factory.annotation.Value("${app.auth.password-reset-token-expiration:1800000}") long passwordResetTokenExpiration,
            @org.springframework.beans.factory.annotation.Value("${app.frontend.base-url:http://localhost:3000}") String frontendBaseUrl) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.tokenService = tokenService;
        this.resendEmailService = resendEmailService;
        this.refreshTokenExpiration = refreshTokenExpiration;
        this.verificationTokenExpiration = verificationTokenExpiration;
        this.passwordResetTokenExpiration = passwordResetTokenExpiration;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User(
                request.firstName().trim(),
                request.lastName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                Role.USER,
                false);
        User savedUser = userRepository.save(user);
        sendVerificationEmail(savedUser);
        return buildAuthResponse(savedUser, true);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));
        } catch (Exception exception) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Email is not verified. Please verify your account first.");
        }
        return buildAuthResponse(user, true);
    }

    public AuthUserResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
        return toUserResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken storedToken = findValidRefreshToken(request.refreshToken());
        User user = storedToken.getUser();
        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Email is not verified. Please verify your account first.");
        }
        storedToken.revoke();
        refreshTokenRepository.save(storedToken);
        return buildAuthResponse(user, true);
    }

    public void logout(LogoutRequest request) {
        String tokenHash = tokenService.hashToken(request.refreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = findValidVerificationToken(token);
        User user = verificationToken.getUser();
        user.markEmailVerified();
        verificationToken.markUsed();
        userRepository.save(user);
        emailVerificationTokenRepository.save(verificationToken);
    }

    public void resendVerificationEmail(ResendVerificationRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isEmailVerified()) {
            throw new IllegalArgumentException("Email is already verified");
        }
        sendVerificationEmail(user);
    }

    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        userRepository.findByEmail(normalizedEmail).ifPresent(this::sendPasswordResetEmail);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = findValidPasswordResetToken(request.token());
        User user = resetToken.getUser();
        user.updatePasswordHash(passwordEncoder.encode(request.newPassword()));
        resetToken.markUsed();
        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
        revokeAllActiveRefreshTokens(user);
    }

    private AuthResponse buildAuthResponse(User user, boolean rotateRefreshToken) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = rotateRefreshToken ? issueRefreshToken(user) : null;
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpiration(),
                toUserResponse(user));
    }

    private AuthUserResponse toUserResponse(User user) {
        return new AuthUserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name());
    }

    private String issueRefreshToken(User user) {
        String rawToken = tokenService.generateOpaqueToken();
        String tokenHash = tokenService.hashToken(rawToken);
        RefreshToken refreshToken = new RefreshToken(
                user,
                tokenHash,
                Instant.now().plusMillis(refreshTokenExpiration),
                false);
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    private RefreshToken findValidRefreshToken(String rawToken) {
        String tokenHash = tokenService.hashToken(rawToken);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if (storedToken.isRevoked()) {
            throw new BadCredentialsException("Refresh token is revoked");
        }
        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token has expired");
        }
        return storedToken;
    }

    private void sendVerificationEmail(User user) {
        String rawToken = tokenService.generateOpaqueToken();
        EmailVerificationToken token = new EmailVerificationToken(
                user,
                tokenService.hashToken(rawToken),
                Instant.now().plusMillis(verificationTokenExpiration),
                false);
        emailVerificationTokenRepository.save(token);

        String verifyLink = frontendBaseUrl + "/verify-email?token=" + rawToken;
        String subject = "Verify your Personal Finance account";
        String html = "<p>Welcome! Verify your account by clicking the link below:</p>"
                + "<p><a href=\"" + verifyLink + "\">Verify Email</a></p>";
        resendEmailService.sendEmail(user.getEmail(), subject, html);
    }

    private void sendPasswordResetEmail(User user) {
        String rawToken = tokenService.generateOpaqueToken();
        PasswordResetToken token = new PasswordResetToken(
                user,
                tokenService.hashToken(rawToken),
                Instant.now().plusMillis(passwordResetTokenExpiration),
                false);
        passwordResetTokenRepository.save(token);

        String resetLink = frontendBaseUrl + "/reset-password?token=" + rawToken;
        String subject = "Reset your Personal Finance password";
        String html = "<p>You requested a password reset. Click the link below:</p>"
                + "<p><a href=\"" + resetLink + "\">Reset Password</a></p>"
                + "<p>If you did not request this, you can ignore this email.</p>";
        resendEmailService.sendEmail(user.getEmail(), subject, html);
    }

    private EmailVerificationToken findValidVerificationToken(String rawToken) {
        String tokenHash = tokenService.hashToken(rawToken);
        EmailVerificationToken token = emailVerificationTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));
        if (token.isUsed()) {
            throw new IllegalArgumentException("Verification token has already been used");
        }
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token has expired");
        }
        return token;
    }

    private PasswordResetToken findValidPasswordResetToken(String rawToken) {
        String tokenHash = tokenService.hashToken(rawToken);
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset token"));
        if (token.isUsed()) {
            throw new IllegalArgumentException("Password reset token has already been used");
        }
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Password reset token has expired");
        }
        return token;
    }

    private void revokeAllActiveRefreshTokens(User user) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findByUserAndRevokedFalse(user);
        for (RefreshToken activeToken : activeTokens) {
            activeToken.revoke();
        }
        refreshTokenRepository.saveAll(activeTokens);
    }
}
