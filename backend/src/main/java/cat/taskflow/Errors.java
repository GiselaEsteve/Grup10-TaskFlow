package cat.taskflow;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
@RestControllerAdvice
public class Errors {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<Map<String,String>> status(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("error",switch(e.getStatusCode().value()){case 400->"Dades no vàlides";case 401->"Sessió o credencials no vàlides";case 403->"No tens permís";case 404->"Recurs no disponible";case 409->"Conflicte de dades o integritat";case 413->"Fitxer massa gran";case 429->"Massa peticions; torna-ho a provar més tard";default->"Operació no disponible";}));}
 @ExceptionHandler(MaxUploadSizeExceededException.class) ResponseEntity<Map<String,String>> large(){return ResponseEntity.status(413).body(Map.of("error","Fitxer massa gran"));}
}
