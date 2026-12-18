package com.gregtechceu.gtceu.api.addon;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a public {@link IGTAddon} implementation with a no-argument constructor for Forge discovery. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface GTAddon {}
