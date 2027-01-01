package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;
import trinity.menu.ShieldedContainerMenu;

/** Container menu registry for ported GUIs. */
public final class TrinityMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(
            Registries.MENU, Trinity.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ShieldedContainerMenu>> SHIELDED_CONTAINER =
            MENUS.register("shielded_container",
                    () -> IMenuTypeExtension.create(ShieldedContainerMenu::new));

    private TrinityMenus() {
    }
}
