# Cloud Glass camera layer

The current NeoForge jar lines for 1.21.1 and 26.x place
`screen_tint` above the camera overlays. The client checks the
block at the player's eye and uses its dye color at half opacity.
The 1.21.11 release (file 7577319) has the transparent block but
no corresponding camera layer. Let the publisher draw it. An SIU
renderer would double the effect or add a layer upstream lacks.

The hosted `cloudglass` profiles select the exact files and hashes
from the Inspect inventory. Place red glass at eye height, open
inventory, close it, repeat with blue and remove the block. The
reviewer samples a 32 by 32 sky patch outside the windows. Each
value below is the difference between the red and blue scenes in
mean red minus blue intensity, original first and SIU second.
Each desktop ran 19 checks and recorded seven frames.

| Game | Mod | Original | SIU | Paired review | World | Inventory |
| --- | --- | --- | --- | --- | --- | --- |
| 1.21.1 | 1.1.0 | [52051281000](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051281000) | [52051277796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051277796) | [52051955799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051955799) | 125 / 126 | 29 / 125 |
| 1.21.11 | 2.3.0 | [52051988070](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051988070) | [52051984790](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051984790) | [52052731370](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052731370) | 4 / 4 | 1 / 4 |
| 26.1.2 | 3.1.0 | [52051975220](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051975220) | [52051972228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051972228) | [52052725003](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052725003) | 125 / 125 | 30 / 125 |
| 26.2 | 4.0.1 | [52051323468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051323468) | [52051320417](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051320417) | [52051959166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051959166) | 125 / 125 | 30 / 125 |
| 26.3 | 5.0.0 | [52051981514](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051981514) | [52051978183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051978183) | [52052728384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052728384) | 125 / 125 | 29 / 124 |

The larger inventory value is expected. Minecraft darkens the
scene behind its full inventory. SIU keeps the world visible behind
Character. The 1.21.1 overview shows neutral inventory artwork over
each colored view and the clear sky after leaving the glass.
The paired check requires a shift of at least 20 in each view on
the four tinted versions and at most 10 in magnitude on 2.3.0.
It does not check third-party shader pipelines or every dye.
