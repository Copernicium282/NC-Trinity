package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Container menu registry for ported GUIs. */
public final class TrinityMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(
            Registries.MENU, Trinity.MOD_ID);

    private TrinityMenus() {
    }
}
