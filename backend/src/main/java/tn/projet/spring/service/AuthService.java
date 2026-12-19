package tn.projet.spring.service;

import tn.projet.spring.Dto.LoginRequest;
import tn.projet.spring.Dto.LoginResponse;
import tn.projet.spring.Dto.SignupRequest;
import tn.projet.spring.Dto.UserResponse;

public interface AuthService {

    UserResponse signup(SignupRequest request);

    LoginResponse login(LoginRequest request);
}
