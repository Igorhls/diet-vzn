/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 */
package com.illusivesoulworks.diet.api.type;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public interface IDietAttribute {
    public Holder<Attribute> getAttribute();

    public AttributeModifier.Operation getOperation();

    public double getBaseAmount();

    public double getIncrement();
}

