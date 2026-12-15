package br.usp.each.maquinacafe.exception;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> handle(ApiException exception) {
        Map<String, String> body = Map.of(
                "erro", exception.getCode(),
                "mensagem", exception.getMessage());
        return ResponseEntity.status(exception.getStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException exception) {
        Map<String, String> body = Map.of(
                "erro", "DADOS_INVALIDOS",
                "mensagem", "Verifique os campos enviados.");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> illegal(IllegalArgumentException exception) {
        Map<String, String> body = Map.of(
                "erro", "OPERACAO_INVALIDA",
                "mensagem", exception.getMessage());
        return ResponseEntity.unprocessableEntity().body(body);
    }
}
