package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Sound event registry. */
public final class TrinitySounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(
            Registries.SOUND_EVENT, Trinity.MOD_ID);

    private TrinitySounds() {
    }
}
