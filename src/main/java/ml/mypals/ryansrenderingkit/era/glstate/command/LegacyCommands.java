package ml.mypals.ryansrenderingkit.era.glstate.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.ComponentUtils;

// Fabric API for 1.15 has no client commands: chat lines starting with "/" are offered to this dispatcher first.
public final class LegacyCommands {
    public static final CommandDispatcher<LegacyCommandSource> DISPATCHER = new CommandDispatcher<>();
    private static final LegacyCommandSource SOURCE = new LegacyCommandSource();

    private LegacyCommands() {
    }

    public static boolean execute(String command) {
        ParseResults<LegacyCommandSource> parse = DISPATCHER.parse(command, SOURCE);
        if (parse.getContext().getNodes().isEmpty()) {
            return false;
        }
        try {
            DISPATCHER.execute(parse);
        } catch (CommandSyntaxException e) {
            SOURCE.sendError(ComponentUtils.fromMessage(e.getRawMessage()));
        }
        return true;
    }
}
