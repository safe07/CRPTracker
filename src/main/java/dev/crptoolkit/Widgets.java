package dev.crptoolkit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;
import java.util.*;
import java.util.regex.*;
import static dev.crptoolkit.Toolkit.*;

final class Widgets {
 static class Layout { int x=-1,y=-1,width=132; }
 static class Effect { String name; int turns; Effect(String n,int t){name=n;turns=t;} }
 static final String[] names={"Initiative","Effects","Abilities"};
 static final String[] abilities={"Linger","Flaming Scythe","Backdraft","Combustion","Steelweaver","Parry","Rapier"};
 static final Map<String,Integer> cooldowns=new HashMap<>();
 static final Map<String,Long> arrivals=new HashMap<>();
 static final ArrayList<Effect> fading=new ArrayList<>(); static long fadeAt;
 static int drag=-1,dx,dy; static boolean resize; static String selected="Linger", toast=""; static long toastAt, hpAt, rollAt; static int hpDelta,die=20,result=20; static boolean natural; static String lastRoll=""; static RollMessage rollMessage;
 static Layout layout(int i){return data.layouts.get(i);}
 static int width(int i,MinecraftClient c){return Math.min(Math.max(100,layout(i).width),Math.max(100,c.getWindow().getScaledWidth()));}
 static int height(int i){return switch(i){case 0->25+Math.min(6,initiative.size())*12;case 1->25+Math.min(6,p().timed.size()+fading.size())*13;default->25+4*19+25;};}
 static int px(int i,MinecraftClient c){int v=layout(i).x; if(v<0)v=left(c)+HUD_W+5;return Math.max(0,Math.min(v,c.getWindow().getScaledWidth()-width(i,c)));}
 static int py(int i,MinecraftClient c){int v=layout(i).y;if(v<0)v=top(c)+i*75;return Math.max(0,Math.min(v,c.getWindow().getScaledHeight()-height(i)-15));}
 static boolean visible(int i){return switch(i){case 0->data.initiativeHud;case 1->data.effectsHud;default->data.abilityHud;};}
 static void notifyTurn(){toast="YOUR TURN  |  Round "+round;toastAt=System.currentTimeMillis();if(data.sounds){var c=MinecraftClient.getInstance();if(c.player!=null)c.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,0.6f,1.2f);}}
 static void next(){for(var e:p().timed)e.turns--;fading.clear();for(var e:p().timed)if(e.turns<=0)fading.add(e);fadeAt=System.currentTimeMillis();p().timed.removeIf(e->e.turns<=0);cooldowns.replaceAll((k,v)->Math.max(0,v-1));save();notifyTurn();}
 static void addEffect(String s){int at=s.lastIndexOf(':');if(at<1)throw new IllegalArgumentException();int n=Integer.parseInt(s.substring(at+1).trim());if(n<1||n>999)throw new IllegalArgumentException();String name=s.substring(0,at).trim();p().timed.removeIf(e->e.name.equals(name));p().timed.add(new Effect(name,n));arrivals.put(name,System.currentTimeMillis());save();}
 static void draw(DrawContext g,MinecraftClient c){long now=System.currentTimeMillis();if(now-fadeAt>400)fading.clear();for(int i=0;i<3;i++){if(!visible(i))continue;int x=px(i,c),y=py(i,c),w=width(i,c),h=height(i);g.fill(x,y,x+w,y+h,(data.opacity<<24)|0x17151B);border(g,x,y,w,h,theme());label(g,c,names[i],x+5,y+5,theme());if(c.currentScreen instanceof ChatScreen)label(g,c,"::",x+w-12,y+h-10,MUTED);
 if(i==0){for(int j=0;j<Math.min(6,initiative.size());j++){int k=(turnIndex+j)%initiative.size();label(g,c,c.textRenderer.trimToWidth((j==0?"> ":"  ")+initiative.get(k),w-10),x+5,y+18+j*12,j==0?theme():MUTED);}}
 if(i==1){var all=new ArrayList<>(p().timed);all.addAll(fading);for(int j=0;j<Math.min(6,all.size());j++){var e=all.get(j);long age=now-arrivals.getOrDefault(e.name,0L);int offset=data.animations?(int)Math.max(0,12-age/20):0;int alpha=e.turns<=0&&data.animations?(int)Math.max(5,255*(400-(now-fadeAt))/400):255;label(g,c,c.textRenderer.trimToWidth(e.name,w-32),x+5+offset,y+18+j*13,(alpha<<24)|0xD2B78B);label(g,c,e.turns+"T",x+w-23,y+18+j*13,(alpha<<24)|0xAAA2A0);}}
 if(i==2){for(int j=0;j<abilities.length;j++){String a=abilities[j];int bx=x+4+(j%2)*(w-8)/2,by=y+17+(j/2)*19,bw=(w-8)/2-2;g.fill(bx,by,bx+bw,by+17,0xFF30292C);String text=c.textRenderer.trimToWidth(a,bw-4);centered(g,c,text,bx+bw/2,by+4,cooldowns.getOrDefault(a,0)>0?MUTED:a.equals(selected)?theme():0xFFE2DDDA);}label(g,c,c.textRenderer.trimToWidth(selected+" | CD "+cooldowns.getOrDefault(selected,0),w-10),x+5,y+96,theme());}}
 if(data.animations&&now-hpAt<1100){int yy=top(c)+38-(int)((now-hpAt)/55);label(g,c,(hpDelta>0?"+":"")+hpDelta+" HP",left(c)+65,yy,hpDelta>0?GREEN:RED);}
 if(data.notifications&&now-toastAt<1800)centered(g,c,toast,c.getWindow().getScaledWidth()/2,35,theme());
 if(data.diceHud&&now-rollAt<3400)drawRoll(g,c,now);}
 static void drawRoll(DrawContext g,MinecraftClient c,long now){
  int cx=c.getWindow().getScaledWidth()/2,cy=78;long age=now-rollAt;boolean rolling=data.animations&&age<950;
  List<Integer> values=rollMessage==null?List.of(result):rollMessage.dice();int count=Math.min(6,values.size());int spacing=42;int w=Math.max(164,count*spacing+12);int accent=!rolling&&natural&&result==20?0xFFFFD278:!rolling&&natural&&result==1?RED:theme();
  g.fill(cx-w/2,cy-24,cx+w/2,cy+91,0xEE17151B);border(g,cx-w/2,cy-24,w,115,accent);
  centered(g,c,rollMessage==null?"Dice preview":c.textRenderer.trimToWidth(rollMessage.name(),w-12),cx,cy-18,accent);
  for(int i=0;i<count;i++){int x=cx+(2*i-count+1)*spacing/2;int v=rolling?1+(int)(age/55+i*7)%die:values.get(i);drawDie(g,c,x,cy+18,die,v,rolling?(1-age/950.0)*Math.PI*5+i*.4:0,accent);}
  String title=rolling?"Rolling "+values.size()+"d"+die+"...":natural&&result==20?"NATURAL 20":natural&&result==1?"NATURAL 1":values.size()>count?"Roll result (first 6 shown)":"Roll result";
  centered(g,c,title,cx,cy+47,accent);
  if(!rolling&&rollMessage!=null){centered(g,c,"Total: "+rollMessage.total()+"/"+rollMessage.maximum(),cx,cy+60,0xFFF4E3CC);String breakdown=rollMessage.skill().isEmpty()?"Raw total: "+rollMessage.raw():rollMessage.raw()+(rollMessage.modifier()>=0?" + ":" - ")+Math.abs(rollMessage.modifier())+" "+rollMessage.skill();centered(g,c,breakdown,cx,cy+73,MUTED);}
 }
 static void drawDie(DrawContext g,MinecraftClient c,int cx,int cy,int sides,int value,double angle,int accent){
  int n=sides==4?3:sides==6||sides==8?4:sides==10?5:sides==12?5:6;int radius=19;int[] xs=new int[n],ys=new int[n];for(int i=0;i<n;i++){double a=angle+i*2*Math.PI/n-Math.PI/2+(sides==6?Math.PI/4:0);xs[i]=cx+(int)Math.round(Math.cos(a)*radius);ys[i]=cy+(int)Math.round(Math.sin(a)*radius);}
  for(int y=cy-radius;y<=cy+radius;y++){double lo=1e9,hi=-1e9;for(int i=0;i<n;i++){int j=(i+1)%n;if((ys[i]<=y&&ys[j]>y)||(ys[j]<=y&&ys[i]>y)){double x=xs[i]+(double)(y-ys[i])*(xs[j]-xs[i])/(ys[j]-ys[i]);lo=Math.min(lo,x);hi=Math.max(hi,x);}}if(lo<=hi)g.fill((int)Math.ceil(lo),y,(int)Math.floor(hi)+1,y+1,0xFF453445);}
  for(int i=0;i<n;i++)line(g,xs[i],ys[i],xs[(i+1)%n],ys[(i+1)%n],accent);if(sides!=6)for(int i=0;i<n;i++)line(g,xs[i],ys[i],cx,cy,0xFF79654A);centered(g,c,""+value,cx,cy-4,0xFFF4E3CC);
 }
 static void line(DrawContext g,int x,int y,int x2,int y2,int color){int dx=Math.abs(x2-x),dy=-Math.abs(y2-y),sx=x<x2?1:-1,sy=y<y2?1:-1,err=dx+dy;while(true){g.fill(x,y,x+1,y+1,color);if(x==x2&&y==y2)break;int e=2*err;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}}

 static int theme(){return switch(data.theme){case 1->0xFFB49BE8;case 2->0xFF93C5AB;default->GOLD;};}
 static boolean click(MinecraftClient c,double mx,double my){for(int i=2;i>=0;i--){if(!visible(i))continue;int x=px(i,c),y=py(i,c),w=width(i,c),h=height(i);if(mx<x||mx>=x+w||my<y||my>=y+h)continue;if(my<y+15||(mx>x+w-15&&my>y+h-15)){drag=i;resize=my>=y+15;dx=(int)mx-x;dy=(int)my-y;return true;}if(i==2&&my>=y+17&&my<y+93){int j=((int)(my-y-17)/19)*2+((mx-x-4)>=(w-8)/2?1:0);if(j>=0&&j<abilities.length){selected=abilities[j];Panel panel=new Panel();panel.page=3;panel.notice=panel.ability(selected);c.setScreen(panel);}}return true;}return false;}
 static void tick(MinecraftClient c){if(drag<0)return;if(!(c.currentScreen instanceof ChatScreen)||GLFW.glfwGetMouseButton(c.getWindow().getHandle(),0)!=GLFW.GLFW_PRESS){drag=-1;save();return;}double mx=c.mouse.getX()*c.getWindow().getScaledWidth()/c.getWindow().getWidth(),my=c.mouse.getY()*c.getWindow().getScaledHeight()/c.getWindow().getHeight();Layout l=layout(drag);if(resize)l.width=Math.clamp((int)mx-px(drag,c),100,260);else{l.x=Math.max(0,(int)mx-dx);l.y=Math.max(0,(int)my-dy);}}
 static void roll(int sides,int value,boolean raw){if(sides<2||sides>1000||value<1||value>sides)return;rollMessage=null;die=sides;result=value;natural=raw&&sides==20;rollAt=System.currentTimeMillis();}
 static void chat(String message){if(!data.autoRoll)return;RollMessage parsed=RollMessage.parse(message);if(parsed!=null){die=parsed.sides();result=parsed.raw();natural=parsed.knownRaw()&&die==20&&parsed.dice().size()==1;rollMessage=parsed;rollAt=System.currentTimeMillis();lastRoll=message;return;}if(data.rollPattern.isBlank())return;try{Matcher m=Pattern.compile(data.rollPattern).matcher(message);if(m.find()){int sides=Integer.parseInt(m.group("sides")),value=Integer.parseInt(m.group("result"));roll(sides,value,data.rawDice);lastRoll=message;}}catch(Exception ignored){}}
}
