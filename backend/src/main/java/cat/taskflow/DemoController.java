package cat.taskflow;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {
    private final JdbcTemplate db;
    public DemoController(@Qualifier("appJdbc") JdbcTemplate db) { this.db = db; }

    @Bean ApplicationRunner seedF1(@Value("${TASKFLOW_DEMO_PASSWORD:}") String pw) {
        return args -> {
            if (pw.isBlank() || pw.length() < 14 || pw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
                throw new IllegalArgumentException("Cal configurar la contrasenya fictícia de prova");
            var encoder = new BCryptPasswordEncoder(12);
            for (String[] pair : new String[][]{{"admin","ADMIN"},{"gestora","MANAGER"},{"membre","MEMBER"},{"membre2","MEMBER"}})
                db.update("INSERT INTO accounts(username,password_hash,role) VALUES(?,?,?) ON CONFLICT(username) DO NOTHING", pair[0], encoder.encode(pw), pair[1]);
        };
    }

    // Només un registre fictici de la fita F1; es retirarà quan s'integri l'autenticació.
    @GetMapping("/api/demo")
    public Map<String,Object> demo() {
        return db.queryForMap("SELECT username FROM accounts WHERE username = ?", "membre");
    }
}
