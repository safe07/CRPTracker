package dev.crptoolkit;
import java.util.*;
import java.util.random.RandomGenerator;
import java.util.regex.*;
final class LocalRoll {
 private static final Pattern COMMAND=Pattern.compile("^roll\\s+(\\d+)d(\\d+)(?:\\s+(strength|dexterity|intelligence))?(?:\\s+(rp))?$",Pattern.CASE_INSENSITIVE);
 static boolean matches(String command){return command.equalsIgnoreCase("roll")||command.toLowerCase(Locale.ROOT).startsWith("roll ");}
 static String generate(String command,String name,int str,int dex,int intel,RandomGenerator random){
  Matcher m=COMMAND.matcher(command.trim());if(!m.matches())throw new IllegalArgumentException("Usage: /roll 1d20 [strength|dexterity|intelligence] [rp]");
  int count=Integer.parseInt(m.group(1)),sides=Integer.parseInt(m.group(2));if(count<1||count>100||sides<2||sides>1000)throw new IllegalArgumentException("Use 1-100 dice with 2-1000 sides.");
  String skill=m.group(3)==null?"":m.group(3).toLowerCase(Locale.ROOT);int mod=switch(skill){case "strength"->str;case "dexterity"->dex;case "intelligence"->intel;default->0;};
  StringJoiner parts=new StringJoiner("+");int raw=0;for(int i=0;i<count;i++){int v=random.nextInt(1,sides+1);raw+=v;parts.add(Integer.toString(v));}
  String body=parts.toString();if(!skill.isEmpty())body+=(mod>=0?"+":"")+mod+" "+skill;
  return name+" rolls a "+(raw+mod)+"/"+(count*sides)+(count>1||!skill.isEmpty()?" ("+body+")":"")+".";
 }
}
