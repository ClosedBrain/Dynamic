package com.closedbrain.dynamic

import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension
import org.jetbrains.kotlin.name.Name

class ProxyMap(
    val caller: FirDeclarationGenerationExtension
): HashMap<Name, List<FirDeclarationGenerationExtension>>() {

    override val keys = ProxySet()

    override operator fun get(name: Name): List<FirDeclarationGenerationExtension> = listOf(caller)

    override fun getOrDefault(
        key: Name,
        defaultValue: List<FirDeclarationGenerationExtension>
    ): List<FirDeclarationGenerationExtension> = listOf(caller)
}