package com.closedbrain.dynamic

import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension
import org.jetbrains.kotlin.fir.extensions.MemberGenerationContext
import org.jetbrains.kotlin.fir.plugin.createMemberProperty
import org.jetbrains.kotlin.fir.symbols.impl.FirClassSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirPropertySymbol
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.Name

class FirDynamicResolveExtension(session: FirSession) : FirDeclarationGenerationExtension(session) {

    override fun getCallableNamesForClass(
        classSymbol: FirClassSymbol<*>,
        context: MemberGenerationContext
    ): Set<Name> {
        return emptySet()
    }

    override fun generateProperties(
        callableId: CallableId,
        context: MemberGenerationContext?
    ): List<FirPropertySymbol> {
        val owner = context?.owner ?: return emptyList()

        // Simple check - if class name contains "Dynamic"
        if (!owner.name.asString().contains("Dynamic")) return emptyList()
        if (callableId.callableName.isSpecial) return emptyList()

        // Create the property using the safe API
        val nullableAnyType = session.builtinTypes.nullableAnyType

        val property = createMemberProperty(
            owner = owner,
            key = DynamicPluginKey,
            name = callableId.callableName,
            returnType = nullableAnyType.coneType
        )

        return listOf(property.symbol)
    }

    fun getMap(): Map<Name, List<FirDeclarationGenerationExtension>> = ProxyMap(this)

    object DynamicPluginKey : GeneratedDeclarationKey()
}