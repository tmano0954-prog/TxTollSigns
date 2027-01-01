# TxDOT Railroad Crossings (Forge 1.7.10)

Separate mod; needs TxDOT API. For Immersive Railroading trains on these tracks it also needs TrackAPI (1.3),
which Immersive Railroading already requires.

## Track
Crouch + right-click with the track item to choose the piece (straight, curves, S-curves, switches, wye, diamond,
bumper), gauge, ties, ballast block and road crossing surface, and to type length, radius and degrees.
Right-click the ground to lay it; right-click the end of existing track to continue from there.
Right-click a switch to change its route. Breaking any block of a piece removes the piece.

## Crossing
Stack: mast base, then poles, gate, lights, crossbuck and bell. Cantilevers are arms mounted on the same pole.
Crouch + right-click a part to change it (gate width, lamps, angle, colors, size).
Parts plug into the nearest control bungalow by themselves, or by hand with the wire connector.

Build from the folder above with `gradle build`; the jar is in `txrail/build/libs`.
`src/main/java/trackapi` holds TrackAPI's interfaces (MIT), used only to compile.
