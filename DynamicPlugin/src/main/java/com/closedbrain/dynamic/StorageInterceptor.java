package com.closedbrain.dynamic;

import net.bytebuddy.asm.Advice;
import org.jetbrains.kotlin.fir.caches.FirCache;
import org.jetbrains.kotlin.fir.extensions.DeclarationGenerationContext;
import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension;
import org.jetbrains.kotlin.fir.scopes.impl.FirClassDeclaredMemberScope;
import org.jetbrains.kotlin.fir.scopes.impl.FirGeneratedMemberDeclarationsStorage;
import org.jetbrains.kotlin.fir.symbols.impl.FirClassSymbol;
import org.jetbrains.kotlin.name.ClassId;
import org.jetbrains.kotlin.name.Name;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class StorageInterceptor {
    @Advice.OnMethodEnter(skipOn = Advice.OnNonDefaultValue.class)
    static boolean enter(
            @Advice.Argument(0) FirClassSymbol<?> classSymbol
    ) {
        for (ClassId cid : classSymbol.getResolvedAnnotationClassIds()) {
            if (cid.asFqNameString().equals("com.closedbrain.dynamic.Dynamic")) {
                return true;
            }
        }
        return false;
    }

    @Advice.OnMethodExit
    static void exit(@Advice.Return(readOnly = false) FirGeneratedMemberDeclarationsStorage.CallableStorage returned,
                     @Advice.Enter boolean skipped,
                     @Advice.This FirGeneratedMemberDeclarationsStorage storage,
                     @Advice.Argument(0) FirClassSymbol<?> classSymbol,
                     @Advice.Argument(1) FirClassDeclaredMemberScope regularDeclaredScope
    ) {
        if (skipped) {
            try {
                DeclarationGenerationContext.Member generationContext =
                        new DeclarationGenerationContext.Member(classSymbol, regularDeclaredScope);

                Field callableStorageField = FirGeneratedMemberDeclarationsStorage
                        .class.getDeclaredField("callableStorageByClass");
                callableStorageField.setAccessible(true);
                FirCache<
                        FirClassSymbol<?>,
                        FirGeneratedMemberDeclarationsStorage.CallableStorage,
                        Object
                        > cache = (FirCache<FirClassSymbol<?>, FirGeneratedMemberDeclarationsStorage.CallableStorage, Object>) callableStorageField.get(storage);

                Class<?> storageContext = Class.forName("org.jetbrains.kotlin.fir.scopes.impl.FirGeneratedMemberDeclarationsStorage$StorageContext");

                Constructor<?> constructor = storageContext.getDeclaredConstructor(
                        Object.class,
                        Map.class
                );

                constructor.setAccessible(true);

                Method getExtensionsForClass = FirGeneratedMemberDeclarationsStorage.class.getDeclaredMethod(
                        "getExtensionsForClass", FirClassSymbol.class);

                getExtensionsForClass.setAccessible(true);

                List<FirDeclarationGenerationExtension> extensions = (List<FirDeclarationGenerationExtension>) getExtensionsForClass.invoke(storage, classSymbol);

                FirDeclarationGenerationExtension extension = null;

                for (FirDeclarationGenerationExtension currExtension : extensions) {
                    if (currExtension.getClass().getName().equals("com.closedbrain.dynamic.FirDynamicResolveExtension")) {
                        extension = currExtension;
                        break;
                    }
                }

                if (extension == null) {
                    return;
                }

                Map<Name, List<FirDeclarationGenerationExtension>> map = (Map<Name, List<FirDeclarationGenerationExtension>>) extension.getClass().getDeclaredMethod("getMap").invoke(extension);

                map.put(Name.identifier("ptrr"), List.of(extension));

                returned = cache.getValue(classSymbol, constructor.newInstance(generationContext, map));
            } catch (NoSuchFieldException | IllegalAccessException | ClassNotFoundException | NoSuchMethodException |
                     InvocationTargetException | InstantiationException e) {
                throw new RuntimeException(e);
            }
        }
    }
}