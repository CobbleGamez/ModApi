# CobbleGameZ API

A small, optional client mod for players of the CobbleGameZ server. **Nothing needs it.** Every feature, page and item of the server works the same without it, and it
gives no advantage in the game.

It is for players who like to look things up in [JEI](https://modrinth.com/mod/jei) or [EMI](https://modrinth.com/mod/emi).

## What it adds

- The special items of the server, such as Backpacks and enchanted berries, are in the item list under their own name, and not hidden behind the normal item they are made from.
- Pages about items, each kind in its own tab:
  - **Collection:** what to harvest or catch, and what each level unlocks.
  - **Tiers:** how to upgrade an item.
  - **Merchant:** who buys or sells it, and for how much.
  - **Bazaar, Auction House and Live Auction:** where you can trade it with other players.

Without JEI or EMI the mod shows nothing.

## What you need

- Minecraft 1.21.1 with Fabric or NeoForge
- Cobblemon 1.8.4 or newer, which you already have to play on the server
- JEI or EMI

Put the mod in your `mods` folder and join the server as always. To stop using it, take it out again. You lose nothing.

There is no download yet.

## Something wrong?

Report it at https://www.cobblegamez.com/bugs.

## To do

For developers:

- Clean up the Gradle code. Look at how `PublicWebApi` does it and use that.
- Make sure all code is client-side only, and add the packets from the server that are useful. They always stay optional.
- Check that JEI and EMI list every custom item apart from its base item: an enchanted item is its own entry, and not a variant to scroll to under the normal berry.
