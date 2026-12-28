# Creature and drop settings

[ModOptions](../../functional-tests/src/main/java/org/siu/fixture/ModOptions.java) calls each registered NeoForge or Forge
factory, or the Mod Menu entry on Fabric. The caller is a real pause screen
above an integrated world. These are full-screen mod settings with their
own save and cancel semantics. Keep them in the originating library. An SIU
window here would duplicate the editor and risk capturing inventory keys.

## Variants & Ventures

With YACL open, click Search, type `g`, send the inventory shortcut and
continue with `elid`. Check that the field retains focus and the result is
`gelid`. The visible list must narrow to the Gelid entries. Backspace five
times, escape to the same parent, visit drop settings, and reopen the mob
list with a clean field. Escape again and return to the world with the
normal menu and an empty cursor.

The hosted reviews compare label and toggle pixels in the list independently
of the blinking caret, changing world and hover explanation. The full list
must return to its original coordinates. The older rendering path darkens
white slightly, initially leaving too little visible ink in [52210263961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210263961).
The mask now captures the high five bits per channel, keeping coordinates
exact. The 1.20.1 list fell from 25,472 marked pixels to 9,164, 1.21.1 from
26,362 to 12,690, and later versions from 26,888 to 10,984. Corresponding
lists matched between clients in each state.

## Get It Together, Drops!

Forge 1.20.1 file 4578649 registers server configuration with no screen.
Both sides require the factory to be absent. On NeoForge and 26.x Fabric
the single editable server section opens immediately. A wait for the initial
factory object timed out in [52208475030](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208475030) because it had already been replaced.
Check the populated configuration section and Escape destination directly.

Fabric files 4577743, 5428611 and 7322282 use Cloth. Each ships the radius
and Y-axis labels but leaves `text.autoconfig.getittogetherdrops.title`
untranslated. The original comparisons [52210488193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210488193), [52210491765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210491765) and
[52210495392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210495392) showed the key in both clients. [The additional language entry](../../compatibility/get-it-together-drops/src/main/resources/assets/getittogetherdrops/lang/en_us.json)
supplies only the missing English display name on these Fabric branches.
It has no runtime dependency and supplies no settings or defaults. The revised
desktop verifies the actual screen title after resource reload. Each final
review requires a centered shorter heading, matching foreground below it,
and equal pixels in Search, radius, Y toggle, Cancel and Save.

## Evidence

| Minecraft | Loader | Original | SIU | Review |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52208490679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208490679) | [52208486667](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208486667) | [52210464632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210464632) |
| 1.21.1 | NeoForge | [52209442337](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209442337) | [52209438642](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209438642) | [52210469066](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210469066) |
| 1.21.11 | NeoForge | [52209482383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209482383) | [52209478103](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209478103) | [52210473069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210473069) |
| 26.1.2 | NeoForge | [52209450395](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209450395) | [52209446510](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209446510) | [52210476700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210476700) |
| 26.2 | NeoForge | [52209498608](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209498608) | [52209494559](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209494559) | [52210480429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210480429) |
| 26.3 | NeoForge | [52209465828](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209465828) | [52209461520](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209461520) | [52210484336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210484336) |
| 1.20.1 | Fabric | [52209473971](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209473971) | [52210912059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210912059) | [52211574443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52211574443) |
| 1.21.1 | Fabric | [52208498246](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52208498246) | [52210915776](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210915776) | [52211578231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52211578231) |
| 1.21.11 | Fabric | [52209490461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209490461) | [52210919744](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210919744) | [52211582201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52211582201) |
| 26.1.2 | Fabric | [52209458310](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209458310) | [52209454284](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209454284) | [52210499096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210499096) |
| 26.2 | Fabric | [52209506557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209506557) | [52209502383](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209502383) | [52210502702](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210502702) |
| 26.3 | Fabric | [52209514436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209514436) | [52209510535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52209510535) | [52210505993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52210505993) |

The Forge and 1.21.1 Fabric originals ran at `4e50390e2`, as did the
Forge desktop. The remaining originals and unmodified desktops used
`7d094cd3f`. The three translated Fabric desktops ran at `d39cdcbbe`
and their final reviews at `2d1a76239`. Other final reviews ran at
`e2d20c9aa`. The original screen host was isolated from SIU. These runs
cover the settings entry points and exit path in the default English locale.
They do not change server settings or test the item merging algorithm.
