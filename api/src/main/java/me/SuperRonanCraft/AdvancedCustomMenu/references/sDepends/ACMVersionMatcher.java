package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

import me.SuperRonanCraft.ACMVersionWrapper;
import me.SuperRonanCraft.Wrapper1_15_R1;
import org.bukkit.Bukkit;

import java.util.Arrays;
import java.util.List;

public class ACMVersionMatcher {

    private final String serverVersion = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3].substring(1);
    /**
     * All available {@link ACMVersionWrapper}s
     */
    private final List<Class<? extends ACMVersionWrapper>> versions = Arrays.asList(
            /*Wrapper1_8_R1.class,
            Wrapper1_8_R2.class,
            Wrapper1_8_R3.class,
            Wrapper1_9_R1.class,
            Wrapper1_9_R2.class,
            Wrapper1_10_R1.class,
            Wrapper1_11_R1.class,
            Wrapper1_12_R1.class,
            Wrapper1_13_R1.class,
            Wrapper1_13_R2.class,
            Wrapper1_14_R1.class,*/
            Wrapper1_15_R1.class
    );

    /**
     * Matches the server version to it's {@link ACMVersionWrapper}
     *
     * @return The {@link ACMVersionWrapper} for this server
     * @throws RuntimeException If AnvilGUI doesn't support this server version
     */
    public ACMVersionWrapper match() {
        try {
            return versions.stream()
                    .filter(version -> version.getSimpleName().substring(7).equals(serverVersion))
                    .findFirst().orElseThrow(() -> new RuntimeException("Your server version isn't supported in AdvancedCustomMenu!"))
                    .newInstance();
        } catch (IllegalAccessException | InstantiationException ex) {
            throw new RuntimeException(ex);
        }
    }

}
