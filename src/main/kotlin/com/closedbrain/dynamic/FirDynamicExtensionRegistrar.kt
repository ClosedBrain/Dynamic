package com.closedbrain.dynamic

import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrar

class FirDynamicExtensionRegistrar : FirExtensionRegistrar() {
    override fun ExtensionRegistrarContext.configurePlugin() {
        +::FirDynamicResolveExtension
    }
}