package dev.crptoolkit;
import java.util.Random;
public class LocalRollTest {
 public static void main(String[] args){String[] cmds={"roll 1d20","roll 2d6","roll 1d8 intelligence","roll 1d20 dexterity rp","roll 1d20 strength","roll 2d6 strength"};for(String cmd:cmds){for(int i=0;i<100;i++){String s=LocalRoll.generate(cmd,"Kaito Yamamoto",-2,1,2,new Random(i));if(RollMessage.parse(s)==null)throw new AssertionError(s);}}try{LocalRoll.generate("roll 0d20","Test",0,0,0,new Random());throw new AssertionError();}catch(IllegalArgumentException expected){}System.out.println("600 generated rolls and invalid input passed");}
}
