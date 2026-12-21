package cat.taskflow;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RulesTest{
 @Test void memberCanStartAndSubmit(){assertTrue(Rules.transition("MEMBER",true,false,"PENDENT","EN_PROCES"));assertTrue(Rules.transition("MEMBER",true,false,"EN_PROCES","EN_REVISIO"));}
 @Test void memberCannotApproveOrChangeUnassignedTask(){assertFalse(Rules.transition("MEMBER",true,false,"EN_REVISIO","COMPLETADA"));assertFalse(Rules.transition("MEMBER",false,false,"PENDENT","EN_PROCES"));}
 @Test void managerCanReviewOwnedProject(){assertTrue(Rules.transition("MANAGER",false,true,"EN_REVISIO","COMPLETADA"));assertTrue(Rules.transition("MANAGER",false,true,"EN_REVISIO","EN_PROCES"));assertFalse(Rules.transition("MANAGER",false,false,"EN_REVISIO","COMPLETADA"));}
}
