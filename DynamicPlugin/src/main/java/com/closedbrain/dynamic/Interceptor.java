package com.closedbrain.dynamic;

import kotlin.jvm.functions.Function1;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.implementation.bind.annotation.Argument;
import org.jetbrains.kotlin.fir.extensions.DeclarationGenerationContext;
import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension;
import org.jetbrains.kotlin.fir.scopes.impl.AbstractFirUseSiteMemberScope;
import org.jetbrains.kotlin.fir.scopes.impl.FirGeneratedMemberDeclarationsStorage;
import org.jetbrains.kotlin.fir.symbols.impl.FirClassSymbol;
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol;
import org.jetbrains.kotlin.fir.symbols.impl.FirPropertySymbol;
import org.jetbrains.kotlin.fir.symbols.impl.FirVariableSymbol;
import org.jetbrains.kotlin.name.CallableId;
import org.jetbrains.kotlin.name.ClassId;
import org.jetbrains.kotlin.name.Name;

import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class Interceptor {
    @Advice.OnMethodEnter(skipOn = Advice.OnNonDefaultValue.class)
    public static boolean enter(
            @Advice.FieldValue("properties") Map<Name, Collection<FirVariableSymbol<?>>> properties,
            @Advice.Argument(0) Name name,
            @Advice.Argument(1) Function1<FirVariableSymbol<?>, Void> processor,
            @Advice.This AbstractFirUseSiteMemberScope scope
    ) {
        var nameVal = properties.get(name);

        if (nameVal == null) {
            try {
                Method m = scope.getClass().getDeclaredMethod("collectProperties", Name.class);

                m.setAccessible(true);

                nameVal = (Collection<FirVariableSymbol<?>>) m.invoke(scope, name);
                properties.put(name, nameVal);
            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        for (var entry : nameVal) {
            processor.invoke(entry);
        }

        return true;
    }
}
