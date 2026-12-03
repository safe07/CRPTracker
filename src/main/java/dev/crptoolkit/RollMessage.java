package dev.crptoolkit;
import java.util.*;
import java.util.regex.*;
record RollMessage(String name,int total,int sides,int raw,int modifier,String skill,boolean knownRaw,List<Integer> dice) {
 private static final Pattern FORMAT=Pattern.compile("^\\s*(.{1,80}?) rolls a (-?\\d+)/(\\d+)(?:\\s*\\(([^()]*)\\))?\\.\\s*$",Pattern.CASE_INSENSITIVE);
 private static final Pattern SKILL=Pattern.compile("^(.*?)([+-])\\s*(\\d+)\\s+(dexterity|intelligence|strength)$",Pattern.CASE_INSENSITIVE);
 static RollMessage parse(String line){try{Matcher m=FORMAT.matcher(line);if(!m.matches())return null;int total=Integer.parseInt(m.group(2)),max=Integer.parseInt(m.group(3));if(max<2||max>100000)return null;String body=m.group(4),skill="";int mod=0;List<Integer> dice=new ArrayList<>();if(body==null){dice.add(total);}else{Matcher s=SKILL.matcher(body.trim());if(s.matches()){body=s.group(1);mod=Integer.parseInt(s.group(3))*(s.group(2).equals("-")?-1:1);skill=s.group(4);}if(!body.matches("\\s*\\d+(?:\\s*\\+\\s*\\d+)*\\s*"))return null;for(String part:body.split("\\+"))dice.add(Integer.parseInt(part.trim()));}if(dice.size()>100||max%dice.size()!=0)return null;int sides=max/dice.size();if(sides<2||dice.stream().anyMatch(v->v<1||v>sides))return null;int raw=dice.stream().mapToInt(Integer::intValue).sum();if((long)raw+mod!=total)return null;return new RollMessage(m.group(1),total,sides,raw,mod,skill,true,List.copyOf(dice));}catch(RuntimeException e){return null;}}
 int maximum(){return sides*dice.size();}
}
