# Dyson Cube Project

Use the ATM10 controller release 1.0.5 (file 8082907) with Titanium 4.0.57 (file 9917135) on 1.21.1 NeoForge. No other Titanium consumer supplies the registration in the focused profile.

## Controls and state

The Titanium container is shared with other mods. [Match its provider](../titanium/src/main/java/com/salts_inventory_update/compat/titanium/TitaniumWindows.java) before applying the [controller layout](../versions/1.21.1/neoforge/src/main/java/com/salts_inventory_update/compat/titanium/DysonClient.java). Both controllers use the 168 × 86 region starting at (4, 14). The launcher retains one sail input, power, vertical progress, the sphere readout and two subscription buttons. The receiver keeps its own power display and the same readout and buttons. Open the separate player inventory to move a sail.

The [hosted cycle](../../functional-tests/src/main/java/org/siu/fixture/DysonCycle.java) equips each controller and points at a placement face for its native preview. The test places each formed controller with the publisher's placement hook, clearing the previous structure first. It seeds a half-built sphere with 5,000,000 beams and 25,000,000 panels and charges the ejector. The test picks up one solar sail in the player inventory, deposits it into the input and waits for the actual launch. Check that the ejector uses energy and the server and client count 25,000,001 panels. Open the receiver for the same owner and check that it collects power. SIU also operates both subscription buttons and checks the server's subscription map.

The sky capture uses the afternoon sun. In the first [original capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205507233) the receiver obscured the morning sun despite correct machine results. The fixture now requires an unobstructed line of sight. The preview and sky display stay with the mod's world renderer.

## What the comparison checks

The earlier machine pair (original [52205507233](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52205507233) at `3bc89e595`, desktop [52206155613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206155613) at `2aca445a5`) passed the [frame comparison](../../qa/atm/FrameReview.java) in [52207056644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52207056644). In these 1280 × 900 images the controller interior moves up 134 physical pixels with no horizontal shift. The text panel, buttons, power gauge and sail slot match exactly during launch, after consumption and at the charged receiver. The cyan launch progress is animated and checked through the mod's progress component. The grid shader also varies by frame, so the comparison checks its tint in a 200 × 200 central area for each preview.

On the original client [52206245885](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206245885) at `dc9ccdc04`, an unobstructed view at the harness default of two chunks still showed just the vanilla sun. The upstream sky quad sits 310 blocks away. [Both hosted clients](../../functional-tests/src/main/java/org/siu/fixture/HostedWorld.java) now use eight chunks for this profile only.

## Final evidence

On `a61c30443` the [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206911160) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52206907425) both completed the cycle. SIU recorded 55 checks and 12 captures. [Comparison at `e5508df00`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52207524811) paired nine frames and identified the two additional player-window captures and final-world image. Both placement previews had 40,000 cyan samples in each client. The three machine interiors again had zero differences in the sampled controls. The separate inventory opens below each controller and both action buttons remain visible. All 2,400 samples of the right half of the sun in each view showed a tint relative to the left, matching the half-built state. The comparison allows moving clouds and shader animation.

This covers a single integrated world, one owner and the actual launch after seeding the partial sphere. It does not measure sustained power throughput or simulate millions of launches.
