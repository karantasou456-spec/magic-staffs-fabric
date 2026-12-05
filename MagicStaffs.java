package dev.magicstaffs;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MagicStaffs implements ModInitializer {
    public static final String MOD_ID = "magic_staffs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item STORM_STAFF = register("storm_staff");
    public static final Item NATURE_STAFF = register("nature_staff");
    public static final Item FLAME_STAFF = register("flame_staff");
    public static final Item APPRENTICE_STAFF = register("apprentice_staff");

    private static Item register(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id,
                new Item(new Item.Settings().registryKey(key).maxCount(1)));
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Magic Staffs loaded. The four staff items are registered.");
    }
}
