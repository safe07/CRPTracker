package dev.crptoolkit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.ChatScreen;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.*;

public final class Toolkit implements ClientModInitializer {
 static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
 static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crp-toolkit.json");
 static Data data = new Data();
 static final int HUD_W=180, HUD_H=204, BUTTON_Y=166, BUTTON_STEP=19;
 static boolean combat, tracking, paused, anchored;
 static double x,z,used;
 static int round=1;
 static boolean action=true, bonus=true, reaction=true;
 static final Deque<String> undo = new ArrayDeque<>();
 static class Profile {
  String name="New character"; int maxHp=35,hp=35,ac=10,ap=2,sp=2,move=8,maxAp=2,maxSp=2,temp=0,pots=0,consumables=0;
  ArrayList<Widgets.Effect> timed=new ArrayList<>(); String statuses="None", armor="Boiled Leather", feats="", emotes="", training=""; int str=1,dex=0,intel=2; boolean spellblade; ArrayList<String> effects=new ArrayList<>();
 }
 static class Data { ArrayList<Widgets.Layout> layouts=new ArrayList<>(List.of(new Widgets.Layout(),new Widgets.Layout(),new Widgets.Layout())); int theme=0; boolean sounds=true,notifications=true,diceHud=true,autoRoll=true,rawDice=false; String rollPattern=""; ArrayList<Profile> profiles=new ArrayList<>(List.of(new Profile())); int selected=0; boolean hud=true, animations=true, initiativeHud=true, effectsHud=true, abilityHud=false; int opacity=220; int hudX=8,hudY=8; ArrayList<String> history=new ArrayList<>(); }
 static Profile p(){return data.profiles.get(data.selected);}
 static void save(){try{Files.createDirectories(FILE.getParent());Path tmp=FILE.resolveSibling("crp-toolkit.tmp");Files.writeString(tmp,GSON.toJson(data));Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}catch(Exception e){System.err.println("CRP Toolkit save: "+e);}}
 static void load(){try{if(Files.exists(FILE)){Data d=GSON.fromJson(Files.readString(FILE),Data.class);if(d!=null&&d.profiles!=null&&!d.profiles.isEmpty()){data=d;data.selected=Math.clamp(data.selected,0,data.profiles.size()-1);}}}catch(Exception e){System.err.println("CRP Toolkit load: "+e);}}
 static void snapshot(){undo.push(GSON.toJson(p()));if(undo.size()>50)undo.removeLast();}
 static void restore(){if(!undo.isEmpty()){data.profiles.set(data.selected,GSON.fromJson(undo.pop(),Profile.class));save();}}
 static void startTurn(){tracking=true;paused=false;anchored=false;used=0;action=bonus=reaction=true;spent=false;steel=false;log("Start turn");if(round>1)Widgets.next();else Widgets.notifyTurn();}
 static void endCombat(){combat=false;tracking=false;anchored=false;}
 static String card(){Profile p=p();return p.name+" | HP "+p.hp+"/"+p.maxHp+" | Temp HP "+p.temp+" | AC "+p.ac+" | AP "+p.ap+" | SP "+p.sp+" | Movement "+p.move+" | Pots "+p.pots+"/3 | Consumables "+p.consumables+"/4 | Statuses: "+p.statuses;}
 @Override public void onInitializeClient(){load();
  ScreenEvents.AFTER_INIT.register((client,screen,w,h)->{if(screen instanceof ChatScreen){
   ScreenEvents.afterRender(screen).register((scr,g,mx,my,delta)->{if(data.hud)drawHud(g,client);});
   ScreenMouseEvents.allowMouseClick(screen).register((scr,mx,my,button)->{if(button!=0||!data.hud)return true;int l=left(client),t=top(client);if(Widgets.click(client,mx,my))return false;if(mx<l||mx>=l+HUD_W||my<t+BUTTON_Y||my>=t+HUD_H)return true;int col=(int)(mx-l)/(HUD_W/2), row=(int)(my-t-BUTTON_Y)/BUTTON_STEP;int bx=l+col*(HUD_W/2), by=t+BUTTON_Y+row*BUTTON_STEP;if(mx<bx+4||mx>=bx+HUD_W/2-4||my>=by+17)return true;int slot=row*2+col;switch(slot){case 0->client.setScreen(new Panel());case 1->{if(!combat){combat=true;round=1;startTurn();}else if(tracking){tracking=false;anchored=false;log("End turn");}else{round++;startTurn();}}case 2->{paused=!paused;anchored=false;}case 3->client.keyboard.setClipboard(card());}return false;});
  }});
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   Widgets.tick(c);if(c.player==null){endCombat();return;}
   double nx=c.player.getX(),nz=c.player.getZ();
   if(combat&&tracking&&!paused){if(anchored){double delta=Math.hypot(nx-x,nz-z);if(delta>3){paused=true;anchored=false;}else used+=delta;}if(!paused)anchored=true;}else anchored=false;
   x=nx;z=nz;
  });
  net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ALLOW_COMMAND.register(command->{
   MinecraftClient c=MinecraftClient.getInstance();
   if(!c.isInSingleplayer()||c.getServer()==null||!LocalRoll.matches(command))return true;
   try{Profile profile=p();String name=profile.name.equals("New character")&&c.player!=null?c.player.getName().getString():profile.name;
    String line=LocalRoll.generate(command,name,profile.str,profile.dex,profile.intel,java.util.concurrent.ThreadLocalRandom.current());
    c.inGameHud.getChatHud().addMessage(Text.literal(line));Widgets.chat(line);
   }catch(IllegalArgumentException e){c.inGameHud.getChatHud().addMessage(Text.literal("CRP Toolkit: "+e.getMessage()));}
   return false;
  });
  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register((message,overlay)->{if(!overlay)Widgets.chat(message.getString());});
  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.CHAT.register((message,signedMessage,sender,params,receptionTimestamp)->Widgets.chat(message.getString()));
  HudRenderCallback.EVENT.register((ctx,tick)->{MinecraftClient c=MinecraftClient.getInstance();if(data.hud&&c.player!=null&&!c.options.hudHidden&&!(c.currentScreen instanceof ChatScreen))drawHud(ctx,c);});
 }
 static float visualHp=-1; static int previousHp=-1, previousAp=-1, previousSp=-1; static long hpChanged, apChanged, spChanged; static String visualName="";
 static final int GOLD=0xFFD2B78B, MUTED=0xFFAAA2A0, RED=0xFFE18A91, PURPLE=0xFFB49BE8, GREEN=0xFF93C5AB;
 static void label(DrawContext g,MinecraftClient c,String text,int x,int y,int color){g.drawTextWithShadow(c.textRenderer,text,x,y,color);}
 static void centered(DrawContext g,MinecraftClient c,String text,int x,int y,int color){g.drawCenteredTextWithShadow(c.textRenderer,text,x,y,color);}
 static void border(DrawContext g,int x,int y,int w,int h,int color){g.fill(x,y,x+w,y+1,color);g.fill(x,y+h-1,x+w,y+h,color);g.fill(x,y,x+1,y+h,color);g.fill(x+w-1,y,x+w,y+h,color);}
 static void icon(DrawContext g,String name,int x,int y,int color){PixelIcons.draw(g,name,x,y,color);}
 static void pair(DrawContext g,MinecraftClient c,String icon,String text,int cx,int cy,int color){int tw=c.textRenderer.getWidth(text);int x=cx-(tw+12)/2;icon(g,icon,x,cy-4,color);label(g,c,text,x+12,cy-4,color);}
 static void tile(DrawContext g,MinecraftClient c,int x,int y,int w,String icon,String value,String name,int color){g.fill(x,y,x+w,y+39,0xFF242129);PixelIcons.draw(g,icon,x+w/2-4,y+4,color);centered(g,c,value,x+w/2,y+15,color);centered(g,c,name,x+w/2,y+27,MUTED);}
 static void drawHud(DrawContext g,MinecraftClient c){Profile p=p();int l=left(c),t=top(c),w=HUD_W;long now=System.currentTimeMillis();
 if(!visualName.equals(p.name)||visualHp<0){visualName=p.name;visualHp=p.hp;previousHp=p.hp;previousAp=p.ap;previousSp=p.sp;hpChanged=apChanged=spChanged=0;}
 if(previousHp!=p.hp){Widgets.hpDelta=p.hp-previousHp;Widgets.hpAt=now;hpChanged=now;previousHp=p.hp;}if(previousAp!=p.ap){apChanged=now;previousAp=p.ap;}if(previousSp!=p.sp){spChanged=now;previousSp=p.sp;}
 visualHp=data.animations?visualHp+(p.hp-visualHp)*0.18f:p.hp;if(Math.abs(visualHp-p.hp)<.02f)visualHp=p.hp;
 g.fill(l,t,l+w,t+HUD_H,(Math.clamp(data.opacity,30,255)<<24)|0x17151B);border(g,l,t,w,HUD_H,Widgets.theme());
 icon(g,"swords",l+7,t+8,GOLD);label(g,c,c.textRenderer.trimToWidth(p.name,w-34),l+20,t+6,GOLD);label(g,c,(p.spellblade?"Spellblade | ":"")+"Round "+round,l+20,t+18,MUTED);g.fill(l+7,t+31,l+w-7,t+32,0xFF514437);
 icon(g,"heart",l+8,t+38,RED);label(g,c,p.hp+"/"+p.maxHp+(p.temp>0?" +"+p.temp:""),l+20,t+38,RED);pair(g,c,"shield",p.ac+" AC",l+w-33,t+42,0xFFE2DDDA);
 g.fill(l+8,t+51,l+w-8,t+56,0xFF42282E);int hpColor=data.animations&&now-hpChanged<400?0xFFFFA0A0:0xFFB54B50;g.fill(l+8,t+51,l+8+(int)((w-16)*Math.clamp(visualHp/Math.max(1,p.maxHp),0,1)),t+56,hpColor);
 int tw=52;tile(g,c,l+8,t+62,tw,"swords",""+p.ap,"AP",data.animations&&now-apChanged<350?0xFFFFE2A0:GOLD);tile(g,c,l+64,t+62,tw,"spark",p.sp+"/"+p.maxSp,"SP",data.animations&&now-spChanged<350?0xFFE9D5FF:PURPLE);tile(g,c,l+120,t+62,tw,"steps",String.format(Locale.ROOT,"%.1f",Math.max(0,p.move-used))+"/"+p.move,"Move",used>p.move?(data.animations&&now%700<350?0xFFFF5555:RED):GREEN);
 String[] acts={"Action","Bonus","Reaction"},icons={"sword","bolt","shield"};boolean[] available={action,bonus,reaction};for(int i=0;i<3;i++){int bx=l+8+i*56;g.fill(bx,t+105,bx+52,t+130,0xFF242129);int col=available[i]?0xFFB9CE9D:0xFF625B60;icon(g,icons[i],bx+22,t+108,col);centered(g,c,acts[i],bx+26,t+119,col);}
 g.fill(l+8,t+135,l+w-8,t+136,0xFF514437);label(g,c,c.textRenderer.trimToWidth(p.statuses,w-16),l+8,t+141,MUTED);label(g,c,!combat?"Open chat to start":paused?"Movement paused":tracking?"Tracking movement":"Turn ended",l+8,t+153,GOLD);
 String[] buttons={"Menu",!combat?"Start":tracking?"End turn":"Next",paused?"Resume":"Pause","Copy card"};String[] bi={"book","next",paused?"next":"pause","copy"};for(int i=0;i<4;i++){int bx=l+(i%2)*(w/2),by=t+BUTTON_Y+(i/2)*BUTTON_STEP;g.fill(bx+4,by,bx+w/2-4,by+17,0xFF30292C);border(g,bx+4,by,w/2-8,17,0xFF514437);pair(g,c,bi[i],buttons[i],bx+w/4,by+8,GOLD);}
 Widgets.draw(g,c);
 }
 static void drawWidgets(DrawContext g,MinecraftClient c,int l,int t){int w=120;int x=l+HUD_W+5;if(x+w>c.getWindow().getScaledWidth())x=l-w-5;if(x<0)return;int y=t;
 if(data.initiativeHud&&!initiative.isEmpty()){int count=Math.min(6,initiative.size());g.fill(x,y,x+w,y+17+count*12,0xDC17151B);border(g,x,y,w,17+count*12,0xFF79654A);label(g,c,"Initiative",x+5,y+4,GOLD);for(int i=0;i<count;i++){int j=(turnIndex+i)%initiative.size();label(g,c,c.textRenderer.trimToWidth((i==0?"> ":"  ")+initiative.get(j),w-10),x+5,y+15+i*12,i==0?GOLD:MUTED);}y+=22+count*12;}
 if(data.effectsHud&&!p().statuses.equalsIgnoreCase("None")){g.fill(x,y,x+w,y+29,0xDC17151B);border(g,x,y,w,29,0xFF79654A);label(g,c,"Effects",x+5,y+4,GOLD);label(g,c,c.textRenderer.trimToWidth(p().statuses,w-10),x+5,y+16,MUTED);y+=34;}
 if(data.abilityHud&&p().spellblade){g.fill(x,y,x+w,y+32,0xDC17151B);border(g,x,y,w,32,0xFF79654A);label(g,c,"Spellblade reference",x+5,y+4,GOLD);label(g,c,"Linger | Parry | Scythe",x+5,y+17,MUTED);}
 }
 static int left(MinecraftClient c){return Math.max(0,Math.min(data.hudX,c.getWindow().getScaledWidth()-HUD_W));} static int top(MinecraftClient c){return Math.max(0,Math.min(data.hudY,c.getWindow().getScaledHeight()-HUD_H-25));}
 static void log(String msg){data.history.add("R"+round+" | "+p().name+" | "+msg);if(data.history.size()>2000)data.history.remove(0);save();}
 static ArrayList<String> initiative=new ArrayList<>(); static int turnIndex=0; static boolean spent=false,arcane=false,steel=false; static String lastTrigger="";
 static void advance(){if(!initiative.isEmpty()){turnIndex=(turnIndex+1)%initiative.size();if(turnIndex==0)round++;}else round++;startTurn();}

 static class Panel extends Screen {
  int page=0; String notice=""; TextFieldWidget entry; TextFieldWidget name,status; final ArrayList<TextFieldWidget> fields=new ArrayList<>();
  Panel(){super(Text.literal("CRP Toolkit"));}
  void btn(String s,int x,int y,int w,Runnable r){addDrawableChild(ButtonWidget.builder(Text.literal(s),b->r.run()).dimensions(x,y,w,20).build());}
  void refresh(){clearChildren();init();}
  void edit(Runnable r){snapshot();r.run();log("Manual edit: "+card());refresh();}
  @Override protected void init(){fields.clear();int l=width/2-150,t=35;Profile p=p();
   String[] tabs={"Combat","Profile","Tools","Abilities","Turns","Journal","Visual"};for(int i=0;i<tabs.length;i++){final int j=i;btn(tabs[i],l+i*43,t,42,()->{page=j;refresh();});}t+=28;
   if(page==0){
    btn(combat?"End combat":"Start combat",l,t,145,()->{if(combat)endCombat();else{combat=true;round=1;startTurn();}refresh();});btn("Next turn",l+155,t,145,()->{if(combat){advance();}refresh();});t+=24;
    adjust("HP",p.hp,l,t,()->p.hp=Math.max(0,p.hp-1),()->p.hp=Math.min(p.maxHp,p.hp+1));adjust("Temp",p.temp,l+155,t,()->p.temp=Math.max(0,p.temp-1),()->p.temp++);t+=24;
    adjust("AP",p.ap,l,t,()->p.ap=Math.max(0,p.ap-1),()->p.ap=Math.min(p.maxAp,p.ap+1));adjust("SP",p.sp,l+155,t,()->p.sp=Math.max(0,p.sp-1),()->p.sp=Math.min(p.maxSp,p.sp+1));t+=24;
    btn("Action: "+action,l,t,95,()->{action=!action;refresh();});btn("Bonus: "+bonus,l+102,t,95,()->{bonus=!bonus;refresh();});btn("React: "+reaction,l+204,t,95,()->{reaction=!reaction;refresh();});t+=24;
    btn("Move -1",l,t,95,()->{used=Math.max(0,used-1);refresh();});btn("Move +1",l+102,t,95,()->{used++;refresh();});btn(paused?"Resume":"Pause move",l+204,t,95,()->{paused=!paused;anchored=false;refresh();});t+=24;
    adjust("Pots",p.pots,l,t,()->p.pots=Math.max(0,p.pots-1),()->p.pots++);adjust("Items",p.consumables,l+155,t,()->p.consumables=Math.max(0,p.consumables-1),()->p.consumables++);t+=24;
    btn("Copy card",l,t,95,()->client.keyboard.setClipboard(card()));btn("Undo stats",l+102,t,95,()->{restore();refresh();});btn("Reset move",l+204,t,95,()->{used=0;anchored=false;refresh();});
   }else if(page==1){
    name=new TextFieldWidget(textRenderer,l,t,300,20,Text.literal("Name"));name.setText(p.name);addDrawableChild(name);t+=25;
    int[] vals={p.maxHp,p.ac,p.maxAp,p.maxSp,p.move};String[] labels={"Max HP","AC","Max AP","Max SP","Movement"};for(int i=0;i<5;i++){TextFieldWidget f=new TextFieldWidget(textRenderer,l+i*61,t+12,55,20,Text.literal(labels[i]));f.setText(""+vals[i]);fields.add(f);addDrawableChild(f);}t+=38;
    status=new TextFieldWidget(textRenderer,l,t,300,20,Text.literal("Statuses"));status.setMaxLength(256);status.setText(p.statuses);addDrawableChild(status);t+=25;
    btn("Save profile",l,t,145,()->{try{int[] v=fields.stream().mapToInt(f->Integer.parseInt(f.getText())).toArray();for(int n:v)if(n<0||n>999)throw new IllegalArgumentException();snapshot();p.name=name.getText();p.maxHp=Math.max(1,v[0]);p.hp=Math.min(p.hp,p.maxHp);p.ac=v[1];p.maxAp=v[2];p.maxSp=v[3];p.move=v[4];p.ap=Math.min(p.ap,p.maxAp);p.sp=Math.min(p.sp,p.maxSp);p.statuses=status.getText();save();refresh();}catch(Exception e){name.setText("Invalid stats - reenter name");}});btn("Refill resources",l+155,t,145,()->edit(()->{p.hp=p.maxHp;p.ap=p.maxAp;p.sp=p.maxSp;p.temp=p.pots=p.consumables=0;}));t+=24;
    btn("Previous profile",l,t,95,()->{endCombat();undo.clear();data.selected=Math.floorMod(data.selected-1,data.profiles.size());save();refresh();});btn("New profile",l+102,t,95,()->{endCombat();undo.clear();data.profiles.add(new Profile());data.selected=data.profiles.size()-1;save();refresh();});btn("Next profile",l+204,t,95,()->{endCombat();undo.clear();data.selected=(data.selected+1)%data.profiles.size();save();refresh();});
   }else if(page==2){btn("Animations: "+data.animations,l,t,145,()->{data.animations=!data.animations;save();refresh();});btn("Copy combat card",l+155,t,145,()->client.keyboard.setClipboard(card()));t+=25;btn("Copy /roll 1d20",l,t,145,()->client.keyboard.setClipboard("/roll 1d20"));btn("Copy /roll 2d6",l+155,t,145,()->client.keyboard.setClipboard("/roll 2d6"));t+=25;btn("HUD left",l,t,72,()->{data.hudX-=20;save();});btn("HUD right",l+75,t,72,()->{data.hudX+=20;save();});btn("HUD up",l+150,t,72,()->{data.hudY-=20;save();});btn("HUD down",l+225,t,75,()->{data.hudY+=20;save();});t+=25;entry=field(l,t,"1d8+5+1d2");t+=24;btn("Dice calculator",l,t,145,()->{notice=Dice.describe(entry.getText());});btn("Copy roll",l+155,t,145,()->client.keyboard.setClipboard("/roll "+entry.getText()));t+=24;btn("Reset HUD position",l,t,145,()->{data.hudX=data.hudY=8;data.hud=true;save();});btn("Export history",l+155,t,145,()->client.keyboard.setClipboard(String.join("\n",data.history)));t+=24;btn("Initiative HUD: "+data.initiativeHud,l,t,145,()->{data.initiativeHud=!data.initiativeHud;save();refresh();});btn("Effects HUD: "+data.effectsHud,l+155,t,145,()->{data.effectsHud=!data.effectsHud;save();refresh();});t+=24;btn("Ability HUD: "+data.abilityHud,l,t,145,()->{data.abilityHud=!data.abilityHud;save();refresh();});btn("Opacity: "+data.opacity,l+155,t,145,()->{data.opacity=data.opacity>=250?100:Math.min(255,data.opacity+30);save();refresh();});
   }else if(page==3){String[] names={"Linger","Flaming Scythe","Backdraft","Combustion","Steelweaver","Parry","Rapier"};for(int i=0;i<names.length;i++){final String n=names[i];btn(n,l+(i%2)*150,t+(i/2)*23,145,()->{notice=ability(n);});}t+=96;entry=field(l,t,"Custom ability / emote");t+=24;btn("Copy text",l,t,145,()->client.keyboard.setClipboard(entry.getText()));btn("Record manual action",l+155,t,145,()->{log(entry.getText());notice="Recorded; adjust resources manually.";});
   }else if(page==4){entry=field(l,t,"Name: 15");t+=24;btn("Add initiative",l,t,145,()->{String v=entry.getText();try{Integer.parseInt(v.substring(v.lastIndexOf(':')+1).trim());initiative.add(v);initiative.sort((a,b)->Integer.compare(score(b),score(a)));turnIndex=0;refresh();}catch(Exception e){notice="Use Name: 15";}});btn("Next participant",l+155,t,145,()->{advance();refresh();});t+=24;btn("Previous",l,t,95,()->{if(!initiative.isEmpty())turnIndex=Math.floorMod(turnIndex-1,initiative.size());refresh();});btn("Clear order",l+102,t,95,()->{initiative.clear();turnIndex=0;refresh();});btn("Copy order",l+204,t,95,()->client.keyboard.setClipboard(String.join("\n",initiative)));t+=24;for(int i=0;i<Math.min(5,initiative.size());i++){final int j=i;btn((i==turnIndex?"> ":"")+initiative.get(i),l,t+i*21,300,()->{turnIndex=j;refresh();});}
   }else if(page==5){entry=field(l,t,"Effect, training or combat note");t+=24;btn("Log note",l,t,95,()->{log(entry.getText());refresh();});btn("Save status",l+102,t,95,()->{p.statuses=entry.getText();save();refresh();});btn("Copy log",l+204,t,95,()->client.keyboard.setClipboard(String.join("\n",data.history)));t+=24;for(int i=0;i<Math.min(5,data.history.size());i++){String line=data.history.get(data.history.size()-1-i);btn(line.length()>45?line.substring(0,45):line,l,t+i*21,300,()->notice=line);}}

   if(page==6){entry=field(l,t,"Bleeding: 2");t+=24;btn("Add timed effect",l,t,145,()->{try{Widgets.addEffect(entry.getText());notice="Effect added";}catch(Exception e){notice="Use Name: turns";}});btn("Clear effects",l+155,t,145,()->{p().timed.clear();save();});t+=24;
    btn("Theme: "+data.theme,l,t,95,()->{data.theme=(data.theme+1)%3;save();refresh();});btn("Sound: "+data.sounds,l+102,t,95,()->{data.sounds=!data.sounds;save();refresh();});btn("Notices: "+data.notifications,l+204,t,95,()->{data.notifications=!data.notifications;save();refresh();});t+=24;
    btn("Test D20",l,t,95,()->{Widgets.roll(20,20,true);notice="Close menu to see test";});btn("Dice: "+data.diceHud,l+102,t,95,()->{data.diceHud=!data.diceHud;save();refresh();});btn("Reset widgets",l+204,t,95,()->{data.layouts=new ArrayList<>(List.of(new Widgets.Layout(),new Widgets.Layout(),new Widgets.Layout()));save();});t+=24;
    TextFieldWidget regex=field(l,t,data.rollPattern);t+=24;btn("Save roll regex",l,t,145,()->{try{java.util.regex.Pattern.compile(regex.getText());data.rollPattern=regex.getText();save();notice="Saved regex";}catch(Exception e){notice="Invalid regex";}});btn("Auto rolls: "+data.autoRoll,l+155,t,145,()->{data.autoRoll=!data.autoRoll;save();refresh();});t+=24;
    btn("Set selected CD",l,t,145,()->{try{Widgets.cooldowns.put(Widgets.selected,Math.max(0,Integer.parseInt(entry.getText())));notice="Cooldown set";}catch(Exception e){notice="Enter turns in top field";}});btn("Clear cooldowns",l+155,t,145,()->Widgets.cooldowns.clear());}

  }
  TextFieldWidget field(int x,int y,String value){TextFieldWidget f=new TextFieldWidget(textRenderer,x,y,300,20,Text.literal("Input"));f.setMaxLength(512);f.setText(value);addDrawableChild(f);return f;}
  int score(String s){return Integer.parseInt(s.substring(s.lastIndexOf(':')+1).trim());}
  String ability(String n){int i=p().intel;return switch(n){case "Linger"->"Action | 2 blocks | up to 2 targets | 2d6+"+i;case "Flaming Scythe"->"Action | 15 blocks | 2d4+"+i+"; doubles +1d2";case "Backdraft"->"Reaction | 1d4+"+i+" | jump 4";case "Combustion"->"Bonus | flight 8 | 1d6+"+i;case "Steelweaver"->"Bonus | 1d6+1d4 with Arcane Strike; INT unresolved";case "Parry"->"Reaction | Adamantine rapier +5 AC vs melee";default->"Rapier | 1d8+modifier+1d2 infernal";};}
  void adjust(String s,int n,int x,int y,Runnable minus,Runnable plus){btn("-",x,y,24,()->edit(minus));btn(s+": "+n,x+27,y,91,()->{});btn("+",x+121,y,24,()->edit(plus));}
  @Override public void render(DrawContext g,int mx,int my,float delta){g.fill(0,0,width,height,0xE018141B);super.render(g,mx,my,delta);g.drawCenteredTextWithShadow(textRenderer,"CRP TOOLKIT  |  "+p().name,width/2,15,0xFFE7C49D);if(page==1){String[] labels={"Max HP","AC","Max AP","Max SP","Move"};for(int i=0;i<5;i++)g.drawTextWithShadow(textRenderer,labels[i],width/2-150+i*61,88,0xFFDDDDDD);}if(!notice.isEmpty())g.drawCenteredTextWithShadow(textRenderer,notice,width/2,height-32,0xFFFFD18A);g.drawCenteredTextWithShadow(textRenderer,page==0?String.format(Locale.ROOT,"Movement used: %.2f / %d  |  Round %d",used,p().move,round):page==1?"Manual final stats; save before switching profiles.":"Commands are copied only. No automatic actions.",width/2,height-18,0xFFDDDDDD);}
  @Override public boolean shouldPause(){return false;}
 }
}
