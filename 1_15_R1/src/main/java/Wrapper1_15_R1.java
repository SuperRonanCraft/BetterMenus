import net.minecraft.server.v1_15_R1.*;
import org.bukkit.craftbukkit.v1_15_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class Wrapper1_15_R1 implements ACMVersionWrapper {

    @Override
    public void sendTitle(Player p, int containerId, String str) {
        PacketPlayOutOpenWindow packet = new PacketPlayOutOpenWindow(containerId, Containers.GENERIC_9X1, new ChatMessage(str));
        ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet);
    }

}
