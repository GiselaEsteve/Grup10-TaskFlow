package cat.taskflow;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestControllerAdvice
public class Errors {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<Map<String,String>> status(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("error",switch(e.getStatusCode().value()){case 400->"Dades no vàlides";case 401->"Sessió o credencials no vàlides";case 403->"No tens permís";case 404->"Recurs no disponible";case 409->"Conflicte de dades o integritat";default->"Operació no disponible";}));}
}
