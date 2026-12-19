package tn.projet.spring.serviceimpl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.projet.spring.Configuration.CustomUserDetailService;
import tn.projet.spring.Dto.LoginRequest;
import tn.projet.spring.Dto.LoginResponse;
import tn.projet.spring.Dto.SignupRequest;
import tn.projet.spring.Dto.UserResponse;
import tn.projet.spring.Models.Role;
import tn.projet.spring.Models.User;
import tn.projet.spring.Utils.JwtUtils;
import tn.projet.spring.exception.ConflictException;
import tn.projet.spring.repository.UserRepository;
import tn.projet.spring.service.AuthService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailService userDetailsService;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public UserResponse signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Cet email est déjà utilisé.");
        }

        User user = new User();
        user.setEmail(email);
        user.setNom(request.nom());
        user.setPrenom(request.prenom());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER); // never trust a role sent by the client

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Throws BadCredentialsException (-> 401) when the email or password is wrong.
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        User user = userRepository.findByEmail(email);
        return new LoginResponse(jwtUtils.generateToken(userDetails), UserResponse.from(user));
    }
}
