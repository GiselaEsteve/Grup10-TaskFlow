package cat.taskflow;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;
@SpringBootApplication
public class TaskFlowApplication {
 public static void main(String[] args) { SpringApplication.run(TaskFlowApplication.class,args); }
 @Bean @Primary DataSource appDataSource(@Value("${taskflow.app-url}") String url,@Value("${APP_DB_PASSWORD}") String password) {return source(url,"taskflow_app_user",password);}
 @Bean DataSource auditDataSource(@Value("${taskflow.audit-url}") String url,@Value("${AUDIT_DB_PASSWORD}") String password) {return source(url,"taskflow_audit_user",password);}
 private DataSource source(String url,String user,String password){if(password.isBlank())throw new IllegalArgumentException("Missing database password"); return new DriverManagerDataSource(url,user,password);}
 @Bean @Primary JdbcTemplate appJdbc(@Qualifier("appDataSource") DataSource ds){return new JdbcTemplate(ds);}
 @Bean JdbcTemplate auditJdbc(@Qualifier("auditDataSource") DataSource ds){return new JdbcTemplate(ds);}
}
