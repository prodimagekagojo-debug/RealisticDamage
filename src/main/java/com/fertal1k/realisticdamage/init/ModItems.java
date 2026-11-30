package com.fertal1k.realisticdamage.init;

import com.fertal1k.realisticdamage.RealisticDamageMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RealisticDamageMod.MOD_ID);

    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> SPLINT = ITEMS.register("splint",
            () -> new Item(new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> PAINKILLER = ITEMS.register("painkiller",
            () -> new Item(new Item.Properties().stacksTo(16)));
}
