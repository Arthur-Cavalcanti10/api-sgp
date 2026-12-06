package br.com.sgp.api.exception;

public class SenhaInvalidaException extends RuntimeException {
  public SenhaInvalidaException(String mensagem) {
    super(mensagem);
  }
}
