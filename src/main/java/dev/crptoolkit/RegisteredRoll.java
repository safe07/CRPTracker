package dev.crptoolkit;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Registers a real Brigadier command on the integrated server only. */
final class RegisteredRoll {
 static void register() {
  CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
   if (!environment.integrated) return;
   var dice = CommandManager.argument("number", StringArgumentType.word())
    .suggests((context, builder) -> {
     for (String value : new String[]{"1d20","1d4","1d6","1d8","1d10","1d12","2d6","2d4","3d6","4d6"})
      if (value.startsWith(builder.getRemaining().toLowerCase(Locale.ROOT))) builder.suggest(value);
     return builder.buildFuture();
    }).executes(context -> execute(context, "", false));
   for (String skill : new String[]{"strength", "dexterity", "intelligence"}) {
    dice.then(CommandManager.literal(skill)
     .executes(context -> execute(context, skill, false))
     .then(CommandManager.literal("rp").executes(context -> execute(context, skill, true))));
   }
   dice.then(CommandManager.literal("rp").executes(context -> execute(context, "", true)));
   dispatcher.register(CommandManager.literal("roll").then(dice));
  });
 }
 private static int execute(CommandContext<ServerCommandSource> context, String skill, boolean rp) {
  var source = context.getSource();
  var player = source.getPlayer();
  if (player == null) { source.sendError(Text.literal("This test command requires a player.")); return 0; }
  var id = player.getUuid();
  var server = source.getServer();
  String command = "roll " + StringArgumentType.getString(context, "number") + (skill.isEmpty()?"":" "+skill) + (rp?" rp":"");
  MinecraftClient client = MinecraftClient.getInstance();
  // Read the local profile only on the client thread; return feedback on the server thread.
  client.execute(() -> {
   if (client.getServer() != server || client.player == null || !client.player.getUuid().equals(id)) {
    server.execute(() -> source.sendError(Text.literal("CRP Toolkit test rolls are available to the local world host only.")));
    return;
   }
   try {
    Toolkit.Profile profile = Toolkit.p();
    String name = profile.name.equals("New character") ? client.player.getName().getString() : profile.name;
    String line = LocalRoll.generate(command, name, profile.str, profile.dex, profile.intel, ThreadLocalRandom.current());
    server.execute(() -> source.sendFeedback(() -> Text.literal(line), false));
   } catch (IllegalArgumentException e) {
    server.execute(() -> source.sendError(Text.literal("CRP Toolkit: " + e.getMessage())));
   }
  });
  return 1;
 }
}
