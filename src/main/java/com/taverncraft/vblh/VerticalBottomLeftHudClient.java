package com.taverncraft.vblh;

import net.fabricmc.api.ClientModInitializer;

public final class VerticalBottomLeftHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudConfig.load();
    }
}
