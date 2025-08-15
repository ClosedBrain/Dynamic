package com.closedbrain.dynamic

import org.jetbrains.kotlin.name.Name

class ProxySet : HashSet<Name>() {
    override operator fun contains(element: Name): Boolean = false

    override fun iterator(): MutableIterator<Name> {
        try {
            throw NotImplementedError()
        } catch (e: NotImplementedError) {
            if (!e.stackTrace.joinToString().contains("processFunctionsByName"))
                throw e
        }
        return super.iterator()
    }
}