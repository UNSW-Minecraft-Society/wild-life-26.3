package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import mcsoc.wildlife.datatrackers.teams.LifeState
import mcsoc.wildlife.wildcards.Wildcard
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.commands.suggestions.SuggestionProviders
import net.minecraft.util.StringRepresentable
import java.util.concurrent.CompletableFuture


internal val datapackSuggestionProvider: SuggestionProvider<CommandSourceStack> = SuggestionProviders.serverOnly{
	server, ctx, builder -> 
		ctx.source.server()
			?.functions
			?.functionNames
			?.filter {it.path == "interface/initialise" }
			?.map {it.namespace}?.distinct()
			?.forEach { builder.suggest(it) }
		builder.buildFuture()
}

internal val wildcardSuggestionProvider: SuggestionProvider<CommandSourceStack> = SuggestionProviders.serverOnly{
	server, ctx, builder -> 
		Wildcard.cardList
			.map(StringRepresentable::getSerializedName)
			.forEach(builder::suggest)
		builder.buildFuture()
}

internal val lifestateSuggestionProvider: SuggestionProvider<CommandSourceStack> = SuggestionProviders.serverOnly{
	server, ctx, builder ->
		LifeState.values
			.map(StringRepresentable::getSerializedName)
			.forEach(builder::suggest)
		builder.buildFuture()
}