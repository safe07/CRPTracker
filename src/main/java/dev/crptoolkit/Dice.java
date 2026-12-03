package dev.crptoolkit;
import java.util.regex.*;
import java.util.Locale;
final class Dice {
 static String describe(String input){try{String s=input.replaceAll("\\s+","").toLowerCase(Locale.ROOT);if(!s.matches("[+-]?(?:[0-9]*d[0-9]+|[0-9]+)(?:[+-](?:[0-9]*d[0-9]+|[0-9]+))*"))return "Use e.g. 2d6+5";Matcher m=Pattern.compile("([+-]?)([0-9]*d[0-9]+|[0-9]+)").matcher(s);double avg=0;long min=0,max=0;while(m.find()){int sign=m.group(1).equals("-")?-1:1;String t=m.group(2);long a,b;double c;if(t.contains("d")){String[] v=t.split("d",-1);int n=v[0].isEmpty()?1:Integer.parseInt(v[0]),d=Integer.parseInt(v[1]);if(n<1||n>1000||d<1||d>100000)return "Dice out of range";a=n;b=(long)n*d;c=n*(d+1)/2.0;}else{a=b=Integer.parseInt(t);c=a;}min+=sign>0?a:-b;max+=sign>0?b:-a;avg+=sign*c;}return String.format(Locale.ROOT,"Min %d | Avg %.2f | Max %d",min,avg,max);}catch(Exception e){return "Invalid dice expression";}}
}
