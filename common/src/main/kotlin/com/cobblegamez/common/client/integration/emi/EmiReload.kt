package com.cobblegamez.common.client.integration.emi

import com.cobblegamez.common.client.network.ItemGuideCache
import net.minecraft.client.Minecraft
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Asks EMI to reload so [CGZEmiPlugin] sees a newly received item list. EMI has no public reload call, so its runtime
 * reload manager is called by name; if that is missing in some EMI version, the items show after the next reload.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object EmiReload {
	private val logger: Logger = LoggerFactory.getLogger(EmiReload::class.java)

	private const val RELOAD_MANAGER: String = "dev.emi.emi.runtime.EmiReloadManager"

	fun request() {
		if (ItemGuideCache.entries().isEmpty() || Minecraft.getInstance().level == null) return
		try {
			Class.forName(RELOAD_MANAGER).getMethod("reload").invoke(null)
		} catch (ex: ReflectiveOperationException) {
			logger.warn("Could not reload EMI; the server's custom items show after the next reload", ex)
		}
	}
}
