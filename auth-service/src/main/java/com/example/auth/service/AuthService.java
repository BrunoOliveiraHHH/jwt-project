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

/**
 * Servico que orquestra o fluxo de autenticacao de ponta a ponta.
 *
 * <p>Coordena a validacao de credenciais contra a base de usuarios, a geracao do
 * access token JWT ({@link JwtService}) e a emissao/rotacao/revogacao de refresh
 * tokens ({@link RefreshTokenService}). Expoe as operacoes de login, refresh e
 * logout consumidas pelo controller REST.</p>
 */
@Service
public class AuthService {

    /** Repositorio para localizar usuarios por login e por id. */
    private final UsuarioRepository usuarioRepo;

    /** Codificador BCrypt usado para verificar a senha informada. */
    private final PasswordEncoder passwordEncoder;

    /** Servico de geracao de access tokens JWT. */
    private final JwtService jwtService;

    /** Servico de emissao, validacao e revogacao de refresh tokens. */
    private final RefreshTokenService refreshTokenService;

    /**
     * Cria o servico injetando suas dependencias colaboradoras.
     *
     * @param usuarioRepo         repositorio de usuarios
     * @param passwordEncoder     codificador de senhas para validacao de credenciais
     * @param jwtService          servico de geracao de access tokens
     * @param refreshTokenService servico de gerenciamento de refresh tokens
     */
    public AuthService(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    /**
     * Autentica um usuario a partir das credenciais informadas e, em caso de
     * sucesso, emite um novo par de tokens (access e refresh).
     *
     * <p>Valida a existencia do usuario, se ele esta ativo e se a senha confere
     * com o hash BCrypt armazenado.</p>
     *
     * @param req os dados de login (login e senha)
     * @return a resposta com os tokens emitidos e os dados do usuario
     * @throws BadCredentialsException se o usuario nao existir, estiver inativo ou a senha for invalida
     */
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

    /**
     * Renova o par de tokens a partir de um refresh token valido, aplicando
     * rotacao: o refresh token antigo e revogado e um novo par e emitido.
     *
     * @param rawRefreshToken o valor cru do refresh token a renovar
     * @return a resposta com o novo par de tokens
     * @throws IllegalArgumentException se o refresh token for invalido, revogado ou expirado
     * @throws BadCredentialsException se o usuario associado ao token nao for encontrado
     */
    public TokenResponse refresh(String rawRefreshToken) {
        Token token = refreshTokenService.validar(rawRefreshToken);
        Usuario usuario = usuarioRepo.findById(token.getUsuarioId())
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));
        // rotaciona o refresh token: revoga o antigo e emite um novo
        refreshTokenService.revogar(rawRefreshToken);
        return emitirTokens(usuario);
    }

    /**
     * Efetua o logout revogando o refresh token informado, impedindo futuras
     * renovacoes. O access token ja emitido permanece valido ate expirar.
     *
     * @param rawRefreshToken o valor cru do refresh token a revogar
     */
    public void logout(String rawRefreshToken) {
        refreshTokenService.revogar(rawRefreshToken);
    }

    /**
     * Monta a resposta de tokens para um usuario autenticado, gerando o access
     * token JWT e emitindo um novo refresh token, alem de incluir os dados do
     * usuario e seus perfis.
     *
     * @param usuario o usuario para o qual emitir os tokens
     * @return a resposta com access token, refresh token e metadados
     */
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
