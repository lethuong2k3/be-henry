package com.victor_dev.henry.service.security;

import com.victor_dev.henry.dto.request.LoginRequest;
import com.victor_dev.henry.dto.request.RegistrationRequest;
import com.victor_dev.henry.dto.request.TokenPair;
import com.victor_dev.henry.dto.response.AuthenticationResponse;
import com.victor_dev.henry.dto.response.UserInfoResponse;
import com.victor_dev.henry.model.User;
import com.victor_dev.henry.repository.TokenRepo;
import com.victor_dev.henry.repository.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final TokenRepo tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepository;

    @Value("${jwt.expiration}")
    private long jwtExpirationMS;

    @Value("${jwt.refreshExpiration}")
    private long refreshTokenExpirationMS;


    public AuthService(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService, TokenRepo tokenRepository, PasswordEncoder passwordEncoder, UserRepo userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public AuthenticationResponse register(RegistrationRequest registraion) {

        // First check if the user already exist
        userRepository.findByEmail(registraion.getEmail())
                .ifPresent(user -> {
                    throw new RuntimeException("Email is already in use");
                });

        // Create new user
        User user = new User();
        user.setEmail(registraion.getEmail());
        user.setPassword(passwordEncoder.encode(registraion.getPassword()));
        user.setRole(registraion.getRole());

        userRepository.save(user);

        return authenticateUser(registraion.getEmail(), registraion.getPassword());

    }

    public AuthenticationResponse login(LoginRequest loginRequest) {
        return authenticateUser(loginRequest.getEmail(), loginRequest.getPassword());
    }

    private AuthenticationResponse authenticateUser(String username, String password) {
        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );

        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT token pair (access + refresh)
        TokenPair tokenPair = jwtTokenProvider.generateTokenPair(authentication);

        // Store token in Redis
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        tokenRepository.storeTokens(
                userDetails.getUsername(),
                tokenPair.getAccessToken(),
                tokenPair.getRefreshToken(),
                tokenPair.getAccessTokenExpirationMs(),
                tokenPair.getRefreshTokenExpirationMs()
        );

        return new AuthenticationResponse(
                tokenPair.getAccessToken(),
                tokenPair.getRefreshToken(),
                userDetails.getUsername(),
                userDetails.getAuthorities()
        );
    }

    public ResponseEntity<?> getUserInfo() {
        // Lấy user từ Authentication
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User is not authenticated");
        }

        String email = authentication.getName();

        // Lấy thông tin user từ DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Bạn có thể tạo 1 DTO riêng để trả về
        return ResponseEntity.ok(new UserInfoResponse(
                user.getId(),
                user.getEmail(),
                user.getName()
        ));
    }


    public void logout() {
        // Get Current authenticated User
        var userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // Remove all tokens for this user
        tokenRepository.removeAllTokens(userDetails.getUsername());
    }

    public ResponseEntity<?> refreshToken(String refreshToken) {
        // Validate the refresh token
        if(!jwtTokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.badRequest()
                    .body("Invalid refresh token");
        }

        // Check if token is blacklisted
        if(tokenRepository.isRefreshTokenBlacklisted(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("ERROR: Refresh token is blacklisted");
        }


        // Extract the username from refresh token
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);


        // Verify token matches stored token for user
        String storedRefreshToken = tokenRepository.getRefreshToken(username);

        if(storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("ERROR: Invalid refresh token");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // Create new authentication object
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());


        String newAccessToken = jwtTokenProvider.generateAccessToken(authToken);

        // Update access token in Redis
        tokenRepository.removeAccessToken(username);
        tokenRepository.storeTokens(
                username,
                newAccessToken,
                refreshToken,
                jwtExpirationMS,
                refreshTokenExpirationMS
        );

        return ResponseEntity.ok(new AuthenticationResponse(
                newAccessToken,
                refreshToken,
                username,
                userDetails.getAuthorities()
        ));
    }
}