package dev.crptoolkit;
import java.util.List;
public class RollMessageTest {
 public static void main(String[] args){
 check("10/20",20,List.of(10),0);check("7/12 (4+3)",6,List.of(4,3),0);check("6/8 (4+2 intelligence)",8,List.of(4),2);check("3/20 (2+1 dexterity)",20,List.of(2),1);check("16/20 (16+0 strength)",20,List.of(16),0);check("12/20 (11+1 dexterity)",20,List.of(11),1);check("2/20 (4-2 strength)",20,List.of(4),-2);check("20/20",20,List.of(20),0);if(RollMessage.parse("Kaito Yamamoto rolls a 8/12 (4+3).")!=null)throw new AssertionError();System.out.println("9 tests passed");}
 static void check(String msg,int sides,List<Integer> dice,int mod){var r=RollMessage.parse("Kaito Yamamoto rolls a "+msg+".");if(r==null||r.sides()!=sides||!r.dice().equals(dice)||r.modifier()!=mod)throw new AssertionError(msg);}
}
