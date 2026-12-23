package com.cobblegamez.common.client.api.contract

/**
 * Marks a [CGZPlugin] class as a client plugin, so NeoForge finds and loads it on startup. The class needs a public
 * constructor without parameters. Fabric ignores this annotation: there, list the class under the `cobblegamez`
 * entrypoint in `fabric.mod.json`.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@MustBeDocumented
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class CGZPluginEntry
