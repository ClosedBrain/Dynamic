package com.closedbrain.dynamic

import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.cli.common.messages.CompilerMessageSeverity
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.types.classOrNull
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.util.isGetter
import org.jetbrains.kotlin.ir.util.isPropertyAccessor
import org.jetbrains.kotlin.name.FqName

class DynamicIrExtension(private val collector: MessageCollector) : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
        moduleFragment.transform(DynamicTransformer(pluginContext, collector), null)
    }
}

class DynamicTransformer(
    private val pluginContext: IrPluginContext,
    private val collector: MessageCollector
) : IrElementTransformerVoidWithContext() {

    private var cc = 0

    private val dynamicAnnotationFqName = FqName("com.closedbrain.dynamic.Dynamic")

    @OptIn(UnsafeDuringIrConstructionAPI::class)
    override fun visitCall(expression: IrCall): IrExpression {
        val function = expression.symbol.owner
        val receiver = expression.dispatchReceiver

        if (receiver != null) {
            val receiverClass = receiver.type.classOrNull?.owner

            if (receiverClass != null && receiverClass.hasAnnotation(dynamicAnnotationFqName)) {

                if (currentClass?.irElement != receiverClass) {

                    val property = function.correspondingPropertySymbol?.owner
                    if (property != null && function.isPropertyAccessor) {
                        val propertyName = property.name.asString()

                        return when {
                            function.isGetter -> {
                                collector.report(
                                    severity = CompilerMessageSeverity.WARNING,
                                    message = "${cc++} ${(currentClass?.irElement as IrClass).name} > ${receiverClass.name}.$propertyName",
                                )
                                super.visitCall(expression)
                            }

                            else -> super.visitCall(expression)
                        }
                    }
                }
            }
        }

        return super.visitCall(expression)
    }
}