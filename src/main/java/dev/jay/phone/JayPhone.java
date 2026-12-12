package dev.jay.phone;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class JayPhone implements ModInitializer {
    public static final String MOD_ID = "jayphone";

    /** Set by the client side. Does nothing on a dedicated server. */
    public static Runnable openPhone = () -> {};

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "phone"));
        Item phone = Registry.register(BuiltInRegistries.ITEM, key,
                new PhoneItem(new Item.Properties().setId(key).stacksTo(1)));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(phone));

        // Hand out a phone when a player joins without one.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var inventory = handler.player.getInventory();
            if (!inventory.contains(new ItemStack(phone))) {
                inventory.add(new ItemStack(phone));
            }
        });
    }
}
