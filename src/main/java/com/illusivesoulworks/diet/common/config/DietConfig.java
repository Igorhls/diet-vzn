package com.illusivesoulworks.diet.common.config;

import com.illusivesoulworks.diet.platform.Services;
import com.illusivesoulworks.spectrelib.config.SpectreConfigSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.apache.commons.lang3.tuple.Pair;

public class DietConfig {
    public static final SpectreConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;
    public static final SpectreConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    static {
        Pair<Client, SpectreConfigSpec> clientPair = new SpectreConfigSpec.Builder().configure(Client::new);
        CLIENT_SPEC = clientPair.getRight();
        CLIENT = clientPair.getLeft();
        Pair<Server, SpectreConfigSpec> generalPair = new SpectreConfigSpec.Builder().configure(Server::new);
        SERVER_SPEC = generalPair.getRight();
        SERVER = generalPair.getLeft();
    }

    public static class Client {
        public final SpectreConfigSpec.IntValue buttonX;
        public final SpectreConfigSpec.IntValue buttonY;
        public final SpectreConfigSpec.ConfigValue<String> textColor;
        public final SpectreConfigSpec.BooleanValue addButton;

        public Client(SpectreConfigSpec.Builder builder) {
            this.addButton = builder.translation("gui.diet.config.addButton").define("addButton", true);
            this.buttonX = builder.translation("gui.diet.config.buttonX").defineInRange("buttonX", 126, -10000, 10000);
            this.buttonY = builder.translation("gui.diet.config.buttonY").defineInRange("buttonY", -22, -10000, 10000);
            this.textColor = builder.translation("gui.diet.config.textColor").define("textColor", "4210752");
        }
    }

    public static class Server {
        public final SpectreConfigSpec.IntValue deathPenaltyMin;
        public final SpectreConfigSpec.IntValue deathPenaltyLoss;
        public final SpectreConfigSpec.IntValue gainPenaltyPerGroup;
        public final SpectreConfigSpec.IntValue decayPenaltyPerGroup;
        public final SpectreConfigSpec.EnumValue<DeathPenaltyMethod> deathPenaltyMethod;
        public final SpectreConfigSpec.ConfigValue<List<? extends String>> foodOverrides;
        public final SpectreConfigSpec.BooleanValue hideTooltipsUntilEaten;
        public final SpectreConfigSpec.BooleanValue generateGroupsForEmptyItems;
        private final Map<Item, Float> overrideMap = new HashMap<>();
        boolean initializedFoodOverrides = false;

        public Server(SpectreConfigSpec.Builder builder) {
            this.deathPenaltyMin = builder.defineInRange("deathPenaltyMin", 0, 0, 100);
            this.deathPenaltyLoss = builder.defineInRange("deathPenaltyLoss", 100, 0, 100);
            this.deathPenaltyMethod = builder.defineEnum("deathPenaltyMethod", DeathPenaltyMethod.AMOUNT);
            this.gainPenaltyPerGroup = builder.defineInRange("gainPenaltyPerGroup", 15, 0, 100);
            this.decayPenaltyPerGroup = builder.defineInRange("decayPenaltyPerGroup", 15, 0, 100);
            this.foodOverrides = builder.defineList("foodOverrides", new ArrayList<>(), s -> s instanceof String);
            this.generateGroupsForEmptyItems = builder.define("generateGroupsForEmptyItems", true);
            this.hideTooltipsUntilEaten = builder.define("hideTooltipsUntilEaten", false);
        }

        public Float getFoodOverride(Item item) {
            if (!this.initializedFoodOverrides) {
                this.overrideMap.clear();
                this.initializedFoodOverrides = true;
                for (String s : this.foodOverrides.get()) {
                    String[] split = s.split(";");
                    Services.REGISTRY.getItem(ResourceLocation.parse(split[0])).ifPresent(item1 -> this.overrideMap.put(item1, Float.parseFloat(split[1])));
                }
            }
            return this.overrideMap.get(item);
        }
    }

    public enum DeathPenaltyMethod {
        AMOUNT,
        PERCENT,
        RESET
    }
}
