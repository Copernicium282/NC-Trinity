package trinity;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Trinity.MOD_ID)
public class Trinity {
    public static final String MOD_ID = "trinity";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Trinity(IEventBus modBus) {
        LOGGER.info("Trinity loaded for Minecraft 1.21.1 / NeoForge");
    }
}
