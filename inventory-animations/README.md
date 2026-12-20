<a href="https://discord.imb11.dev/"><img alt="Join the discord server" src="https://cdn.modrinth.com/data/cached_images/3f55fd91f50434035c0d838604a68c5caa9fa8ad.png" height="48px" /></a> <a href="https://github.com/IMB11-Mods/JavaEditionMods/issues/new/choose"><img alt="Report a bug" src="https://cdn.modrinth.com/data/cached_images/47cb22f509eaf54c8df1fca84b9d7e46fda73d11.png" height="48px" /></a>

_Note: Flow is now **Inventory Animations**!_

**Smooth, configurable animations whenever you open or close an inventory.**

*Inventory Animations* provides animations for every inventory screen, similar to Bedrock Edition's open/close animation. Additionally, it supports a wide range of mods out of the box!

***Inventory Animations* is fully client-side only!**

## Opening and closing

By default, inventories will slide upwards when you open them.

![Inventory sliding up when opened and down when closed](https://cdn.modrinth.com/data/Eoxi2LJd/images/3c71eb01284bf980d67fac080db808d8e2a143d3.webp)

## Animation types

There are 13 animations to choose from:

- Slide Up, Slide Down, Slide Left and Slide Right
- Expand In/Out (from sides or corners of the screen)

![Different animation types side by side](https://cdn.modrinth.com/data/Eoxi2LJd/images/b3c8f80d03614ed44ddc78829c2a8418107f2a20.webp)

## Easings

There are 9 easings you can use: Sine, Quad, Cubic, Quart, Quint, Expo, Circ, Back and Elastic. Check out [easings.dev](https://easings.dev) to see what they look like.

![Different easings side by side](https://cdn.modrinth.com/data/Eoxi2LJd/images/41fb5764db608e05a666b23bd945a8e1654021d3.webp)

## Background tint

*Inventory Animations* animates the background tints as well. You can configure it as you like! Blur from [Blur+](https://modrinth.com/mod/blur-plus) and [Inventory Blur](https://modrinth.com/mod/inventory-blur) works out of the box.

![Background tint fading in with the inventory](https://cdn.modrinth.com/data/Eoxi2LJd/images/0543db00eacec38aa2962d637412fe25f31f90cd.png)

## Works with your other mods

Anything other mods add to an inventory screen, like extra slots, tabs and widgets, work out of the box! [REI](https://modrinth.com/mod/rei) and [JEI](https://modrinth.com/mod/jei) item lists fade in with the background.

Any mods which have their own inventory screens, like Sophisticated Backpacks should work out of the box as well.

![Inventory with REI animating in](https://cdn.modrinth.com/data/Eoxi2LJd/images/040df6934f5fee8a3a78213411f55d6645c4453f.webp)

## Configuration

You can configure the mod with [YACL](https://modrinth.com/mod/yacl) through [Mod Menu](https://modrinth.com/mod/modmenu), or through the mod list on NeoForge.

- Disable Ease In / Disable Ease Out (default `false`): Turns off the opening or closing animation.
- Animation Type (default Slide Up): The animation used when opening or closing.
- Easing Type (default Ease In Out Expo): The easing curve used when opening or closing.
- Easing Duration (default `0.3` seconds): How long the opening or closing animation takes.
- Background Tint Color (default black, 67% opacity): The colour the background fades to.
- Disable Background Tint (default `false`): Leaves the background untinted.
- Disable All Background Modifications (default `false`): Leaves the vanilla background exactly as it is.
- Disabled Screens: Screens that shouldn't animate, by class name. Includes the Curios screen by default.
- Disable Cross Inventory Animations (default `true`): Skips the animation when one inventory opens another, which is useful on servers like Hypixel where menus open inside each other.

The config file is `config/inventory_animations/inventory_animations.config.json`.

## Compatibility

_Inventory Animations_ has been tested with:

- [REI](https://modrinth.com/mod/rei) and [JEI](https://modrinth.com/mod/jei)
- [Polytone](https://modrinth.com/mod/polytone)
- [Blur+](https://modrinth.com/mod/blur-plus) and [Inventory Blur](https://modrinth.com/mod/inventory-blur)
- [Storage Drawers](https://modrinth.com/mod/storagedrawers) and [Colossal Chests](https://modrinth.com/mod/colossal-chests)
- [TrashSlot](https://modrinth.com/mod/trashslot)
- [Stylish Effects](https://modrinth.com/mod/stylish-effects)
- [WTHIT](https://modrinth.com/mod/wthit)

If something looks wrong with another mod, [let us know](https://github.com/IMB11-Mods/JavaEditionMods/issues/new/choose)!

## For mod developers

If one of your screens shouldn't animate, call `InventoryAnimationsAPI.excludeScreen(YourScreen.class)`. You can also check `InventoryAnimationsAPI.isAnimating()`, `getProgress()` and `isClosing()` to adjust your screens mid-animation if needed.

---

<small>

By using my mods, you agree to the [End User License Agreement](https://legal.imb11.dev/mods/eula). You are free to use this mod within your Modrinth & CurseForge modpacks as long as the EULA is respected.

</small>