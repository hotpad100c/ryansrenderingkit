package ml.mypals.ryansrenderingkit.test;
//? if >=1.16 {

//? if >1.18.2 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
//?} else {
/*import net.fabricmc.fabric.api.client.command.v1.ClientCommands;
import net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource;
*///?}

// Fabric API is optional: only load this class when its command module is present.
final class FabricDebugCommands {
    private FabricDebugCommands() {
    }

    static void register() {
        //? if >1.18.2 {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(DebugCommands.<FabricClientCommandSource>build(FabricClientCommandSource::sendFeedback)));
        //?} else
        //ClientCommands.DISPATCHER.register(DebugCommands.<FabricClientCommandSource>build(FabricClientCommandSource::sendFeedback));
    }
}
//?}
