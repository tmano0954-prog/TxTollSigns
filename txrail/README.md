# TxDOT Railroad Crossings (Forge 1.7.10)

Separate mod; needs TxDOT API. For Immersive Railroading trains on these tracks it also needs TrackAPI (1.3),
which Immersive Railroading already requires.

## Track
Right-click the air (or crouch) with the track item for the menu: every shape as a button, length, radius and
degrees boxes, a top-down preview, and a bed picker with every full block (search "clay" for terracotta colors).
Look at the ground to see the outline: green fits, red does not. Right-click to lay it.
Click within 2.5 blocks of the end of existing track to carry on from it (same height and gauge).
"Flush with road" sinks the track so the rail tops are level with the ground; breaking it restores the blocks.
Right-click a switch to change its route.

## Crossing
Complete one-block pieces: gate assembly, flasher post, cantilever, cantilever with signals, cantilever with
crossbuck. The separate mast parts are still there. Right-click a piece for its menu.
Right-click the control bungalow to type the road name, milepost, DOT number, hotline and labels.
Crossing pieces plug into the nearest control box by themselves, or by hand with the crossing connector.

## Traffic signals and LED signs (needs Texas toll route signs)
With the TxDOT Wireless Connector, right-click the crossing control box and then a traffic control box to
interconnect them (link again to change which phase keeps green), or then an LED sign.
When a train is detected the signals go red and linked LED signs light their warning. Set a sign to "On train"
to keep it dark otherwise.

Build from the folder above with `gradle build`; the jar is in `txrail/build/libs`.
`src/main/java/trackapi` holds TrackAPI's interfaces (MIT), used only to compile.
