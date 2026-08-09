/*
 * Decompiled with CFR 0.152.
 */
package com.illusivesoulworks.diet.common.util;

import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietResult;
import java.util.HashMap;
import java.util.Map;

public class DietResult
implements IDietResult {
    public static final IDietResult EMPTY = new DietResult();
    private final Map<IDietGroup, Float> groups;

    private DietResult() {
        this(new HashMap<IDietGroup, Float>());
    }

    public DietResult(Map<IDietGroup, Float> groups) {
        this.groups = groups;
    }

    @Override
    public Map<IDietGroup, Float> get() {
        return this.groups;
    }

    public float get(IDietGroup group) {
        return this.groups.getOrDefault(group, Float.valueOf(0.0f)).floatValue();
    }
}

