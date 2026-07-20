package com.cobblegamez.fabric

import com.cobblegamez.common.client.api.data.PackActivation
import net.fabricmc.fabric.api.resource.ResourcePackActivationType

object FabricToCommon {
	fun packActivation(pActivation: PackActivation): ResourcePackActivationType = when (pActivation) {
		PackActivation.DISABLED -> ResourcePackActivationType.NORMAL
		PackActivation.ENABLED -> ResourcePackActivationType.DEFAULT_ENABLED
		PackActivation.ALWAYS_ENABLED -> ResourcePackActivationType.ALWAYS_ENABLED
	}
}
