/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.electronwill.nightconfig.core.CommentedConfig
 *  com.electronwill.nightconfig.core.Config
 *  com.electronwill.nightconfig.core.ConfigFormat
 *  com.electronwill.nightconfig.core.ConfigSpec$CorrectionAction
 *  com.electronwill.nightconfig.core.ConfigSpec$CorrectionListener
 *  com.electronwill.nightconfig.core.EnumGetMethod
 *  com.electronwill.nightconfig.core.InMemoryFormat
 *  com.electronwill.nightconfig.core.UnmodifiableConfig
 *  com.electronwill.nightconfig.core.file.FileConfig
 *  com.google.common.base.Joiner
 *  com.google.common.base.Preconditions
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Lists
 *  com.google.common.collect.ObjectArrays
 *  org.apache.commons.lang3.tuple.Pair
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package com.illusivesoulworks.spectrelib.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.ConfigSpec;
import com.electronwill.nightconfig.core.EnumGetMethod;
import com.electronwill.nightconfig.core.InMemoryFormat;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.FileConfig;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.ObjectArrays;
import com.illusivesoulworks.spectrelib.SpectreConstants;
import com.illusivesoulworks.spectrelib.config.SpectreConfigLoader;
import com.illusivesoulworks.spectrelib.config.SpectreConfigTracker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpectreConfigSpec {
    private final Map<List<String>, String> levelComments;
    private final Map<List<String>, String> levelLocalizationKeys;
    private final UnmodifiableConfig values;
    private final UnmodifiableConfig spec;
    private Config config;
    private boolean isCorrecting = false;
    private static final Joiner LINE_JOINER = Joiner.on((String)"\n");
    private static final Joiner DOT_JOINER = Joiner.on((String)".");
    private static final Splitter DOT_SPLITTER = Splitter.on((String)".");

    private static List<String> split(String path) {
        return Lists.newArrayList((Iterable)DOT_SPLITTER.split((CharSequence)path));
    }

    private SpectreConfigSpec(UnmodifiableConfig spec, UnmodifiableConfig values, Map<List<String>, String> levelComments, Map<List<String>, String> levelLocalizationKeys) {
        this.spec = spec;
        this.values = values;
        this.levelComments = levelComments;
        this.levelLocalizationKeys = levelLocalizationKeys;
    }

    public String getLevelComment(List<String> path) {
        return this.levelComments.get(path);
    }

    public String getLevelLocalizationKey(List<String> path) {
        return this.levelLocalizationKeys.get(path);
    }

    public UnmodifiableConfig getValues() {
        return this.values;
    }

    public UnmodifiableConfig getSpec() {
        return this.spec;
    }

    public void setConfigData(CommentedConfig configData, boolean create) {
        boolean shouldLog;
        this.config = configData;
        boolean bl = shouldLog = !create;
        if (configData != null && !this.isCorrect(configData)) {
            String configName;
            String string = configName = configData instanceof FileConfig ? ((FileConfig)configData).getNioPath().toString() : configData.toString();
            if (shouldLog) {
                SpectreConstants.LOG.warn(SpectreConfigLoader.CONFIG, "Configuration file {} is not correct. Correcting", (Object)configName);
            }
            this.correct(configData, shouldLog);
            if (configData instanceof FileConfig) {
                ((FileConfig)configData).save();
            }
        }
        this.afterReload();
    }

    public boolean isCorrecting() {
        return this.isCorrecting;
    }

    public boolean isLoaded() {
        return this.config != null;
    }

    public void save() {
        Preconditions.checkNotNull((Object)this.config, (Object)"Cannot save config value without assigned Config object present");
        if (this.config instanceof FileConfig) {
            ((FileConfig)this.config).save();
        }
    }

    public void afterReload() {
        this.resetCaches(this.getValues().valueMap().values());
    }

    private void resetCaches(Iterable<Object> configValues) {
        configValues.forEach(value -> {
            if (value instanceof ConfigValue) {
                ConfigValue configValue = (ConfigValue)value;
                configValue.clearCache();
            } else if (value instanceof Config) {
                Config innerConfig = (Config)value;
                this.resetCaches(innerConfig.valueMap().values());
            }
        });
    }

    public synchronized boolean isCorrect(CommentedConfig config) {
        LinkedList<String> parentPath = new LinkedList<String>();
        return this.correct(this.spec, config, null, parentPath, Collections.unmodifiableList(parentPath), (a, b, c, d) -> {}, null, true) == 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public synchronized void correct(CommentedConfig config, boolean shouldLog) {
        LinkedList<String> parentPath = new LinkedList<String>();
        try {
            this.isCorrecting = true;
            Map<String, Object> defaultMap = null;
            if (config instanceof FileConfig) {
                FileConfig fileConfig = (FileConfig)config;
                defaultMap = SpectreConfigTracker.INSTANCE.getDefaultConfigs().get(fileConfig.getNioPath().getFileName().toString().intern());
            }
            this.correct(this.spec, config, defaultMap, parentPath, Collections.unmodifiableList(parentPath), (action, path, incorrectValue, correctedValue) -> {
                if (shouldLog) {
                    SpectreConstants.LOG.warn(SpectreConfigLoader.CONFIG, "Incorrect key {} was corrected from {} to its default, {}. {}", new Object[]{DOT_JOINER.join((Iterable)path), incorrectValue, correctedValue, incorrectValue == correctedValue ? "This seems to be an error." : ""});
                }
            }, (action, path, incorrectValue, correctedValue) -> {
                if (shouldLog) {
                    SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "The comment on key {} does not match the spec. This may create a backup.", (Object)DOT_JOINER.join((Iterable)path));
                }
            }, false);
        }
        finally {
            this.isCorrecting = false;
        }
    }

    private int correct(UnmodifiableConfig spec, CommentedConfig config, @Nullable Map<String, Object> defaultValues, LinkedList<String> parentPath, List<String> parentPathUnmodifiable, ConfigSpec.CorrectionListener listener, ConfigSpec.CorrectionListener commentListener, boolean dryRun) {
        int count = 0;
        Map<String, Object> specMap = spec.valueMap();
        Map<String, Object> configMap = config.valueMap();
        for (Map.Entry<String, Object> specEntry : specMap.entrySet()) {
            String key = specEntry.getKey();
            Object specValue = specEntry.getValue();
            Object configValue = configMap.get(key);
            ConfigSpec.CorrectionAction action = configValue == null ? ConfigSpec.CorrectionAction.ADD : ConfigSpec.CorrectionAction.REPLACE;
            parentPath.addLast(key);
            if (specValue instanceof Config) {
                Map<String, Object> map = null;
                if (defaultValues != null && defaultValues.get(key) instanceof Config defaultConfig) {
                    map = defaultConfig.valueMap();
                }
                if (configValue instanceof CommentedConfig commentedConfigVal) {
                    if ((count += this.correct((UnmodifiableConfig) specValue, commentedConfigVal, map, parentPath, parentPathUnmodifiable, listener, commentListener, dryRun)) > 0 && dryRun) {
                        return count;
                    }
                } else {
                    if (dryRun) {
                        return 1;
                    }
                    Object newValue = config.createSubConfig();
                    configMap.put(key, newValue);
                    listener.onCorrect(action, parentPathUnmodifiable, configValue, newValue);
                    ++count;
                    count += this.correct((UnmodifiableConfig) specValue, (CommentedConfig) newValue, map, parentPath, parentPathUnmodifiable, listener, commentListener, dryRun);
                }
                String newComment = this.levelComments.get(parentPath);
                String oldComment = config.getComment(key);
                if (!this.stringsMatchIgnoringNewlines(oldComment, newComment)) {
                    if (commentListener != null) {
                        commentListener.onCorrect(action, parentPathUnmodifiable, oldComment, newComment);
                    }
                    if (dryRun) {
                        return 1;
                    }
                    config.setComment(key, newComment);
                }
            } else {
                ValueSpec valueSpec = (ValueSpec) specValue;
                if (!valueSpec.test(configValue)) {
                    if (dryRun) {
                        return 1;
                    }
                    Object newValue;
                    if (defaultValues != null && defaultValues.containsKey(key)) {
                        newValue = defaultValues.get(key);
                        if (!valueSpec.test(newValue)) {
                            newValue = valueSpec.correct(configValue);
                        }
                    } else {
                        newValue = valueSpec.correct(configValue);
                    }
                    configMap.put(key, newValue);
                    listener.onCorrect(action, parentPathUnmodifiable, configValue, newValue);
                    ++count;
                }
                String oldComment = config.getComment(key);
                if (!this.stringsMatchIgnoringNewlines(oldComment, valueSpec.getComment())) {
                    if (commentListener != null) {
                        commentListener.onCorrect(action, parentPathUnmodifiable, oldComment, valueSpec.getComment());
                    }
                    if (dryRun) {
                        return 1;
                    }
                    config.setComment(key, valueSpec.getComment());
                }
            }
            parentPath.removeLast();
        }
        Iterator<Map.Entry<String, Object>> ittr = configMap.entrySet().iterator();
        while (ittr.hasNext()) {
            Map.Entry<String, Object> entry = ittr.next();
            if (specMap.containsKey(entry.getKey())) continue;
            if (dryRun) {
                return 1;
            }
            ittr.remove();
            parentPath.addLast(entry.getKey());
            listener.onCorrect(ConfigSpec.CorrectionAction.REMOVE, parentPathUnmodifiable, entry.getValue(), null);
            parentPath.removeLast();
            ++count;
        }
        return count;
    }

    private boolean stringsMatchIgnoringNewlines(@Nullable Object obj1, @Nullable Object obj2) {
        if (obj1 instanceof String) {
            String string1 = (String)obj1;
            if (obj2 instanceof String) {
                String string2 = (String)obj2;
                if (string1.length() > 0 && string2.length() > 0) {
                    return string1.replaceAll("\r\n", "\n").equals(string2.replaceAll("\r\n", "\n"));
                }
            }
        }
        return Objects.equals(obj1, obj2);
    }

    public static class ValueSpec {
        private final String comment;
        private final String langKey;
        private final Range<?> range;
        private final boolean worldRestart;
        private final Class<?> clazz;
        private final Supplier<?> supplier;
        private final Predicate<Object> validator;
        private Object _default = null;

        private ValueSpec(Supplier<?> supplier, Predicate<Object> validator, BuilderContext context) {
            Objects.requireNonNull(supplier, "Default supplier can not be null");
            Objects.requireNonNull(validator, "Validator can not be null");
            this.comment = context.hasComment() ? context.buildComment() : null;
            this.langKey = context.getTranslationKey();
            this.range = context.getRange();
            this.worldRestart = context.needsWorldRestart();
            this.clazz = context.getClazz();
            this.supplier = supplier;
            this.validator = validator;
        }

        public String getComment() {
            return this.comment;
        }

        public String getLocalizationKey() {
            return this.langKey;
        }

        public <V extends Comparable<? super V>> Range<V> getRange() {
            return (Range<V>) this.range;
        }

        public boolean needsWorldRestart() {
            return this.worldRestart;
        }

        public Class<?> getClazz() {
            return this.clazz;
        }

        public boolean test(Object value) {
            return this.validator.test(value);
        }

        public Object correct(Object value) {
            return this.range == null ? this.getDefault() : this.range.correct(value, this.getDefault());
        }

        public Object getDefault() {
            if (this._default == null) {
                this._default = this.supplier.get();
            }
            return this._default;
        }
    }

    public static class ConfigValue<T>
    implements Supplier<T> {
        private final Builder parent;
        private final List<String> path;
        private final Supplier<T> defaultSupplier;
        private T cachedValue = null;
        private SpectreConfigSpec spec;

        ConfigValue(Builder parent, List<String> path, Supplier<T> defaultSupplier) {
            this.parent = parent;
            this.path = path;
            this.defaultSupplier = defaultSupplier;
            this.parent.values.add(this);
        }

        public List<String> getPath() {
            return Lists.newArrayList(this.path);
        }

        @Override
        public T get() {
            Preconditions.checkNotNull((Object)this.spec, (Object)"Cannot get config value before spec is built");
            Preconditions.checkState((this.spec.config != null ? 1 : 0) != 0, (Object)"Cannot get config value before config is loaded");
            if (this.cachedValue == null) {
                this.cachedValue = this.getRaw(this.spec.config, this.path, this.defaultSupplier);
            }
            return this.cachedValue;
        }

        protected T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            return (T)config.getOrElse(path, defaultSupplier);
        }

        public T getDefault() {
            return this.defaultSupplier.get();
        }

        public Builder next() {
            return this.parent;
        }

        public void save() {
            Preconditions.checkNotNull((Object)this.spec, (Object)"Cannot save config value before spec is built");
            Preconditions.checkNotNull((Object)this.spec.config, (Object)"Cannot save config value without assigned Config object present");
            this.spec.save();
        }

        public void set(T value) {
            Preconditions.checkNotNull((Object)this.spec, (Object)"Cannot set config value before spec is built");
            Preconditions.checkNotNull((Object)this.spec.config, (Object)"Cannot set config value without assigned Config object present");
            this.spec.config.set(this.path, value);
            this.cachedValue = value;
        }

        public void clearCache() {
            this.cachedValue = null;
        }
    }

    public static class EnumValue<T extends Enum<T>>
    extends ConfigValue<T> {
        private final EnumGetMethod converter;
        private final Class<T> clazz;

        EnumValue(Builder parent, List<String> path, Supplier<T> defaultSupplier, EnumGetMethod converter, Class<T> clazz) {
            super(parent, path, defaultSupplier);
            this.converter = converter;
            this.clazz = clazz;
        }

        public Class<T> getEnumClass() {
            return this.clazz;
        }

        @Override
        protected T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            return (T)config.getEnumOrElse(path, this.clazz, this.converter, defaultSupplier);
        }
    }

    public static class DoubleValue
    extends ConfigValue<Double> {
        DoubleValue(Builder parent, List<String> path, Supplier<Double> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        @Override
        protected Double getRaw(Config config, List<String> path, Supplier<Double> defaultSupplier) {
            Number num = (Number)config.get(path);
            return num == null ? defaultSupplier.get().doubleValue() : num.doubleValue();
        }
    }

    public static class LongValue
    extends ConfigValue<Long> {
        LongValue(Builder parent, List<String> path, Supplier<Long> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        @Override
        protected Long getRaw(Config config, List<String> path, Supplier<Long> defaultSupplier) {
            return config.getLongOrElse(path, defaultSupplier::get);
        }
    }

    public static class IntValue
    extends ConfigValue<Integer> {
        IntValue(Builder parent, List<String> path, Supplier<Integer> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }

        @Override
        protected Integer getRaw(Config config, List<String> path, Supplier<Integer> defaultSupplier) {
            return config.getIntOrElse(path, defaultSupplier::get);
        }
    }

    public static class BooleanValue
    extends ConfigValue<Boolean> {
        BooleanValue(Builder parent, List<String> path, Supplier<Boolean> defaultSupplier) {
            super(parent, path, defaultSupplier);
        }
    }

    public static class TransformableValue<T, I>
    extends ConfigValue<T> {
        private final Function<T, I> transformer;
        private I transformedValue = null;

        TransformableValue(Builder parent, List<String> path, Supplier<T> defaultSupplier, Function<T, I> transformer) {
            super(parent, path, defaultSupplier);
            this.transformer = transformer;
        }

        public I getTransformed() {
            T val = this.get();
            if (this.transformedValue == null) {
                this.transformedValue = this.transformer.apply(val);
            }
            return this.transformedValue;
        }

        @Override
        public void clearCache() {
            super.clearCache();
            this.transformedValue = null;
        }
    }

    private static class Range<V extends Comparable<? super V>>
    implements Predicate<Object> {
        private final Class<? extends V> clazz;
        private final V min;
        private final V max;

        private Range(Class<V> clazz, V min, V max) {
            this.clazz = clazz;
            this.min = min;
            this.max = max;
        }

        public Class<? extends V> getClazz() {
            return this.clazz;
        }

        public V getMin() {
            return this.min;
        }

        public V getMax() {
            return this.max;
        }

        private boolean isNumber(Object other) {
            return Number.class.isAssignableFrom(this.clazz) && other instanceof Number;
        }

        @Override
        public boolean test(Object t) {
            boolean result;
            if (this.isNumber(t)) {
                boolean result2;
                Number n = (Number)t;
                boolean bl = result2 = ((Number)this.min).doubleValue() <= n.doubleValue() && n.doubleValue() <= ((Number)this.max).doubleValue();
                if (!result2) {
                    SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "Range value {} is not within its bounds {}-{}", new Object[]{n.doubleValue(), ((Number)this.min).doubleValue(), ((Number)this.max).doubleValue()});
                }
                return result2;
            }
            if (!this.clazz.isInstance(t)) {
                return false;
            }
            Comparable c = (Comparable)this.clazz.cast(t);
            boolean bl = result = c.compareTo(this.min) >= 0 && c.compareTo(this.max) <= 0;
            if (!result) {
                SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "Range value {} is not within its bounds {}-{}", new Object[]{c, this.min, this.max});
            }
            return result;
        }

        public Object correct(Object value, Object def) {
            if (this.isNumber(value)) {
                Number n = (Number)value;
                return n.doubleValue() < ((Number)this.min).doubleValue() ? this.min : (n.doubleValue() > ((Number)this.max).doubleValue() ? this.max : value);
            }
            if (!this.clazz.isInstance(value)) {
                return def;
            }
            Comparable c = (Comparable)this.clazz.cast(value);
            return c.compareTo(this.min) < 0 ? this.min : (c.compareTo(this.max) > 0 ? this.max : value);
        }

        public String toString() {
            if (this.clazz == Integer.class) {
                if (this.max.equals(Integer.MAX_VALUE)) {
                    return "> " + String.valueOf(this.min);
                }
                if (this.min.equals(Integer.MIN_VALUE)) {
                    return "< " + String.valueOf(this.max);
                }
            }
            return String.valueOf(this.min) + " ~ " + String.valueOf(this.max);
        }
    }

    private static class BuilderContext {
        @NotNull
        private String[] comment = new String[0];
        private String langKey;
        private Range<?> range;
        private boolean worldRestart = false;
        private boolean clientRestart = false;
        private Class<?> clazz;

        private BuilderContext() {
        }

        public void setComment(String ... value) {
            this.validate(value == null, "Passed in null value for comment");
            this.comment = value;
        }

        public boolean hasComment() {
            return this.comment.length > 0;
        }

        public String[] getComment() {
            return this.comment;
        }

        public String buildComment() {
            return LINE_JOINER.join((Object[])this.comment);
        }

        public void setTranslationKey(String value) {
            this.langKey = value;
        }

        public String getTranslationKey() {
            return this.langKey;
        }

        public <V extends Comparable<? super V>> void setRange(Range<V> value) {
            this.range = value;
            this.setClazz(value.getClazz());
        }

        public <V extends Comparable<? super V>> Range<V> getRange() {
            return (Range<V>) this.range;
        }

        public void worldRestart() {
            this.worldRestart = true;
        }

        public boolean needsWorldRestart() {
            return this.worldRestart;
        }

        public void clientRestart() {
            this.clientRestart = true;
        }

        public boolean needsClientRestart() {
            return this.clientRestart;
        }

        public void setClazz(Class<?> clazz) {
            this.clazz = clazz;
        }

        public Class<?> getClazz() {
            return this.clazz;
        }

        public void ensureEmpty() {
            this.validate(this.hasComment(), "Non-empty comment when empty expected");
            this.validate(this.langKey, "Non-null translation key when null expected");
            this.validate(this.range, "Non-null range when null expected");
            this.validate(this.worldRestart, "Dangling world restart value set to true");
            this.validate(this.clientRestart, "Dangling client restart value set to true");
        }

        private void validate(Object value, String message) {
            if (value != null) {
                throw new IllegalStateException(message);
            }
        }

        private void validate(boolean value, String message) {
            if (value) {
                throw new IllegalStateException(message);
            }
        }
    }

    public static class Builder {
        private final Config storage = Config.of(LinkedHashMap::new, (ConfigFormat)InMemoryFormat.withUniversalSupport());
        private final Map<List<String>, String> levelComments = new HashMap<List<String>, String>();
        private final Map<List<String>, String> levelTranslationKeys = new HashMap<List<String>, String>();
        private final List<String> currentPath = new ArrayList<String>();
        private final List<ConfigValue<?>> values = new ArrayList();
        private BuilderContext context = new BuilderContext();
        private boolean hasInvalidComment = false;

        public <T> ConfigValue<T> define(String path, T defaultValue) {
            return this.define(SpectreConfigSpec.split(path), defaultValue);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue) {
            return this.define(path, defaultValue, (Object o) -> o != null && defaultValue.getClass().isAssignableFrom(o.getClass()));
        }

        public <T> ConfigValue<T> define(String path, T defaultValue, Predicate<Object> validator) {
            return this.define(SpectreConfigSpec.split(path), defaultValue, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue, Predicate<Object> validator) {
            Objects.requireNonNull(defaultValue, "Default value can not be null");
            return this.define(path, () -> defaultValue, validator);
        }

        public <T> ConfigValue<T> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return this.define(SpectreConfigSpec.split(path), defaultSupplier, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return this.define(path, defaultSupplier, validator, Object.class);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Class<?> clazz) {
            this.context.setClazz(clazz);
            return this.define(path, new ValueSpec(defaultSupplier, validator, this.context), defaultSupplier);
        }

        public <T> ConfigValue<T> define(List<String> path, ValueSpec value, Supplier<T> defaultSupplier) {
            if (!this.currentPath.isEmpty()) {
                ArrayList<String> tmp = new ArrayList<String>(this.currentPath.size() + path.size());
                tmp.addAll(this.currentPath);
                tmp.addAll(path);
                path = tmp;
            }
            this.storage.set(path, (Object)value);
            this.checkComment(path);
            this.context = new BuilderContext();
            return new ConfigValue<T>(this, path, defaultSupplier);
        }

        public <T, I> TransformableValue<T, I> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator, Function<T, I> transformer) {
            return this.define(SpectreConfigSpec.split(path), defaultSupplier, validator, transformer);
        }

        public <T, I> TransformableValue<T, I> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Function<T, I> transformer) {
            return this.define(path, defaultSupplier, validator, Object.class, transformer);
        }

        public <T, I> TransformableValue<T, I> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Class<?> clazz, Function<T, I> transformer) {
            this.context.setClazz(clazz);
            return this.define(path, new ValueSpec(defaultSupplier, validator, this.context), defaultSupplier, transformer);
        }

        public <T, I> TransformableValue<T, I> define(List<String> path, ValueSpec value, Supplier<T> defaultSupplier, Function<T, I> transformer) {
            if (!this.currentPath.isEmpty()) {
                ArrayList<String> tmp = new ArrayList<String>(this.currentPath.size() + path.size());
                tmp.addAll(this.currentPath);
                tmp.addAll(path);
                path = tmp;
            }
            this.storage.set(path, (Object)value);
            this.checkComment(path);
            this.context = new BuilderContext();
            return new TransformableValue<T, I>(this, path, defaultSupplier, transformer);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, V defaultValue, V min, V max, Class<V> clazz) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultValue, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path, V defaultValue, V min, V max, Class<V> clazz) {
            return this.defineInRange(path, (Supplier<V>) () -> defaultValue, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultSupplier, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            Range<V> range = new Range<V>(clazz, min, max);
            this.context.setRange(range);
            this.context.setComment((String[])ObjectArrays.concat((Object[])this.context.getComment(), (Object)("Range: " + range.toString())));
            if (min.compareTo(max) > 0) {
                throw new IllegalArgumentException("Range min most be less then max.");
            }
            return this.define(path, (Supplier)defaultSupplier, (Predicate<Object>)range);
        }

        public <T> ConfigValue<T> defineInList(String path, T defaultValue, Collection<? extends T> acceptableValues) {
            return this.defineInList(SpectreConfigSpec.split(path), defaultValue, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(String path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
            return this.defineInList(SpectreConfigSpec.split(path), defaultSupplier, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, T defaultValue, Collection<? extends T> acceptableValues) {
            return this.defineInList(path, () -> defaultValue, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
            return this.define(path, defaultSupplier, acceptableValues::contains);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return this.defineList(SpectreConfigSpec.split(path), defaultValue, elementValidator);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return this.defineList(SpectreConfigSpec.split(path), defaultSupplier, elementValidator);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return this.defineList(path, () -> defaultValue, elementValidator);
        }

        public <T> ConfigValue<List<? extends T>> defineList(final List<String> path, Supplier<List<? extends T>> defaultSupplier, final Predicate<Object> elementValidator) {
            this.context.setClazz(List.class);
            return this.define(path, new ValueSpec(defaultSupplier, x -> x instanceof List && ((List)x).stream().allMatch(elementValidator), this.context){

                @Override
                public Object correct(Object value) {
                    if (!(value instanceof List) || ((List)value).isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It is null, not a list, or an empty list. Modders, consider defineListAllowEmpty?", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    ArrayList list = Lists.newArrayList((Iterable)((List)value));
                    list.removeIf(elementValidator.negate());
                    if (list.isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It failed validation.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    return list;
                }
            }, defaultSupplier);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(final List<String> path, Supplier<List<? extends T>> defaultSupplier, final Predicate<Object> elementValidator) {
            this.context.setClazz(List.class);
            return this.define(path, new ValueSpec(defaultSupplier, x -> x instanceof List && ((List)x).stream().allMatch(elementValidator), this.context){

                @Override
                public Object correct(Object value) {
                    if (!(value instanceof List)) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction, as it is null or not a list.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    ArrayList list = Lists.newArrayList((Iterable)((List)value));
                    list.removeIf(elementValidator.negate());
                    if (list.isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It failed validation.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    return list;
                }
            }, defaultSupplier);
        }

        public <T, I> TransformableValue<List<? extends T>, I> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator, Function<List<? extends T>, I> transformer) {
            return this.defineList(SpectreConfigSpec.split(path), defaultValue, elementValidator, transformer);
        }

        public <T, I> TransformableValue<List<? extends T>, I> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator, Function<List<? extends T>, I> transformer) {
            return this.defineList(SpectreConfigSpec.split(path), defaultSupplier, elementValidator, transformer);
        }

        public <T, I> TransformableValue<List<? extends T>, I> defineList(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator, Function<List<? extends T>, I> transformer) {
            return this.defineList(path, () -> defaultValue, elementValidator, transformer);
        }

        public <T, I> TransformableValue<List<? extends T>, I> defineList(final List<String> path, Supplier<List<? extends T>> defaultSupplier, final Predicate<Object> elementValidator, Function<List<? extends T>, I> transformer) {
            this.context.setClazz(List.class);
            return this.define(path, new ValueSpec(defaultSupplier, x -> x instanceof List && ((List)x).stream().allMatch(elementValidator), this.context){

                @Override
                public Object correct(Object value) {
                    if (!(value instanceof List) || ((List)value).isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It is null, not a list, or an empty list. Modders, consider defineListAllowEmpty?", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    ArrayList list = Lists.newArrayList((Iterable)((List)value));
                    list.removeIf(elementValidator.negate());
                    if (list.isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It failed validation.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    return list;
                }
            }, defaultSupplier, transformer);
        }

        public <T, I> TransformableValue<List<? extends T>, I> defineListAllowEmpty(final List<String> path, Supplier<List<? extends T>> defaultSupplier, final Predicate<Object> elementValidator, Function<List<? extends T>, I> transformer) {
            this.context.setClazz(List.class);
            return this.define(path, new ValueSpec(defaultSupplier, x -> x instanceof List && ((List)x).stream().allMatch(elementValidator), this.context){

                @Override
                public Object correct(Object value) {
                    if (!(value instanceof List)) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction, as it is null or not a list.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    ArrayList list = Lists.newArrayList((Iterable)((List)value));
                    list.removeIf(elementValidator.negate());
                    if (list.isEmpty()) {
                        SpectreConstants.LOG.debug(SpectreConfigLoader.CONFIG, "List on key {} is deemed to need correction. It failed validation.", path.get(path.size() - 1));
                        return this.getDefault();
                    }
                    return list;
                }
            }, defaultSupplier, transformer);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, EnumGetMethod converter) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, converter);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue) {
            return this.defineEnum(path, defaultValue, Arrays.asList(defaultValue.getDeclaringClass().getEnumConstants()));
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, EnumGetMethod converter) {
            return this.defineEnum(path, defaultValue, converter, Arrays.asList(defaultValue.getDeclaringClass().getEnumConstants()));
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, V ... acceptableValues) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, acceptableValues);
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, EnumGetMethod converter, V ... acceptableValues) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, converter, acceptableValues);
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, V ... acceptableValues) {
            return this.defineEnum(path, defaultValue, Arrays.asList(acceptableValues));
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, EnumGetMethod converter, V ... acceptableValues) {
            return this.defineEnum(path, defaultValue, converter, Arrays.asList(acceptableValues));
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Collection<V> acceptableValues) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, acceptableValues);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, EnumGetMethod converter, Collection<V> acceptableValues) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, converter, acceptableValues);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, Collection<V> acceptableValues) {
            return this.defineEnum(path, defaultValue, EnumGetMethod.NAME_IGNORECASE, acceptableValues);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, EnumGetMethod converter, Collection<V> acceptableValues) {
            return this.defineEnum(path, defaultValue, converter, (Object obj) -> {
                if (obj instanceof Enum) {
                    return acceptableValues.contains(obj);
                }
                if (obj == null) {
                    return false;
                }
                try {
                    return acceptableValues.contains(converter.get(obj, defaultValue.getDeclaringClass()));
                }
                catch (ClassCastException | IllegalArgumentException e) {
                    return false;
                }
            });
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Predicate<Object> validator) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, validator);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, EnumGetMethod converter, Predicate<Object> validator) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultValue, converter, validator);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, Predicate<Object> validator) {
            return this.defineEnum(path, () -> defaultValue, validator, defaultValue.getDeclaringClass());
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, EnumGetMethod converter, Predicate<Object> validator) {
            return this.defineEnum(path, () -> defaultValue, converter, validator, defaultValue.getDeclaringClass());
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultSupplier, validator, clazz);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, Supplier<V> defaultSupplier, EnumGetMethod converter, Predicate<Object> validator, Class<V> clazz) {
            return this.defineEnum(SpectreConfigSpec.split(path), defaultSupplier, converter, validator, clazz);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
            return this.defineEnum(path, defaultSupplier, EnumGetMethod.NAME_IGNORECASE, validator, clazz);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, Supplier<V> defaultSupplier, EnumGetMethod converter, Predicate<Object> validator, Class<V> clazz) {
            this.context.setClazz(clazz);
            Enum[] allowedValues = (Enum[])clazz.getEnumConstants();
            this.context.setComment((String[])ObjectArrays.concat((Object[])this.context.getComment(), (Object)("Allowed Values: " + Arrays.stream(allowedValues).filter(validator).map(Enum::name).collect(Collectors.joining(", ")))));
            return new EnumValue<V>(this, this.define(path, new ValueSpec(defaultSupplier, validator, this.context), defaultSupplier).getPath(), defaultSupplier, converter, clazz);
        }

        public BooleanValue define(String path, boolean defaultValue) {
            return this.define(SpectreConfigSpec.split(path), defaultValue);
        }

        public BooleanValue define(List<String> path, boolean defaultValue) {
            return this.define(path, () -> defaultValue);
        }

        public BooleanValue define(String path, Supplier<Boolean> defaultSupplier) {
            return this.define(SpectreConfigSpec.split(path), defaultSupplier);
        }

        public BooleanValue define(List<String> path, Supplier<Boolean> defaultSupplier) {
            return new BooleanValue(this, this.define(path, defaultSupplier, (Object o) -> {
                if (o instanceof String) {
                    return ((String)o).equalsIgnoreCase("true") || ((String)o).equalsIgnoreCase("false");
                }
                return o instanceof Boolean;
            }, Boolean.class).getPath(), defaultSupplier);
        }

        public DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultValue, min, max);
        }

        public DoubleValue defineInRange(List<String> path, double defaultValue, double min, double max) {
            return this.defineInRange(path, () -> defaultValue, min, max);
        }

        public DoubleValue defineInRange(String path, Supplier<Double> defaultSupplier, double min, double max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultSupplier, min, max);
        }

        public DoubleValue defineInRange(List<String> path, Supplier<Double> defaultSupplier, double min, double max) {
            return new DoubleValue(this, this.defineInRange(path, defaultSupplier, Double.valueOf(min), Double.valueOf(max), Double.class).getPath(), defaultSupplier);
        }

        public IntValue defineInRange(String path, int defaultValue, int min, int max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultValue, min, max);
        }

        public IntValue defineInRange(List<String> path, int defaultValue, int min, int max) {
            return this.defineInRange(path, () -> defaultValue, min, max);
        }

        public IntValue defineInRange(String path, Supplier<Integer> defaultSupplier, int min, int max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultSupplier, min, max);
        }

        public IntValue defineInRange(List<String> path, Supplier<Integer> defaultSupplier, int min, int max) {
            return new IntValue(this, this.defineInRange(path, defaultSupplier, Integer.valueOf(min), Integer.valueOf(max), Integer.class).getPath(), defaultSupplier);
        }

        public LongValue defineInRange(String path, long defaultValue, long min, long max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultValue, min, max);
        }

        public LongValue defineInRange(List<String> path, long defaultValue, long min, long max) {
            return this.defineInRange(path, () -> defaultValue, min, max);
        }

        public LongValue defineInRange(String path, Supplier<Long> defaultSupplier, long min, long max) {
            return this.defineInRange(SpectreConfigSpec.split(path), defaultSupplier, min, max);
        }

        public LongValue defineInRange(List<String> path, Supplier<Long> defaultSupplier, long min, long max) {
            return new LongValue(this, this.defineInRange(path, defaultSupplier, Long.valueOf(min), Long.valueOf(max), Long.class).getPath(), defaultSupplier);
        }

        public Builder comment(String comment) {
            boolean bl = this.hasInvalidComment = comment == null || comment.isEmpty();
            if (this.hasInvalidComment) {
                comment = "No comment";
            }
            this.context.setComment(comment);
            return this;
        }

        public Builder comment(String ... comment) {
            boolean bl = this.hasInvalidComment = comment == null || comment.length < 1 || comment.length == 1 && comment[0].isEmpty();
            if (this.hasInvalidComment) {
                comment = new String[]{"No comment"};
            }
            this.context.setComment(comment);
            return this;
        }

        public Builder translation(String translationKey) {
            this.context.setTranslationKey(translationKey);
            return this;
        }

        public Builder worldRestart() {
            this.context.worldRestart();
            return this;
        }

        public Builder clientRestart() {
            this.context.clientRestart();
            return this;
        }

        public Builder push(String path) {
            return this.push(SpectreConfigSpec.split(path));
        }

        public Builder push(List<String> path) {
            this.currentPath.addAll(path);
            this.checkComment(this.currentPath);
            if (this.context.hasComment()) {
                this.levelComments.put(new ArrayList<String>(this.currentPath), this.context.buildComment());
                this.context.setComment(new String[0]);
            }
            if (this.context.getTranslationKey() != null) {
                this.levelTranslationKeys.put(new ArrayList<String>(this.currentPath), this.context.getTranslationKey());
                this.context.setTranslationKey(null);
            }
            this.context.ensureEmpty();
            return this;
        }

        public Builder pop() {
            return this.pop(1);
        }

        public Builder pop(int count) {
            if (count > this.currentPath.size()) {
                throw new IllegalArgumentException("Attempted to pop " + count + " elements when we only had: " + String.valueOf(this.currentPath));
            }
            for (int x = 0; x < count; ++x) {
                this.currentPath.remove(this.currentPath.size() - 1);
            }
            return this;
        }

        public <T> Pair<T, SpectreConfigSpec> configure(Function<Builder, T> consumer) {
            T o = consumer.apply(this);
            return Pair.of(o, this.build());
        }

        public SpectreConfigSpec build() {
            this.context.ensureEmpty();
            Config valueCfg = Config.of((Supplier)Config.getDefaultMapCreator((boolean)true, (boolean)true), (ConfigFormat)InMemoryFormat.withSupport(ConfigValue.class::isAssignableFrom));
            this.values.forEach(v -> valueCfg.set(v.getPath(), v));
            SpectreConfigSpec ret = new SpectreConfigSpec((UnmodifiableConfig)this.storage, (UnmodifiableConfig)valueCfg, this.levelComments, this.levelTranslationKeys);
            this.values.forEach(v -> {
                v.spec = ret;
            });
            return ret;
        }

        private void checkComment(List<String> path) {
            if (this.hasInvalidComment) {
                this.hasInvalidComment = false;
                SpectreConstants.LOG.error(SpectreConfigLoader.CONFIG, "Null comment for config option {}, this is invalid and may be disallowed in the future.", (Object)DOT_JOINER.join(path));
            }
        }

        public static interface BuilderConsumer {
            public void accept(Builder var1);
        }
    }
}

