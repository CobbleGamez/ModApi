plugins {
	alias(client.plugins.minotaur) apply false
	alias(client.plugins.curseforgegradle) apply false
	alias(client.plugins.github.release) apply true
	alias(client.plugins.com.diffplug.spotless) apply false
	alias(client.plugins.com.github.hierynomus.license) apply false

	// Required for NeoGradle
	alias(client.plugins.ideaext)
}