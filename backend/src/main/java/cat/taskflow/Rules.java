package cat.taskflow;
import java.util.Set;
public final class Rules {
 private Rules(){}
 public static boolean transition(String role,boolean assigned,boolean manages,String from,String to){
  if("MEMBER".equals(role)&&assigned)return ("PENDENT".equals(from)&&"EN_PROCES".equals(to))||("EN_PROCES".equals(from)&&"EN_REVISIO".equals(to));
  return "MANAGER".equals(role)&&manages&&"EN_REVISIO".equals(from)&&Set.of("COMPLETADA","EN_PROCES").contains(to);
 }
}
