package dev.crptoolkit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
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
 static boolean combat, tracking, paused, anchored;
 static double x,z,used;
 static int round=1;
 static boolean action=true, bonus=true, reaction=true;
 static final Deque<String> undo = new ArrayDeque<>();
 static class Profile {
  String name="New character"; int maxHp=35,hp=35,ac=10,ap=2,sp=2,move=8,maxAp=2,maxSp=2,temp=0,pots=0,consumables=0;
  String statuses="None";
 }
 static class Data { ArrayList<Profile> profiles=new ArrayList<>(List.of(new Profile())); int selected=0; boolean hud=true; }
 static Profile p(){return data.profiles.get(data.selected);}
 static void save(){try{Files.createDirectories(FILE.getParent());Path tmp=FILE.resolveSibling("crp-toolkit.tmp");Files.writeString(tmp,GSON.toJson(data));Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}catch(Exception e){System.err.println("CRP Toolkit save: "+e);}}
 static void load(){try{if(Files.exists(FILE)){Data d=GSON.fromJson(Files.readString(FILE),Data.class);if(d!=null&&d.profiles!=null&&!d.profiles.isEmpty()){data=d;data.selected=Math.clamp(data.selected,0,data.profiles.size()-1);}}}catch(Exception e){System.err.println("CRP Toolkit load: "+e);}}
 static void snapshot(){undo.push(GSON.toJson(p()));if(undo.size()>50)undo.removeLast();}
 static void restore(){if(!undo.isEmpty()){data.profiles.set(data.selected,GSON.fromJson(undo.pop(),Profile.class));save();}}
 static void startTurn(){tracking=true;paused=false;anchored=false;used=0;action=bonus=reaction=true;}
 static void endCombat(){combat=false;tracking=false;anchored=false;}
 static String card(){Profile p=p();return p.name+" | HP "+p.hp+"/"+p.maxHp+" | Temp HP "+p.temp+" | AC "+p.ac+" | AP "+p.ap+" | SP "+p.sp+" | Movement "+p.move+" | Pots "+p.pots+"/3 | Consumables "+p.consumables+"/4 | Statuses: "+p.statuses;}
 @Override public void onInitializeClient(){load();
  KeyBinding menu=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crptoolkit.menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_K,"category.crptoolkit"));
  KeyBinding turn=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.crptoolkit.turn",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_J,"category.crptoolkit"));
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   while(menu.wasPressed())if(c.player!=null)c.setScreen(new Panel());
   while(turn.wasPressed())if(c.player!=null&&combat){if(tracking){tracking=false;anchored=false;}else{round++;startTurn();}}
   if(c.player==null){endCombat();return;}
   double nx=c.player.getX(),nz=c.player.getZ();
   if(combat&&tracking&&!paused){if(anchored){double delta=Math.hypot(nx-x,nz-z);if(delta>3){paused=true;anchored=false;}else used+=delta;}if(!paused)anchored=true;}else anchored=false;
   x=nx;z=nz;
  });
  HudRenderCallback.EVENT.register((ctx,tick)->{MinecraftClient c=MinecraftClient.getInstance();if(data.hud&&combat&&c.player!=null&&!c.options.hudHidden)drawHud(ctx,c);});
 }
 static void drawHud(DrawContext g,MinecraftClient c){Profile p=p();int left=8,top=8,w=205;g.fill(left,top,left+w,top+91,0xDB151218);g.fill(left,top,left+3,top+91,0xFFB34B48);g.drawTextWithShadow(c.textRenderer,p.name+"  |  Round "+round,left+8,top+6,0xFFF1D8B8);g.drawTextWithShadow(c.textRenderer,"HP "+p.hp+"/"+p.maxHp+"  +"+p.temp+" temp   AC "+p.ac,left+8,top+20,0xFFFFFFFF);g.fill(left+8,top+32,left+w-8,top+37,0xFF43343A);g.fill(left+8,top+32,left+8+(int)((w-16)*Math.clamp(p.hp/(double)Math.max(1,p.maxHp),0,1)),top+37,0xFFB34B48);g.drawTextWithShadow(c.textRenderer,"AP "+p.ap+"  SP "+p.sp+"  Move "+String.format(Locale.ROOT,"%.1f/%d",Math.max(0,p.move-used),p.move),left+8,top+42,used>p.move?0xFFFF7777:0xFFFFFFFF);g.drawTextWithShadow(c.textRenderer,"Action "+(action?"Y":"N")+"  Bonus "+(bonus?"Y":"N")+"  React "+(reaction?"Y":"N"),left+8,top+54,0xFFDDDDDD);g.drawTextWithShadow(c.textRenderer,paused?"Movement paused: review / K":tracking?"Tracking manual movement":"Turn ended",left+8,top+66,0xFFE0B477);g.drawTextWithShadow(c.textRenderer,"K: toolkit   J: end/start turn",left+8,top+78,0xFFAAAAAA);}
 static class Panel extends Screen {
  int page=0; TextFieldWidget name,status; final ArrayList<TextFieldWidget> fields=new ArrayList<>();
  Panel(){super(Text.literal("CRP Toolkit"));}
  void btn(String s,int x,int y,int w,Runnable r){addDrawableChild(ButtonWidget.builder(Text.literal(s),b->r.run()).dimensions(x,y,w,20).build());}
  void refresh(){clearChildren();init();}
  void edit(Runnable r){snapshot();r.run();save();refresh();}
  @Override protected void init(){fields.clear();int l=width/2-150,t=35;Profile p=p();
   btn("Combat",l,t,95,()->{page=0;refresh();});btn("Profile",l+102,t,95,()->{page=1;refresh();});btn("Tools",l+204,t,95,()->{page=2;refresh();});t+=28;
   if(page==0){
    btn(combat?"End combat":"Start combat",l,t,145,()->{if(combat)endCombat();else{combat=true;round=1;startTurn();}refresh();});btn("Next turn",l+155,t,145,()->{if(combat){round++;startTurn();}refresh();});t+=24;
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
   }else{btn("HUD: "+data.hud,l,t,145,()->{data.hud=!data.hud;save();refresh();});btn("Copy combat card",l+155,t,145,()->client.keyboard.setClipboard(card()));t+=25;btn("Copy /roll 1d20",l,t,145,()->client.keyboard.setClipboard("/roll 1d20"));btn("Copy /roll 2d6",l+155,t,145,()->client.keyboard.setClipboard("/roll 2d6"));}
  }
  void adjust(String s,int n,int x,int y,Runnable minus,Runnable plus){btn("-",x,y,24,()->edit(minus));btn(s+": "+n,x+27,y,91,()->{});btn("+",x+121,y,24,()->edit(plus));}
  @Override public void render(DrawContext g,int mx,int my,float delta){g.fill(0,0,width,height,0xE018141B);super.render(g,mx,my,delta);g.drawCenteredTextWithShadow(textRenderer,"CRP TOOLKIT  |  "+p().name,width/2,15,0xFFE7C49D);if(page==1){String[] labels={"Max HP","AC","Max AP","Max SP","Move"};for(int i=0;i<5;i++)g.drawTextWithShadow(textRenderer,labels[i],width/2-150+i*61,88,0xFFDDDDDD);}g.drawCenteredTextWithShadow(textRenderer,page==0?String.format(Locale.ROOT,"Movement used: %.2f / %d  |  Round %d",used,p().move,round):page==1?"Manual final stats; save before switching profiles.":"Commands are copied only. No automatic actions.",width/2,height-18,0xFFDDDDDD);}
  @Override public boolean shouldPause(){return false;}
 }
}
