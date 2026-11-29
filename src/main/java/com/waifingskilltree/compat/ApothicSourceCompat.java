package com.waifingskilltree.compat;

import com.waifingskilltree.client.ClientTrees;
import com.waifingskilltree.data.SkillNode;
import com.waifingskilltree.data.SkillTree;
import com.waifingskilltree.logic.SkillManager;
import dev.shadowsoffire.attributeslib.client.ModifierSource;
import dev.shadowsoffire.attributeslib.client.ModifierSourceType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Apothic Attributes (optional, client only): in its attribute screen every modifier shows the icon of where it comes from.
 * Skill tree modifiers get the tree's nether star instead of the "?" icon.
 * Only loaded when the mod "attributeslib" is present (see WaifingSkilltreeClient).
 */
public final class ApothicSourceCompat {
    private ApothicSourceCompat() {}

    public static void register() {
        ModifierSourceType.register(new ModifierSourceType<ItemStack>() {
            @Override
            public void extract(LivingEntity entity, BiConsumer<AttributeModifier, ModifierSource<?>> out) {
                if (entity != Minecraft.getInstance().player) return;   // the client only knows its own skill tree
                ModifierSource<?> star = null;
                for (Attribute a : ForgeRegistries.ATTRIBUTES.getValues()) {
                    AttributeInstance inst = entity.getAttribute(a);
                    if (inst == null) continue;
                    for (AttributeModifier m : inst.getModifiers()) {
                        if (!m.getId().equals(SkillManager.modifierId(a, m.getOperation()))) continue;   // one per attribute and operation
                        if (star == null) star = new ModifierSource.ItemModifierSource(new ItemStack(Items.NETHER_STAR));
                        out.accept(m, star);
                    }
                }
            }

            @Override
            public int getPriority() {
                return 50;   // after equipment (0), before potion effects (100)
            }
        });
    }
}
