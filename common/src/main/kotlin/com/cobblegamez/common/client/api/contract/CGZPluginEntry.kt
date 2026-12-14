package com.cobblegamez.common.client.api.contract

/**
 * Marks an annotation type as a CobbleGameZ entry annotation.
 * Apply this to your mod's entry annotation so the runtime recognizes it.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@MustBeDocumented
@Target(AnnotationTarget.ANNOTATION_CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class CGZPluginEntry
