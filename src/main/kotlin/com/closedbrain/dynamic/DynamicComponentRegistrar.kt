package com.closedbrain.dynamic

import net.bytebuddy.ByteBuddy
import net.bytebuddy.agent.ByteBuddyAgent
import net.bytebuddy.asm.Advice
import net.bytebuddy.dynamic.loading.ClassReloadingStrategy
import net.bytebuddy.matcher.ElementMatchers.named
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.cli.common.CLIConfigurationKeys
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

@OptIn(ExperimentalCompilerApi::class)
class DynamicComponentRegistrar : CompilerPluginRegistrar() {

    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {

        ByteBuddyAgent.install()

        val propertiesClazz =
            Class.forName("org.jetbrains.kotlin.fir.scopes.impl.AbstractFirUseSiteMemberScope")

        val sClazz =
            Class.forName("org.jetbrains.kotlin.fir.scopes.impl.FirGeneratedMemberDeclarationsStorage")

        ByteBuddy()
            .redefine(sClazz)
            .visit(
                Advice.to(StorageInterceptor::class.java).on(
                    named(
                        $$"getCallableStorage$providers"
                    )
                )
            )
            .make()
            .load(sClazz.classLoader, ClassReloadingStrategy.fromInstalledAgent())

        ByteBuddy()
            .redefine(propertiesClazz)
            .visit(
                Advice.to(Interceptor::class.java).on(
                    named(
                        "processPropertiesByName"
                    )
                )
            )
            .make()
            .load(propertiesClazz.classLoader, ClassReloadingStrategy.fromInstalledAgent())

        val collector = configuration
            .get(CLIConfigurationKeys.MESSAGE_COLLECTOR_KEY, MessageCollector.NONE)

        FirExtensionRegistrarAdapter.registerExtension(FirDynamicExtensionRegistrar())

        IrGenerationExtension.registerExtension(DynamicIrExtension(collector))
    }
}