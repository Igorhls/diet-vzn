/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.exceptions.DynamicCommandExceptionType
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.SharedSuggestionProvider
 *  net.minecraft.network.chat.Component
 */
package com.illusivesoulworks.diet.common.command;

import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class DietGroupArgument
implements ArgumentType<IDietGroup> {
    private static final Collection<String> EXAMPLES = Arrays.asList("fruits", "vegetables");
    public static final DynamicCommandExceptionType GROUP_UNKNOWN = new DynamicCommandExceptionType(group -> Component.translatable((String)"commands.diet.group.unknown", (Object[])new Object[]{group}));

    public static DietGroupArgument group() {
        return new DietGroupArgument();
    }

    public static IDietGroup getGroup(CommandContext<CommandSourceStack> context, String name) {
        return (IDietGroup)context.getArgument(name, IDietGroup.class);
    }

    public IDietGroup parse(StringReader input) throws CommandSyntaxException {
        String name = input.readString();
        for (IDietGroup group : DietGroups.SERVER.getGroups()) {
            if (!name.equals(group.getName())) continue;
            return group;
        }
        throw GROUP_UNKNOWN.create((Object)name);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(DietGroups.SERVER.getGroups().stream().map(IDietGroup::getName), (SuggestionsBuilder)builder);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

