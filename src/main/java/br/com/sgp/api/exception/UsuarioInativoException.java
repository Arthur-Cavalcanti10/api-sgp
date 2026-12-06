package br.com.sgp.api.exception;

public class UsuarioInativoException extends RuntimeException {
  public UsuarioInativoException() {
    super("Usuário inativo. Procure um administrador.");
  }
}
