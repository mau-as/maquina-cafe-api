package br.usp.each.maquinacafe.exception;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(ApiException.class) ResponseEntity<?> handle(ApiException e){return ResponseEntity.status(e.getStatus()).body(Map.of("erro",e.getCode(),"mensagem",e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validation(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(Map.of("erro","DADOS_INVALIDOS","mensagem","Verifique os campos enviados."));}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<?> illegal(IllegalArgumentException e){return ResponseEntity.unprocessableEntity().body(Map.of("erro","OPERACAO_INVALIDA","mensagem",e.getMessage()));}
}
