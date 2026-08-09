/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.ArmorItem$Type
 *  org.apache.commons.lang3.tuple.Pair
 */
package com.illusivesoulworks.spectrelib.config;

import com.illusivesoulworks.spectrelib.config.SpectreConfigSpec;
import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import org.apache.commons.lang3.tuple.Pair;

public class SpectreTestConfig {
    public static final SpectreConfigSpec CLIENT_SPEC;
    public static final SpectreConfigSpec COMMON_SPEC;
    public static final SpectreConfigSpec SERVER_SPEC;
    public static final Test CLIENT_TEST;
    public static final Test COMMON_TEST;
    public static final Test SERVER_TEST;

    static {
        Pair<Test, SpectreConfigSpec> testSpecPair = new SpectreConfigSpec.Builder().configure(Test::new);
        CLIENT_SPEC = (SpectreConfigSpec)testSpecPair.getRight();
        CLIENT_TEST = (Test)testSpecPair.getLeft();
        testSpecPair = new SpectreConfigSpec.Builder().configure(Test::new);
        COMMON_SPEC = (SpectreConfigSpec)testSpecPair.getRight();
        COMMON_TEST = (Test)testSpecPair.getLeft();
        testSpecPair = new SpectreConfigSpec.Builder().configure(Test::new);
        SERVER_SPEC = (SpectreConfigSpec)testSpecPair.getRight();
        SERVER_TEST = (Test)testSpecPair.getLeft();
    }

    public static class Test {
        public final SpectreConfigSpec.IntValue intValue;
        public final SpectreConfigSpec.DoubleValue doubleValue;
        public final SpectreConfigSpec.LongValue longValue;
        public final SpectreConfigSpec.BooleanValue booleanValue;
        public final SpectreConfigSpec.BooleanValue booleanValue1;
        public final SpectreConfigSpec.BooleanValue booleanValue2;
        public final SpectreConfigSpec.EnumValue<ArmorItem.Type> enumValue1;
        public final SpectreConfigSpec.ConfigValue<String> stringValue1;
        public final SpectreConfigSpec.ConfigValue<List<? extends String>> stringList1;
        public final SpectreConfigSpec.ConfigValue<List<? extends String>> validatedList1;
        public final SpectreConfigSpec.EnumValue<ArmorItem.Type> enumValue;
        public final SpectreConfigSpec.ConfigValue<String> stringValue;
        public final SpectreConfigSpec.ConfigValue<List<? extends String>> stringList;
        public final SpectreConfigSpec.ConfigValue<List<? extends String>> validatedList;

        public Test(SpectreConfigSpec.Builder builder) {
            this.intValue = builder.comment("Integer Value Comment").translation("gui.intValue").defineInRange("intVal", 0, -10, 10);
            this.doubleValue = builder.comment("Double Value Comment").translation("gui.doubleValue").defineInRange("doubleVal", 0.0, -10.0, 10.0);
            this.booleanValue = builder.comment("B\nNew Line").define("booleanValue", false);
            this.booleanValue1 = builder.comment("Boolean Value Comment").define("booleanValue1", false);
            this.booleanValue2 = builder.comment("Boolean Value Comment").define("booleanValue2", false);
            this.longValue = builder.comment("Long Value Comment").defineInRange("longValue", 0L, -10L, 10L);
            this.stringValue1 = builder.comment("String Value Comment").define("stringValue1", "String Value");
            this.enumValue1 = builder.comment("Enum Value Comment").defineEnum("enumValue1", ArmorItem.Type.BODY);
            this.stringList1 = builder.comment("String List Comment").defineList("stringList1", Arrays.asList("first", "second", "third"), s -> s instanceof String);
            this.validatedList1 = builder.comment("Validated List Comment").defineList("listOfItems1", Arrays.asList("minecraft:diamond", "minecraft:emerald", "minecraft:stone"), s -> {
                String s1;
                return s instanceof String && ResourceLocation.tryParse((String)(s1 = (String)s)) != null && !s1.isBlank();
            });
            builder.push("nested");
            this.stringValue = builder.comment("String Value Comment").define("stringValue", "String Value");
            this.enumValue = builder.comment("Enum Value Comment").defineEnum("enumValue", ArmorItem.Type.BODY);
            builder.pop();
            builder.comment("Nested Comment").push("second nested");
            this.stringList = builder.comment("String List Comment").defineList("stringList", Arrays.asList("first", "second", "third"), s -> s instanceof String);
            this.validatedList = builder.comment("Validated List Comment").defineList("listOfItems", Arrays.asList("minecraft:diamond", "minecraft:emerald", "minecraft:stone"), s -> {
                String s1;
                return s instanceof String && ResourceLocation.tryParse((String)(s1 = (String)s)) != null;
            });
            builder.pop();
        }
    }
}

