package com.benbenlaw.castingtools.utils;

import com.benbenlaw.castingtools.item.ModifierComponent;
import org.jetbrains.annotations.Nullable;

/** Implemented on AE2's ItemPickupStrategy by mixin, lets a plane hand its modifiers to the strategy that mines for it. */
public interface ModifierHolder {

    void castingTools$setModifiers(@Nullable ModifierComponent modifiers);
}
