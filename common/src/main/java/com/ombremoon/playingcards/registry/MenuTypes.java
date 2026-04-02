package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.menus.BetBlockMenu;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class MenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(PCReference.MOD_ID,
            Registries.MENU);

    public static final RegistrySupplier<MenuType<BetBlockMenu>> BET_MENU = MENU_TYPES.register("bet",
            () -> new MenuType<BetBlockMenu>(BetBlockMenu::new, FeatureFlags.VANILLA_SET));
}
