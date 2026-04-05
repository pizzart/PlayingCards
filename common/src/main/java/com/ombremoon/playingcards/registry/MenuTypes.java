package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.world.BettingLineMenu;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class MenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(PCReference.MOD_ID,
            Registries.MENU);

    public static final RegistrySupplier<MenuType<BettingLineMenu>> BET_MENU = MENU_TYPES.register("bet",
            () -> new MenuType<BettingLineMenu>(BettingLineMenu::new, FeatureFlags.VANILLA_SET));
}
