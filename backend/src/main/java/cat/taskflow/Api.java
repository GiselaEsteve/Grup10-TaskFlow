package cat.taskflow;
import java.util.*;
import java.nio.file.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.time.LocalDate;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class Api {
 private final JdbcTemplate db,audit;
 private final Path storage;
 private final DocumentIntegrity integrity;
 private final RequestBudget loginBudget=new RequestBudget(20,30);
 private static final long MAX_FILE_BYTES=5L*1024*1024;
 private static final int MAX_FILES_PER_TASK=10;
 private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder(12);
 public Api(@Qualifier("appJdbc") JdbcTemplate db,@Qualifier("auditJdbc") JdbcTemplate audit,@Value("${taskflow.files}") String path,@Value("${TASKFLOW_HMAC_KEY:}") String key) throws IOException {
  this.integrity=new DocumentIntegrity(key);
  this.db=db;this.audit=audit;storage=Path.of(path).toAbsolutePath().normalize();Files.createDirectories(storage);
  Files.setPosixFilePermissions(storage,java.nio.file.attribute.PosixFilePermissions.fromString("rwx------"));
 }
 record Actor(long id,String username,String role){}
 private ResponseStatusException deny(){return new ResponseStatusException(HttpStatus.FORBIDDEN,"Operació no autoritzada");}
 private ResponseStatusException bad(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dades no vàlides");}
 private Map<String,Object> one(String sql,Object...args){var rows=db.queryForList(sql,args);if(rows.size()!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return rows.getFirst();}
 private long number(Map<String,Object> row,String k){return ((Number)row.get(k)).longValue();}
 private long id(Map<String,Object> row,String k){Object v=row.get(k);if(!(v instanceof Number n)||n.longValue()<1||n.doubleValue()!=n.longValue())throw bad();return n.longValue();}
 private String text(Map<String,Object> row,String k,int limit){Object v=row.get(k);if(!(v instanceof String s)||s.isBlank()||s.length()>limit)throw bad();return s.strip();}
 private Actor actor(HttpServletRequest req){
  HttpSession s=req.getSession(false); if(s==null||!(s.getAttribute("actor") instanceof Long uid))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  var rows=db.queryForList("SELECT id,username,role FROM accounts WHERE id=? AND active",uid);
  if(rows.isEmpty()){s.invalidate();throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);}
  var r=rows.getFirst();return new Actor(uid,(String)r.get("username"),(String)r.get("role"));
 }
 private String csrf(HttpSession s){Object value=s.getAttribute("csrf");if(value==null){value=UUID.randomUUID().toString();s.setAttribute("csrf",value);}return value.toString();}
 private void guard(HttpServletRequest r){HttpSession s=r.getSession(false);if(s==null||!csrf(s).equals(r.getHeader("X-CSRF-Token")))throw deny();}
 private Actor protectedActor(HttpServletRequest r){Actor a=actor(r);guard(r);return a;}
 private void role(Actor a,String role){if(!role.equals(a.role()))throw deny();}
 private boolean manager(Actor a,long p){return "MANAGER".equals(a.role())&&Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM projects WHERE id=? AND manager_id=?)",Boolean.class,p,a.id()));}
 private boolean member(Actor a,long p){return "MEMBER".equals(a.role())&&Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM project_members WHERE project_id=? AND account_id=?)",Boolean.class,p,a.id()));}
 private void access(Actor a,long p){if(!manager(a,p)&&!member(a,p))throw deny();}
 private Map<String,Object> task(Actor a,long t){var row=one("SELECT * FROM tasks WHERE id=?",t);access(a,number(row,"project_id"));return row;}
 private void event(HttpServletRequest request,String action,String result,Long actorId,Long resourceId){
  Object prior=request.getAttribute("taskflow.requestId");
  UUID requestId=prior instanceof UUID u?u:UUID.randomUUID();
  request.setAttribute("taskflow.requestId",requestId);
  audit.update("INSERT INTO audit_events(action,result,request_id,actor_id,resource_id) VALUES (?,?,?,?,?)",action,result,requestId,actorId,resourceId);
 }
 @Bean ApplicationRunner seed(@Value("${TASKFLOW_DEMO_PASSWORD:}") String pw){return args->{
  if(pw.isBlank())return;if(pw.length()<14||pw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("Demo password length");
  for(String[] pair:new String[][]{{"admin","ADMIN"},{"gestora","MANAGER"},{"membre","MEMBER"},{"membre2","MEMBER"}})
   db.update("INSERT INTO accounts(username,password_hash,role) VALUES(?,?,?) ON CONFLICT(username) DO NOTHING",pair[0],passwords.encode(pw),pair[1]);
 };}
 @GetMapping("/session") public Map<String,Object> session(HttpServletRequest r){var result=new LinkedHashMap<String,Object>();try{result.put("user",actor(r));}catch(ResponseStatusException x){if(x.getStatusCode().value()!=401)throw x;result.put("user",null);}result.put("csrf",csrf(r.getSession()));return result;}
 @PostMapping("/login") public Actor login(@RequestBody Map<String,Object> b,HttpServletRequest r,HttpServletResponse response){
  long retry=loginBudget.acquire();
  if(retry>0){response.setHeader("Retry-After",Long.toString(retry));response.setHeader("Cache-Control","no-store");throw new ResponseStatusException(HttpStatusCode.valueOf(429));}
  guard(r);String user=text(b,"username",80); if(!(b.get("password") instanceof String pw)||pw.isEmpty()||pw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw bad();
  var rows=db.queryForList("SELECT id,username,password_hash,role,active FROM accounts WHERE username=?",user);
  if(rows.isEmpty()||!Boolean.TRUE.equals(rows.getFirst().get("active"))||!passwords.matches(pw,(String)rows.getFirst().get("password_hash"))){
   event(r,"LOGIN","FAILED",rows.isEmpty()?null:number(rows.getFirst(),"id"),null);
   throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  }
  var row=rows.getFirst();var a=new Actor(number(row,"id"),user,(String)row.get("role"));r.changeSessionId();r.getSession().setAttribute("actor",a.id());r.getSession().setAttribute("csrf",UUID.randomUUID().toString());return a;
 }
 @PostMapping("/logout") public void logout(HttpServletRequest r){protectedActor(r);r.getSession().invalidate();}
 @GetMapping("/accounts") public List<Map<String,Object>> accounts(HttpServletRequest r){role(actor(r),"ADMIN");return db.queryForList("SELECT id,username,role,active FROM accounts ORDER BY id");}
 @PatchMapping("/accounts/{id}") public void account(@PathVariable long id,@RequestBody Map<String,Object> b,HttpServletRequest r){Actor a=protectedActor(r);role(a,"ADMIN");if(id==a.id()||!(b.get("active") instanceof Boolean active))throw bad();if(db.update("UPDATE accounts SET active=? WHERE id=?",active,id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
 @GetMapping("/members") public List<Map<String,Object>> members(HttpServletRequest r){role(actor(r),"MANAGER");return db.queryForList("SELECT id,username FROM accounts WHERE role='MEMBER' AND active ORDER BY username");}
 @GetMapping("/projects") public List<Map<String,Object>> projects(HttpServletRequest r){Actor a=actor(r);if("MANAGER".equals(a.role()))return db.queryForList("SELECT id,name FROM projects WHERE manager_id=? ORDER BY id",a.id());if("MEMBER".equals(a.role()))return db.queryForList("SELECT p.id,p.name FROM projects p JOIN project_members m ON m.project_id=p.id WHERE m.account_id=? ORDER BY p.id",a.id());throw deny();}
 @PostMapping("/projects") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> createProject(@RequestBody Map<String,Object> b,HttpServletRequest r){Actor a=protectedActor(r);role(a,"MANAGER");return one("INSERT INTO projects(name,manager_id) VALUES(?,?) RETURNING id,name",text(b,"name",150),a.id());}
 @PostMapping("/projects/{p}/members") @ResponseStatus(HttpStatus.CREATED) public void addMember(@PathVariable long p,@RequestBody Map<String,Object>b,HttpServletRequest r){Actor a=protectedActor(r);if(!manager(a,p))throw deny();long member=id(b,"accountId");if(!Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM accounts WHERE id=? AND role='MEMBER' AND active)",Boolean.class,member)))throw bad();db.update("INSERT INTO project_members(project_id,account_id) VALUES(?,?) ON CONFLICT DO NOTHING",p,member);}
 @GetMapping("/projects/{p}/members") public List<Map<String,Object>> projectMembers(@PathVariable long p,HttpServletRequest r){Actor a=actor(r);if(!manager(a,p))throw deny();return db.queryForList("SELECT a.id,a.username FROM accounts a JOIN project_members m ON m.account_id=a.id WHERE m.project_id=? AND a.active ORDER BY a.username",p);}
 @GetMapping("/projects/{p}/tasks") public List<Map<String,Object>> tasks(@PathVariable long p,HttpServletRequest r){Actor a=actor(r);access(a,p);return db.queryForList("SELECT t.*, a.username AS assignee FROM tasks t JOIN accounts a ON a.id=t.assignee_id WHERE t.project_id=? ORDER BY t.id",p);}
 @PostMapping("/projects/{p}/tasks") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> createTask(@PathVariable long p,@RequestBody Map<String,Object> b,HttpServletRequest r){Actor a=protectedActor(r);if(!manager(a,p))throw deny();long assignee=id(b,"assigneeId");if(!Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM project_members m JOIN accounts a ON a.id=m.account_id WHERE m.project_id=? AND m.account_id=? AND a.active)",Boolean.class,p,assignee)))throw bad();LocalDate deadline;try{deadline=LocalDate.parse(text(b,"deadline",10));}catch(java.time.DateTimeException e){throw bad();}return one("INSERT INTO tasks(project_id,assignee_id,title,description,deadline) VALUES(?,?,?,?,?) RETURNING *",p,assignee,text(b,"title",160),text(b,"description",4000),deadline);}
 @PatchMapping("/tasks/{t}/status") public void status(@PathVariable long t,@RequestBody Map<String,Object>b,HttpServletRequest r){Actor a=protectedActor(r);var row=task(a,t);String from=(String)row.get("status"),to=text(b,"status",30);if(!Rules.transition(a.role(),a.id()==number(row,"assignee_id"),manager(a,number(row,"project_id")),from,to))throw deny();if(db.update("UPDATE tasks SET status=? WHERE id=? AND status=?",to,t,from)!=1)throw new ResponseStatusException(HttpStatus.CONFLICT);event(r,"TASK_STATUS","SUCCESS",a.id(),t);}
 @GetMapping("/tasks/{t}/comments") public List<Map<String,Object>> comments(@PathVariable long t,HttpServletRequest r){task(actor(r),t);return db.queryForList("SELECT c.id,c.body,c.created_at,a.username AS author FROM comments c JOIN accounts a ON a.id=c.author_id WHERE task_id=? ORDER BY c.id",t);}
 @PostMapping("/tasks/{t}/comments") @ResponseStatus(HttpStatus.CREATED) public void comment(@PathVariable long t,@RequestBody Map<String,Object>b,HttpServletRequest r){Actor a=protectedActor(r);task(a,t);db.update("INSERT INTO comments(task_id,author_id,body) VALUES(?,?,?)",t,a.id(),text(b,"body",2000));}

 private Path filePath(String internal){
  try{if(!UUID.fromString(internal).toString().equals(internal))throw new IllegalArgumentException();}
  catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.CONFLICT);}
  return storage.resolve(internal);
 }
 @GetMapping("/tasks/{t}/files") public List<Map<String,Object>> files(@PathVariable long t,HttpServletRequest r){task(actor(r),t);return db.queryForList("SELECT id,original_name,size_bytes,media_type,author_id FROM files WHERE task_id=? ORDER BY id",t);}
 @PostMapping("/tasks/{t}/files") @ResponseStatus(HttpStatus.CREATED) public synchronized Map<String,Object> upload(@PathVariable long t,@RequestParam("file") MultipartFile file,HttpServletRequest r)throws IOException{
  Actor a=protectedActor(r);task(a,t);
  if(file.isEmpty())throw bad();
  if(file.getSize()>MAX_FILE_BYTES)throw new ResponseStatusException(HttpStatusCode.valueOf(413));
  if(db.queryForObject("SELECT count(*) FROM files WHERE task_id=?",Long.class,t)>=MAX_FILES_PER_TASK)throw bad();
  String name=file.getOriginalFilename();
  if(name==null||!name.matches("[a-zA-Z0-9 _.-]{1,120}")||name.startsWith("."))throw bad();
  byte[] bytes=file.getBytes();String media;
  if(name.toLowerCase(Locale.ROOT).endsWith(".pdf")&&bytes.length>=5&&new String(bytes,0,5,StandardCharsets.US_ASCII).equals("%PDF-"))media="application/pdf";
  else if(name.toLowerCase(Locale.ROOT).endsWith(".txt")){
   try{String content=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();if(content.indexOf(0)>=0)throw bad();}
   catch(CharacterCodingException ex){throw bad();}media="text/plain";
  }else throw bad();
  String internal=UUID.randomUUID().toString();Path dest=filePath(internal);
  Files.createFile(dest,java.nio.file.attribute.PosixFilePermissions.asFileAttribute(java.nio.file.attribute.PosixFilePermissions.fromString("rw-------")));
  try{
   Files.write(dest,bytes,StandardOpenOption.WRITE);
   return one("INSERT INTO files(task_id,author_id,original_name,internal_name,size_bytes,media_type,integrity_tag) VALUES(?,?,?,?,?,?,?) RETURNING id,original_name,size_bytes",t,a.id(),name,internal,bytes.length,media,integrity.tag(bytes));
  }catch(IOException|RuntimeException ex){Files.deleteIfExists(dest);throw ex;}
 }
 private byte[] readVerifiedDocument(Path dest,String tag){
  byte[] bytes;
  try {
   if(!Files.isRegularFile(dest,LinkOption.NOFOLLOW_LINKS))throw new ResponseStatusException(HttpStatus.CONFLICT);
   try(var input=Files.newInputStream(dest,LinkOption.NOFOLLOW_LINKS)) {bytes=input.readNBytes((int)MAX_FILE_BYTES+1);}
  }catch(IOException ex){throw new ResponseStatusException(HttpStatus.CONFLICT);}
  if(bytes.length>MAX_FILE_BYTES||!integrity.verifies(bytes,tag))throw new ResponseStatusException(HttpStatus.CONFLICT);
  return bytes;
 }
 @GetMapping("/files/{f}") public ResponseEntity<byte[]> download(@PathVariable long f,HttpServletRequest r)throws IOException{
  Actor a=actor(r);var data=one("SELECT * FROM files WHERE id=?",f);task(a,number(data,"task_id"));
  byte[] bytes=readVerifiedDocument(filePath((String)data.get("internal_name")),(String)data.get("integrity_tag"));
  return ResponseEntity.ok().header("Content-Disposition",ContentDisposition.attachment().filename((String)data.get("original_name")).build().toString()).header("X-Content-Type-Options","nosniff").header("Cache-Control","no-store").contentType(MediaType.APPLICATION_OCTET_STREAM).body(bytes);
 }
 @DeleteMapping("/files/{f}") public void delete(@PathVariable long f,HttpServletRequest r)throws IOException{
  Actor a=protectedActor(r);var data=one("SELECT * FROM files WHERE id=?",f);var t=task(a,number(data,"task_id"));
  if(a.id()!=number(data,"author_id")&&!manager(a,number(t,"project_id")))throw deny();
  if(db.update("DELETE FROM files WHERE id=?",f)!=1)throw new ResponseStatusException(HttpStatus.CONFLICT);
  Files.deleteIfExists(filePath((String)data.get("internal_name")));
  event(r,"FILE_DELETE","SUCCESS",a.id(),f);
 }
}
