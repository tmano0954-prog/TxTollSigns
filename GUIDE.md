# Texas toll route signs (NTTA, TXToll, HCTRA)

Minecraft 1.7.10 / Forge. Source code and textures. Not yet compiled or tested in game.
Unofficial fan mod, not affiliated with any toll agency.

## Build
Install JDK 25 and Gradle 9, then run `gradle build` in this folder. The jar is in `build/libs`
(use the one not ending in -dev or -sources).

No computer: upload this folder to a GitHub repository (keep `.github`), open the Actions tab and
download `TxTollSigns-jar` from the finished run.

## In game
- Signs are in six creative tabs. There are no crafting recipes.
- Place on a wall for a flat sign, or on the ground for a post-mounted sign.
- Shift + right-click a sign to type its number, pick a Road Geek font and color, and set style, position and size.
- Signs start blank. Lettering uses the Roadgeek 2005 fonts.
- Sign Pole blocks connect on their own. T-frame: stack poles for the post, put one on top, then one on its left and
  one on its right. The ends curve upward. Place signs above the ends.
- For an arrow under a shield, place the arrow first, then the shield in the block above it.

Glyph images: `assets/txtollsigns/textures/fonts/<font>/<ASCII code>.png` (065 = A).

## Gantries and structures
In the "Gantries and Structures" tab. Face the way you want the part to face when placing it.
- Truss tower: Truss Footing, then Truss Tower Legs (braces zigzag by themselves), Overhead Gantry Truss across the top.
- Mast arm: Concrete Pedestal, a Pole Base, Large Sign Poles, Mast Arm Curve, then Mast Arm blocks starting
  2 to the right of the curve and 1 up.
- NTTA arch: the Pylon is one block that draws 9 tall; run Arch Tubes into it 7 blocks up.

## Guide signs (gantry)

- Take a **Guide Sign** (rigid or flat back) from the "Gantries and Structures" tab and place it in front of the gantry truss. The panel is centered on that one block.
- **Sneak + right-click anywhere on the panel** (up to 32 blocks away) to edit it.
- Add text, route shields, arrows, tabs, tag logos and lines, then drag them where you want. Click empty panel to pick a section and change its color.
- Tap the "6 x 4 blocks" button to type width, height, length (front to back) and the exit number (shown wherever text says `{exit}`); Split makes up to 4 sections, Lamp adds 1 or 2 flashing beacons with a solar panel.
- **Traffic Control Cabinet:** right-click turns beacons on/off within 16 blocks. Sneak + right-click sets the toll price; `{toll}` in any sign text shows the price of the nearest cabinet within 32 blocks.
- **Flashing Beacon** block: needs a Solar Panel or Electric Box within 8 blocks to flash.

## Adjusting lettering

- Single signs: drag the text in the preview; **A - / A +** resize it, **Narrow / Wide** correct its width, **Reset** undoes all of it.
- Guide signs: select a piece, tap **Text..**, then drag or use the same buttons.
- Type `|` to start a new line, for example `Sam|Rayburn|Tollway`.

## Concrete piers and bolted trusses

- Stack **Thick Concrete Pier** blocks to any height (9 matches the I-45 gantry) and top with the **Pier Cap**.
- Bolted trusses come in galvanized and tan. The round concrete pole, H post and debris screen are separate blocks.

## U-Frame Sign Post

- Right-click the base with a route sign to hang it in the next free place (bottom up, both sides).
- Right-click with an empty hand to change the height: 2, 4, 6 or 8 signs.

## Guide sign splitting, corners and borders

- `Stack` splits the face into 1-4 rows, top to bottom. `Side` splits the chosen row into 1-4 sections.
- Click a section with nothing selected to set its color, or make its row taller or shorter.
- `Corner`: Round, Sharp (square panel, rounded border line) or Square. `Edge`: Auto, White, Black, Yellow or Off.

Lettering for Series C, D, E, E(M) and F is drawn from Roadgeek 2014 (MIT, see textures/fonts/LICENSE-roadgeek.txt).

## Bridge, Westpark gantry and traffic lights

- Westpark Tollway tab: star pylon (one block, 9 tall), fenced gantry truss, lane camera rig.
- Structures tab: 2x1 bridge wall panels (they offset themselves), Texas panel, columns, star cap, cap beam, girders, deck,
  parapet, signal poles and arms, pedestrian signal and push button, traffic light.
- Traffic light: hold it, crouch and hit to customize, then place it. Middle click copies a placed one.
  Bulb art is one PNG per bulb in assets/txtollsigns/textures/signal.

## Wiring and timing

- TL Wire Connector: right-click one device, then the other. Lights plug into a Traffic Control Box; beacons and guide
  signs into a box or solar panel. Lights stay dark until wired.
- Control box: crouch + hit (or crouch + right-click). Modes: Off, Auto, Manual, Flash red, Flash yellow. Manual takes
  green, yellow, delay, turn arrow, arrow yellow and start offset in seconds.
- Each light is Phase A (main street) or B (cross street), set in its editor.

- New: Fort Bend Parkway (FBP) shield, wide TAG ONLY plates (Arrows and Plates tab), and brown fluted pole blocks
  (Gantries and Structures): base, pole, banded pole, arm clamp, arms and lantern top.

## Traffic signals, street names and the Tomball gantry
- Traffic Signals tab: lights, poles, one-piece curved mast arms, control box and wire connector.
- Crouch + hit or crouch + right-click a light (placed or in hand) to open its editor. Wire it to a control box.
- Curved Mast Arm: place it beside a pole; the straight arm is laid for you. Place lights and street signs against
  the underside of the arm.
- Street Name Signs tab: crouch + hit to type the name, abbreviation and block numbers.
- Tomball Tollway tab: the complete gantry, or its pylon, house, arch and canopy pieces.

## TxDOT API (required)
The `txdotapi` folder builds a second jar, TxDOT API: the fonts, lettering and shared code. Put both jars in `mods`.
Unofficial; not affiliated with the Texas Department of Transportation.

## Railroad interconnect
The TxDOT Wireless Connector links a traffic or railroad control box to lights and LED signs without wires.
Linked to the TxDOT Railroad Crossings mod, signals and LED signs react to trains. See txrail/README.md.
