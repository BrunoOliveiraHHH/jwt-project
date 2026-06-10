package com.example.auth.service;

import com.example.auth.dto.AuthDtos.LoginRequest;
import com.example.auth.dto.AuthDtos.TokenResponse;
import com.example.auth.entity.Perfil;
import com.example.auth.entity.Token;
import com.example.auth.entity.Usuario;
import com.example.auth.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public TokenResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepo.findByLogin(req.login())
                .orElseThrow(() -> new BadCredentialsException("Credenciais invalidas"));
        if (!usuario.isAtivo()) {
            throw new BadCredentialsException("Usuario inativo");
        }
        if (!passwordEncoder.matches(req.senha(), usuario.getSenha())) {
            throw new BadCredentialsException("Credenciais invalidas");
        }
        return emitirTokens(usuario);
    }

    public TokenResponse refresh(String rawRefreshToken) {
        Token token = refreshTokenService.validar(rawRefreshToken);
        Usuario usuario = usuarioRepo.findById(token.getUsuarioId())
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));
        // rotaciona o refresh token: revoga o antigo e emite um novo
        refreshTokenService.revogar(rawRefreshToken);
        return emitirTokens(usuario);
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revogar(rawRefreshToken);
    }

    private TokenResponse emitirTokens(Usuario usuario) {
        String accessToken = jwtService.gerarAccessToken(usuario);
        String refreshToken = refreshTokenService.emitir(usuario.getId());
        List<String> roles = usuario.getPerfis().stream().map(Perfil::getNome).toList();
        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTtlSeconds(),
                usuario.getLogin(),
                roles
        );
    }
}
