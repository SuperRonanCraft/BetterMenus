import me.SuperRonanCraft.ACMVersionWrapper;
import net.minecraft.server.v1_14_R1.ChatMessage;
import net.minecraft.server.v1_14_R1.Containers;
import net.minecraft.server.v1_14_R1.PacketPlayOutOpenWindow;
import org.bukkit.craftbukkit.v1_14_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

public class Wrapper1_14_4_R1 implements ACMVersionWrapper {

    @Override
    public void sendTitle(Player p, String str) {
        int containerId = ((CraftPlayer) p).getHandle().activeContainer.windowId;
        PacketPlayOutOpenWindow packet = new PacketPlayOutOpenWindow(containerId, getContainer(p), new ChatMessage(str));
        ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet);
    }

    private Containers<?> getContainer(Player p) {
        InventoryType type = p.getOpenInventory().getTopInventory().getType();
        Containers<?> con = Containers.GENERIC_9X1;
        switch (type) {
            case ANVIL:
                con = Containers.ANVIL; break;
            case CHEST:
                int _size = p.getOpenInventory().getTopInventory().getSize();
                switch (_size) {
                    case 9:
                        con = Containers.GENERIC_9X1; break;
                    case 18:
                        con = Containers.GENERIC_9X2; break;
                    case 27:
                        con = Containers.GENERIC_9X3; break;
                    case 36:
                        con = Containers.GENERIC_9X4; break;
                    case 45:
                        con = Containers.GENERIC_9X5; break;
                    case 54:
                        con = Containers.GENERIC_9X6; break;
                }
        }
        return con;
    }
}
