package com.tozyx.elytraonce.fabric;

import com.tozyx.elytraonce.ElytraOnce;
import net.fabricmc.api.ModInitializer;

public final class ElytraOnceFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ElytraOnce.init();
    }
}
