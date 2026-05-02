package com.grebeshok105.powerborne.item;

import com.grebeshok105.powerborne.Powerborne;
import com.grebeshok105.powerborne.block.PowerborneBlocks;
import com.grebeshok105.powerborne.thor.ThorConstants;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Rarity;

public final class PowerborneItems {
    private static final RegistryEntry<ArmorMaterial> THOR_ARMOR_MATERIAL = RegistryEntry.of(new ArmorMaterial(
            Map.of(
                    ArmorItem.Type.BOOTS, 3,
                    ArmorItem.Type.LEGGINGS, 6,
                    ArmorItem.Type.CHESTPLATE, 8,
                    ArmorItem.Type.HELMET, 3),
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            (Supplier<Ingredient>) Ingredient::empty,
            List.of(new ArmorMaterial.Layer(Powerborne.id("thor"))),
            3.0F,
            0.1F));

    public static final Item MJOLNIR = register("mjolnir", new MjolnirItem(new Item.Settings()
            .maxCount(1)
            .fireproof()
            .rarity(Rarity.EPIC)
            .component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true))
            .component(DataComponentTypes.ATTRIBUTE_MODIFIERS, mjolnirAttributes())));

    public static final Item THOR_SUIT = register("thor_suit", new ArmorItem(THOR_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Settings()
            .maxCount(1)
            .fireproof()
            .rarity(Rarity.EPIC)));

    public static final Item URU_INGOT = register("uru_ingot", new Item(new Item.Settings().fireproof().rarity(Rarity.RARE)));
    public static final Item RAW_URU = register("raw_uru", new Item(new Item.Settings().fireproof().rarity(Rarity.RARE)));

    public static final Item URU_BLOCK = register("uru_block", new BlockItem(PowerborneBlocks.URU_BLOCK, new Item.Settings().fireproof().rarity(Rarity.RARE)));
    public static final Item RAW_URU_BLOCK = register("raw_uru_block", new BlockItem(PowerborneBlocks.RAW_URU_BLOCK, new Item.Settings().fireproof().rarity(Rarity.RARE)));
    public static final Item URU_ORE = register("uru_ore", new BlockItem(PowerborneBlocks.URU_ORE, new Item.Settings().fireproof().rarity(Rarity.RARE)));

    private PowerborneItems() {
    }

    public static void initialize() {
    }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Powerborne.id(name), item);
    }

    private static AttributeModifiersComponent mjolnirAttributes() {
        return AttributeModifiersComponent.builder()
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, ThorConstants.MJOLNIR_ATTACK_DAMAGE, Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, ThorConstants.MJOLNIR_ATTACK_SPEED, Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
                .build();
    }
}
