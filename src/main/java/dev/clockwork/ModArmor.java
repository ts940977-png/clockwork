package dev.clockwork;

import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Материалы брони: у каждого свой вид на игроке. */
public final class ModArmor {
    static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Clockwork.ID);

    static final DeferredHolder<ArmorMaterial, ArmorMaterial> BRASS = material("brass", 3, 6, 7, 3, 1f);
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> JETPACK = material("jetpack", 2, 5, 6, 2, 0f);
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> GOGGLES = material("goggles", 2, 5, 6, 2, 0f);
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> BOOTS = material("spring_boots", 2, 5, 6, 2, 0f);
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> CHRONO = material("chrono", 2, 5, 6, 2, 0f);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String name, int helmet, int chest,
            int legs, int boots, float toughness) {
        return MATERIALS.register(name, () -> {
            var defense = new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class);
            defense.put(ArmorItem.Type.HELMET, helmet);
            defense.put(ArmorItem.Type.CHESTPLATE, chest);
            defense.put(ArmorItem.Type.LEGGINGS, legs);
            defense.put(ArmorItem.Type.BOOTS, boots);
            defense.put(ArmorItem.Type.BODY, chest);
            return new ArmorMaterial(defense, 14, SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Clockwork.ID, name))),
                    toughness, 0f);
        });
    }
}
