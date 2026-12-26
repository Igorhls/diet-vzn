/*
 * Copyright (C) 2021-2023 Illusive Soulworks
 *
 * Diet is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Diet is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Diet.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.diet.common.config;

import com.illusivesoulworks.diet.DietConstants;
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

  private static final String CONFIG_PREFIX = "gui." + DietConstants.MOD_ID + ".config.";

  static {
    final Pair<Client, SpectreConfigSpec> clientPair =
        new SpectreConfigSpec.Builder().configure(Client::new);
    CLIENT_SPEC = clientPair.getRight();
    CLIENT = clientPair.getLeft();
    final Pair<Server, SpectreConfigSpec> generalPair = new SpectreConfigSpec.Builder()
        .configure(Server::new);
    SERVER_SPEC = generalPair.getRight();
    SERVER = generalPair.getLeft();
  }

  public static class Client {

    public final SpectreConfigSpec.IntValue buttonX;
    public final SpectreConfigSpec.IntValue buttonY;
    public final SpectreConfigSpec.ConfigValue<String> textColor;
    public final SpectreConfigSpec.BooleanValue addButton;
    public final SpectreConfigSpec.BooleanValue showFoodTooltips;

    public Client(SpectreConfigSpec.Builder builder) {
      addButton =
          builder.comment("If enabled, a button to the Diet GUI appears in player inventories.")
              .translation(CONFIG_PREFIX + "addButton").define("addButton", true);

      buttonX = builder.comment("The x-position of the Diet GUI button in player inventories.")
          .translation(CONFIG_PREFIX + "buttonX").defineInRange("buttonX", 126, -10000, 10000);

      buttonY = builder.comment("The y-position of the Diet GUI button in player inventories.")
          .translation(CONFIG_PREFIX + "buttonY").defineInRange("buttonY", -22, -10000, 10000);

      textColor =
          builder.comment("The primary text color of the Diet GUI, as an integer or hexadecimal.")
              .translation(CONFIG_PREFIX + "textColor").define("textColor", "4210752");

      showFoodTooltips =
          builder.comment("If enabled, food tooltips show the diet groups that the food gives.")
              .translation(CONFIG_PREFIX + "showFoodTooltips").define("showFoodTooltips", true);
    }
  }

  public static class Server {

    public final SpectreConfigSpec.IntValue deathPenaltyMin;
    public final SpectreConfigSpec.IntValue deathPenaltyLoss;
    public final SpectreConfigSpec.EnumValue<DeathPenaltyMethod> deathPenaltyMethod;

    public final SpectreConfigSpec.IntValue gainPenaltyPerGroup;
    public final SpectreConfigSpec.IntValue decayPenaltyPerGroup;
    public final SpectreConfigSpec.ConfigValue<List<? extends String>> foodOverrides;

    public final SpectreConfigSpec.BooleanValue hideTooltipsUntilEaten;
    public final SpectreConfigSpec.BooleanValue generateGroupsForEmptyItems;
    public final SpectreConfigSpec.BooleanValue allowOvereating;
    public final SpectreConfigSpec.BooleanValue warnHarmfulEffects;

    public final SpectreConfigSpec.IntValue repeatedFoodPenalty;
    public final SpectreConfigSpec.IntValue repeatedFoodHistory;

    public final SpectreConfigSpec.IntValue taintDietLoss;
    public final SpectreConfigSpec.IntValue taintGainPenalty;
    public final SpectreConfigSpec.IntValue taintDurationReduction;
    public final SpectreConfigSpec.IntValue balancedDietMinimum;
    public final SpectreConfigSpec.ConfigValue<List<? extends String>> balancedDietGroups;

    public Server(SpectreConfigSpec.Builder builder) {
      deathPenaltyMin =
          builder.comment("The minimum percentage that diet groups can be reduced to upon death.")
              .translation(CONFIG_PREFIX + "deathPenaltyMin")
              .defineInRange("deathPenaltyMin", 0, 0, 100);

      deathPenaltyLoss =
          builder.comment("The reduction in percentage applied to all diet groups upon death.")
              .translation(CONFIG_PREFIX + "deathPenaltyLoss")
              .defineInRange("deathPenaltyLoss", 100, 0, 100);

      deathPenaltyMethod = builder
          .comment("""
              The method to apply for losses due to death penalties.
              AMOUNT = Reduce by a flat percentage amount
              PERCENT = Reduce by a percent of the current value
              RESET = Reset value to defaults""")
          .translation(CONFIG_PREFIX + "deathPenaltyMethod")
          .defineEnum("deathPenaltyMethod", DeathPenaltyMethod.AMOUNT);

      gainPenaltyPerGroup = builder
          .comment("The percentage reduction in total gain for each diet group consumed at once.")
          .translation(CONFIG_PREFIX + "gainPenaltyPerGroup")
          .defineInRange("gainPenaltyPerGroup", 15, 0, 100);

      decayPenaltyPerGroup = builder
          .comment("The percentage reduction in total decay for each diet group decayed at once.")
          .translation(CONFIG_PREFIX + "decayPenaltyPerGroup")
          .defineInRange("decayPenaltyPerGroup", 15, 0, 100);

      foodOverrides = builder.comment(
              "List of food quality overrides for diet gain values." +
                  "\nFormat: \"modid:name;quality\"")
          .translation(CONFIG_PREFIX + "foodOverrides")
          .defineList("foodOverrides", new ArrayList<>(), s -> s instanceof String);

      generateGroupsForEmptyItems = builder.comment(
              "If enabled, food groups are assigned to unclassified items based on ingredients.")
          .translation(CONFIG_PREFIX + "generateGroupsForEmptyItems")
          .define("generateGroupsForEmptyItems", true);

      hideTooltipsUntilEaten = builder.comment(
              "If enabled, food group tooltips are hidden until player has eaten that type of item." +
                  "\nPlayers in creative mode always see them.")
          .translation(CONFIG_PREFIX + "hideTooltipsUntilEaten")
          .define("hideTooltipsUntilEaten", false);

      allowOvereating = builder.comment(
              "If enabled, food eaten with a full hunger bar also increases diet groups.")
          .translation(CONFIG_PREFIX + "allowOvereating")
          .define("allowOvereating", false);

      warnHarmfulEffects = builder.comment(
              "If enabled, players get a message when their diet starts to cause a harmful effect.")
          .translation(CONFIG_PREFIX + "warnHarmfulEffects")
          .define("warnHarmfulEffects", true);

      repeatedFoodPenalty = builder.comment(
              "The percentage reduction in diet gains for each time that the same food is in the last foods eaten." +
                  "\nSet to 0 to turn it off.")
          .translation(CONFIG_PREFIX + "repeatedFoodPenalty")
          .defineInRange("repeatedFoodPenalty", 0, 0, 100);

      repeatedFoodHistory = builder.comment(
              "The number of last foods eaten that count for repeatedFoodPenalty.")
          .translation(CONFIG_PREFIX + "repeatedFoodHistory")
          .defineInRange("repeatedFoodHistory", 10, 1, 100);

      taintDietLoss = builder.comment(
              "The percentage that each diet group loses per minute under a taint effect." +
                  "\nThe effects are in the diet:taint tag, by default Flux Taint from Thaumaturge.")
          .translation(CONFIG_PREFIX + "taintDietLoss")
          .defineInRange("taintDietLoss", 6, 0, 100);

      taintGainPenalty = builder.comment(
              "The percentage reduction in diet gains from food under a taint effect.")
          .translation(CONFIG_PREFIX + "taintGainPenalty")
          .defineInRange("taintGainPenalty", 50, 0, 100);

      taintDurationReduction = builder.comment(
              "The percentage reduction in the duration of taint effects with a balanced diet.")
          .translation(CONFIG_PREFIX + "taintDurationReduction")
          .defineInRange("taintDurationReduction", 50, 0, 100);

      balancedDietMinimum = builder.comment(
              "The minimum percentage of each group in balancedDietGroups for a balanced diet.")
          .translation(CONFIG_PREFIX + "balancedDietMinimum")
          .defineInRange("balancedDietMinimum", 50, 0, 100);

      balancedDietGroups = builder.comment("The diet groups needed for a balanced diet.")
          .translation(CONFIG_PREFIX + "balancedDietGroups")
          .defineList("balancedDietGroups",
              new ArrayList<>(List.of("fruits", "grains", "proteins", "vegetables")),
              s -> s instanceof String);
    }

    private final Map<Item, Float> overrideMap = new HashMap<>();
    boolean initializedFoodOverrides = false;

    public Float getFoodOverride(Item item) {

      if (!initializedFoodOverrides) {
        overrideMap.clear();
        initializedFoodOverrides = true;

        for (String s : foodOverrides.get()) {
          try {
            String[] split = s.split(";");
            Services.REGISTRY.getItem(ResourceLocation.parse(split[0]))
                .ifPresent(item1 -> overrideMap.put(item1, Float.parseFloat(split[1])));
          } catch (RuntimeException e) {
            DietConstants.LOG.error("Skipping invalid food override \"{}\"", s, e);
          }
        }
      }
      return overrideMap.get(item);
    }
  }

  public enum DeathPenaltyMethod {
    AMOUNT,
    PERCENT,
    RESET
  }
}
