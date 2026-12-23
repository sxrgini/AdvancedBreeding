package com.iiampanda.icbreed;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.iiampanda.icbreed.genetics.Genetics;
import com.iiampanda.icbreed.genetics.Taming;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** /advb ownertransfer: moves a tame from one player to another. */
public final class OwnerTransfer {
    private OwnerTransfer() {
    }

    public static UUID ownerId(Mob m) {
        Taming t = com.iiampanda.icbreed.platform.Att.get(m, Genetics.TAMING);
        if (t != null && t.owner().isPresent()) return t.owner().get();
        if (m instanceof net.minecraft.world.entity.OwnableEntity o) {
            var r = o.getOwnerReference();
            if (r != null) return r.getUUID();
        }
        return null;
    }

    private static boolean isOp(CommandSourceStack src) {
        return net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS).test(src);
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    public static int run(CommandSourceStack src, String name, ServerPlayer from, ServerPlayer to, String id) {
        ServerPlayer self = src.getPlayer();
        if (!isOp(src) && (self == null || !self.getUUID().equals(from.getUUID()))) {
            src.sendFailure(Component.translatable("advbreeding.cmd.transfer.not_yours"));
            return 0;
        }
        if (from.getUUID().equals(to.getUUID())) {
            src.sendFailure(Component.translatable("advbreeding.cmd.transfer.same"));
            return 0;
        }
        List<Mob> found = new ArrayList<>();
        for (ServerLevel level : src.getServer().getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (!(e instanceof Mob m) || !m.isAlive() || !Genetics.supports(m) || !Genetics.isTamed(m)) continue;
                if (!from.getUUID().equals(ownerId(m))) continue;
                if (!Genetics.displayName(m).equalsIgnoreCase(name)) continue;
                if (id != null && !m.getUUID().toString().equalsIgnoreCase(id)) continue;
                found.add(m);
            }
        }
        if (found.isEmpty()) {
            src.sendFailure(Component.translatable("advbreeding.cmd.transfer.none", name, from.getName()));
            return 0;
        }
        if (found.size() > 1) {
            MutableComponent msg = Component.literal("Which " + name.toUpperCase() + " would you like to transfer? ");
            for (Mob m : found) {
                String cmd = "/advb ownertransfer " + quote(name) + " " + from.getName().getString() + " " + to.getName().getString() + " " + m.getUUID();
                String sex = Genetics.getOrCreate(m).sex.symbol;
                msg.append(Component.literal("[" + name.toUpperCase() + " (" + m.getType().getDescription().getString() + sex + ")]")
                        .withStyle(s -> s.withColor(ChatFormatting.GREEN).withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(cmd))));
                msg.append(Component.literal(" "));
            }
            src.sendSuccess(() -> msg, false);
            return found.size();
        }
        Mob m = found.get(0);
        transfer(m, to);
        src.sendSuccess(() -> Component.translatable("advbreeding.cmd.transfer.done", Genetics.displayName(m), from.getName(), to.getName()), true);
        to.sendSystemMessage(Component.translatable("advbreeding.cmd.transfer.received", Genetics.displayName(m), from.getName()));
        return 1;
    }

    public static void transfer(Mob m, ServerPlayer to) {
        Taming t = com.iiampanda.icbreed.platform.Att.get(m, Genetics.TAMING);
        if (t != null) com.iiampanda.icbreed.platform.Att.set(m, Genetics.TAMING, t.withOwner(to.getUUID()));
        if (m instanceof net.minecraft.world.entity.TamableAnimal ta) ta.setOwner(to);
        else if (m instanceof net.minecraft.world.entity.animal.equine.AbstractHorse ah) ah.setOwner(to);
    }
}
