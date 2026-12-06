package br.com.sgp.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.sgp.api.enums.UsuarioStatus;
import br.com.sgp.api.exception.CredenciaisInvalidasException;
import br.com.sgp.api.exception.UsuarioInativoException;
import br.com.sgp.api.model.Usuario;
import br.com.sgp.api.repository.UsuarioRepository;
import dto.LoginRequest;
import dto.LoginResponse;

@Service
public class AuthService {

  // formato de um hash BCrypt: $2a$10$ + 53 caracteres (60 no total)
  private static final java.util.regex.Pattern FORMATO_BCRYPT =
      java.util.regex.Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

  @Autowired
  private UsuarioRepository usuarioRepository;
  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private TokenService tokenService;

  public LoginResponse autenticar(LoginRequest request) {
    // mesma mensagem para "email nao existe" e "senha errada", para nao revelar quais emails estao cadastrados
    Usuario usuario = usuarioRepository.findByEmail(request.getEmail().trim())
        .orElseThrow(CredenciaisInvalidasException::new);

    if (!senhaConfere(usuario, request.getSenha())) {
      throw new CredenciaisInvalidasException();
    }
    if (usuario.getStatus() != UsuarioStatus.ATIVO) {
      throw new UsuarioInativoException();
    }

    String token = tokenService.gerarToken(usuario);
    return new LoginResponse(token, "Bearer", usuario.getId(), usuario.getNome(), usuario.getEmail());
  }

  private boolean senhaConfere(Usuario usuario, String senhaDigitada) {
    String armazenada = usuario.getSenha();
    if (armazenada == null) {
      return false;
    }
    if (FORMATO_BCRYPT.matcher(armazenada).matches()) {
      return passwordEncoder.matches(senhaDigitada, armazenada);
    }
    // Usuario antigo, com senha em texto puro: confere e ja converte para hash no primeiro login bem-sucedido
    boolean confere = armazenada.equals(senhaDigitada);
    if (confere) {
      usuario.setSenha(passwordEncoder.encode(senhaDigitada));
      usuarioRepository.save(usuario);
    }
    return confere;
  }
}
