# Baubley Heart Canisters

The `bhearts-<version>` scenarios run the publisher's JAR with Curios in a
fresh game. The `reference-bhearts-<version>` runs use the original screens
without SIU. The ATM10 and ATM11 probes use the exact archives from their
respective pack locks. The other releases use the hashes in
[`bhearts.py`](../../qa/atm/bhearts.py).

| Target | BHC | Original | SIU |
| --- | --- | --- | --- |
| 1.20.1 Forge | 1.2.0 | [571d3806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259352356) | [571d3806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259358013) |
| 1.21.1 NeoForge | 1.6.0 | [9c021691](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258964993) | [56cbba75](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260570313) |
| 1.21.11 NeoForge | 1.6.0 | Shared artwork | [56cbba75](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260574953) |
| 26.1.2 NeoForge | 1.9.0 | [571d3806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259342563) | [571d3806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51259347252) |
| 26.2 NeoForge | 1.8.0 | Shared artwork | [56cbba75](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51260580412) |
| 26.3 NeoForge | 1.9.0 | [f5a6e6c7](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51264275102) | [601148c7](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266142000) |

## Openings and visuals

- Use each amulet in hand. The Heart Amulet retains the four diamond sockets.
  The Soul Amulet adds its purple tier at the center.
- Sneak and use the Vitality Blade. Both side rails stay aligned with the
  four stacked sockets.
- On NeoForge, sneak and swing the Vigor Bow. The first socket sits to the
  left of the remaining three. The Forge release has no Vigor Bow menu.

The desktop reuses each original working rectangle, including the recessed
hearts and colored tier bars. The title uses the publisher's translation key
above the sockets. The player inventory opens separately. Compare the loaded
`bhc-heart_amulet` frames on 1.21.1, `bhc-soul_heart_amulet` and
`bhc-blade_of_vitality` on Forge, and `bhc-vigor_bow` on 26.1.2. In those
pairs the canister, tier bars and empty hearts align with the original and
remain clear of the title and controls.

The 26.3 probe presses the player's attack binding in the world. This sends
the real punch to the server where BHC opens its Vigor Bow menu. A comparison
of `bhc-vigor_bow-loaded` revealed a missing bottom border on the blue tier
stripe. Both that stripe and the basic amulet's stripe extend through row 78
of the original texture. The corrected aperture includes that row plus two
pixels of margin. The 26.3 desktop capture at 601148c7 shows a complete
outline and the original bar colors on both items.

## Attacking with the desktop open

Minecraft 26.3 sends the air punch separately from the hand animation.
In camera mode the original desktop animated the bow but never sent the
punch that triggers its menu. SIU now invokes the native attack path while
preserving the attack cooldown. The
[26.3 NeoForge run at 5a44e03f](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269486132)
opened inventory, entered camera mode, held Shift on the hosted display
and aimed above the terrain. A real desktop click opened the bow, checked
the owning server session and closed it. The
[26.3 Fabric controls run at 5d1680bf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267747867)
checked ordinary block breaking, holding, releasing and moving over the UI.

## Authority and limitations

Each scenario puts a red canister on the cursor, tries the wrong tier, then
places it in the red socket. The SIU runs check slot hits, source protection,
close, reopen, server persistence and release. The modern menu records its
source inventory index. The offhand probe holds matching amulets in both hands
and checks that only the original source is locked.

Forge writes to the active hand on close. Changing selection while the desktop
is visible could redirect those tags to an unrelated item. The desktop path
binds the actual opening stack and lets BHC serialize into that stack. The
Forge probe changes the selected slot to stone before closing the blade and
checks the reopened blade and untouched stone.

## Health and combat effects

At `225e12e64` the two pack releases also exercised the socketed items outside their menus. Each desktop run passed 164 checks with 16 frames. Each original and desktop pair recorded the same server measurements.

| NeoForge | Original | SIU | Blade health removed | Arrow base damage |
| --- | --- | --- | --- | --- |
| 1.21.1 | [51952029028](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952029028) | [51952025135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952025135) | 8 to 9 | 2 to 2.5 |
| 26.1.2 | [51952036727](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952036727) | [51952033009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952033009) | 8 to 9 | 2 to 2.5 |

* Both amulets were equipped through the real Curios slot after inserting one red canister. Maximum health rose by two and returned to baseline on removal. The desktop puts the equipped icon above Character while the publisher puts it beside the player inventory.
* The character struck a fresh iron golem with the same blade before and after socketing. The bow fired one arrow into the stone platform at full draw in each state. Reading the projectile's base damage on the server avoids random critical damage and rounding. Both clients consumed exactly one arrow per shot.
* The menu pairs retain the red canister in the top arm of the amulet cross, the uppermost cell of the blade and the offset cell beside the bow's other three tiers. The loaded weapon frames show the same reticle target and full draw on the ordinary HUD.

These figures use publisher defaults. Simultaneous multiplayer, custom damage settings and every possible GUI scale were outside the focused runs.

## Other amulet releases

Both amulets also passed the reversible two-point health check through Curios on the four other releases. On Forge the equipped strip contains one slot. The newer releases show both rows of the native equipment bank side by side above Character. The blade retains all four tier indicators and the modern bow keeps its offset red cell. On 26.3 the tests also trigger the bow's real punch event during desktop camera control. Forge has no Vigor Bow.

| Target | Original | Desktop | Checks and frames |
| --- | --- | --- | --- |
| Forge 1.20.1 | [51951086444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51951086444) | [51952021104](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51952021104) | 121 and 10 |
| NeoForge 1.21.11 | [51953895325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953895325) | [51953891825](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953891825) | 144 and 12 |
| NeoForge 26.2 | [51953902223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953902223) | [51953898936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953898936) | 144 and 12 |
| NeoForge 26.3 | [51953909725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953909725) | [51953905821](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51953905821) | 154 and 12 |

The Forge original used `db6b68019` and its desktop used `225e12e64`. Three earlier desktop launches stopped at the JVM constant pool limit in the shared QA harness. Grouping the machine, equipment, security and canister scenarios into nested classes left each set of callbacks in its own constant pool. The remaining three pairs above used `3fcf2914c`.
