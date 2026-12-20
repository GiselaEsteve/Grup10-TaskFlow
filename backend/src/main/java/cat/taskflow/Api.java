package cat.taskflow;
import java.util.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class Api {
 private final JdbcTemplate db;
 private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder(12);
 public Api(@Qualifier("appJdbc") JdbcTemplate db){this.db=db;}
 record Actor(long id,String username,String role){}
 private ResponseStatusException deny(){return new ResponseStatusException(HttpStatus.FORBIDDEN,"Operació no autoritzada");}
 private ResponseStatusException bad(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dades no vàlides");}
 private long number(Map<String,Object> row,String k){return ((Number)row.get(k)).longValue();}
 private String text(Map<String,Object> row,String k,int limit){Object v=row.get(k);if(!(v instanceof String s)||s.isBlank()||s.length()>limit)throw bad();return s.strip();}
 private Actor actor(HttpServletRequest req){
  HttpSession s=req.getSession(false); if(s==null||!(s.getAttribute("actor") instanceof Long uid))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  var rows=db.queryForList("SELECT id,username,role FROM accounts WHERE id=? AND active",uid);
  if(rows.isEmpty()){s.invalidate();throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);}
  var r=rows.getFirst();return new Actor(uid,(String)r.get("username"),(String)r.get("role"));
 }
 private String csrf(HttpSession s){Object value=s.getAttribute("csrf");if(value==null){value=UUID.randomUUID().toString();s.setAttribute("csrf",value);}return value.toString();}
 private void guard(HttpServletRequest r){HttpSession s=r.getSession(false);if(s==null||!csrf(s).equals(r.getHeader("X-CSRF-Token")))throw deny();}
 private void role(Actor a,String role){if(!role.equals(a.role()))throw deny();}
 @Bean ApplicationRunner seed(@Value("${TASKFLOW_DEMO_PASSWORD:}") String pw){return args->{
  if(pw.isBlank())return;if(pw.length()<14||pw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("Demo password length");
  for(String[] pair:new String[][]{{"admin","ADMIN"},{"gestora","MANAGER"},{"membre","MEMBER"},{"membre2","MEMBER"}})
   db.update("INSERT INTO accounts(username,password_hash,role) VALUES(?,?,?) ON CONFLICT(username) DO NOTHING",pair[0],passwords.encode(pw),pair[1]);
 };}
 @GetMapping("/session") public Map<String,Object> session(HttpServletRequest r){var result=new LinkedHashMap<String,Object>();try{result.put("user",actor(r));}catch(ResponseStatusException x){if(x.getStatusCode().value()!=401)throw x;result.put("user",null);}result.put("csrf",csrf(r.getSession()));return result;}
 @PostMapping("/login") public Actor login(@RequestBody Map<String,Object> b,HttpServletRequest r){
  guard(r);String user=text(b,"username",80); if(!(b.get("password") instanceof String pw)||pw.isEmpty()||pw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw bad();
  var rows=db.queryForList("SELECT id,username,password_hash,role,active FROM accounts WHERE username=?",user);
  if(rows.isEmpty()||!Boolean.TRUE.equals(rows.getFirst().get("active"))||!passwords.matches(pw,(String)rows.getFirst().get("password_hash"))){
   throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  }
  var row=rows.getFirst();var a=new Actor(number(row,"id"),user,(String)row.get("role"));r.changeSessionId();r.getSession().setAttribute("actor",a.id());r.getSession().setAttribute("csrf",UUID.randomUUID().toString());return a;
 }
 @PostMapping("/logout") public void logout(HttpServletRequest r){guard(r);actor(r);r.getSession().invalidate();}
 @GetMapping("/accounts") public List<Map<String,Object>> accounts(HttpServletRequest r){role(actor(r),"ADMIN");return db.queryForList("SELECT id,username,role,active FROM accounts ORDER BY id");}
 @PatchMapping("/accounts/{id}") public void account(@PathVariable long id,@RequestBody Map<String,Object> b,HttpServletRequest r){guard(r);Actor a=actor(r);role(a,"ADMIN");if(id==a.id()||!(b.get("active") instanceof Boolean active))throw bad();if(db.update("UPDATE accounts SET active=? WHERE id=?",active,id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
}
