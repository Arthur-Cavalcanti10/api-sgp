package br.com.sgp.api.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import dto.MensagemErroApi;
import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler{

    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        List<String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getDefaultMessage())
                .collect(Collectors.toList());

        MensagemErroApi mensagemErroApi = new MensagemErroApi(HttpStatus.BAD_REQUEST, erros);

        return ResponseEntity.badRequest().body(mensagemErroApi);
    }
 @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<MensagemErroApi> handleUsuarioNaoEncontradoException(
      UsuarioNaoEncontradoException ex, WebRequest request) {
        MensagemErroApi msgErroApi = new MensagemErroApi(HttpStatus.NOT_FOUND, ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msgErroApi);
      }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<MensagemErroApi> handleCredenciaisInvalidas(CredenciaisInvalidasException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new MensagemErroApi(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    @ExceptionHandler(UsuarioInativoException.class)
    public ResponseEntity<MensagemErroApi> handleUsuarioInativo(UsuarioInativoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(new MensagemErroApi(HttpStatus.FORBIDDEN, ex.getMessage()));
    }

    @ExceptionHandler(SenhaInvalidaException.class)
    public ResponseEntity<MensagemErroApi> handleSenhaInvalida(SenhaInvalidaException ex) {
        return ResponseEntity.badRequest()
            .body(new MensagemErroApi(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // Ex.: excluir projeto que ainda tem tarefas, ou usuario que ainda e responsavel por projetos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<MensagemErroApi> handleDataIntegrityViolation(
      DataIntegrityViolationException ex, WebRequest request) {
        MensagemErroApi msgErroApi = new MensagemErroApi(HttpStatus.CONFLICT,
            "Operacao nao permitida: o registro possui vinculos com outros dados (ex.: projeto com tarefas ou usuario responsavel por projetos).");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(msgErroApi);
      }
}