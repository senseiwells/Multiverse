package me.senseiwells.multiverse.commands.argument

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.casual.arcade.commands.type.ServerSideArgument
import net.minecraft.commands.ServerPlayerSuggestionContext
import net.minecraft.commands.arguments.PatternStringArgument
import net.minecraft.commands.arguments.SerializableArgument
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.network.chat.Component
import net.minecraft.world.level.levelgen.WorldOptions
import java.util.Optional
import java.util.OptionalLong
import java.util.concurrent.CompletableFuture

class SeedArgument: SerializableArgument.ContextFree<OptionalLong>, ServerSideArgument<OptionalLong> {
    override fun parse(reader: StringReader): OptionalLong {
        val string = reader.readUnquotedString()
        if (string == "random") {
            return OptionalLong.empty()
        }
        val seed = string.toLongOrNull() ?: throw INVALID_SEED_ERROR.create()
        return OptionalLong.of(seed)
    }

    override fun listServerSuggestions(
        context: CommandContext<out ServerPlayerSuggestionContext>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        return SuggestionContext.suggest(listOf("random"), builder)
    }

    override fun asSerializableArgument(): SerializableArgument<*> {
        return ARGUMENT
    }

    companion object {
        private val INVALID_SEED = Component.literal("Invalid seed")
        private val INVALID_SEED_ERROR = SimpleCommandExceptionType(INVALID_SEED)
        private val ARGUMENT = PatternStringArgument("random|[0-9]+".toPattern(), Optional.of(INVALID_SEED))

        fun seed(): ArgumentType<OptionalLong> {
            return SeedArgument().toBrigadier()
        }

        fun getSeed(context: CommandContext<*>, name: String): Long {
            return context.getArgument(name, OptionalLong::class.java)
                .orElseGet(WorldOptions::randomSeed)
        }
    }
}