package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.LoginRequest;
import com.glowlab.backend.dto.request.RegisterRequest;
import com.glowlab.backend.dto.response.JwtResponse;
import com.glowlab.backend.dto.response.MessageResponse;
import com.glowlab.backend.entity.User;
import com.glowlab.backend.repository.UserRepository;
import com.glowlab.backend.security.JwtUtils;
import com.glowlab.backend.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor // Tự động inject các field final (Thay cho @Autowired)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    // XỬ LÝ ĐĂNG NHẬP
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        // 1. Xác thực qua AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        // 2. Set vào Context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Sinh Token
        String jwt = jwtUtils.generateToken(loginRequest.getEmail());

        // 4. Lấy thông tin User
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        // 5. Trả về Response
        return new JwtResponse(jwt, 
                               userRepository.findByEmail(userDetails.getUsername()).get().getId(),
                               userDetails.getUsername(), 
                               role);
    }

    // XỬ LÝ ĐĂNG KÝ
    public MessageResponse registerUser(RegisterRequest signUpRequest) {
        // 1. Check trùng Email
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // 2. Xử lý Role
        String strRole = signUpRequest.getRole();
        String role = "MEMBER"; // Mặc định là Member

        if (strRole != null && strRole.equalsIgnoreCase("admin")) {
            role = "ADMIN";
        }

        // 3. Tạo User Entity
        User user = User.builder()
                .email(signUpRequest.getEmail())
                .password(encoder.encode(signUpRequest.getPassword())) // Nhớ mã hóa pass
                .role(role)
                .status("ACTIVE")
                .build();

        // 4. Lưu xuống DB
        userRepository.save(user);

        return new MessageResponse("User registered successfully!");
    }
}