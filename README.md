# V0.4.5 — HUD visibility

Open chat and click CRP HUD: ON/OFF at the top right. When off, all CRP widgets and dice overlays are hidden, and no toggle is visible outside chat. Visibility is saved globally. Combat tracking and roll processing continue unchanged; pause or end combat separately if desired.

# CRP Toolkit 0.1.0 — Fabric Minecraft 1.21.8
Experimental V1 source, not a tested binary. Java 21 required. Install Fabric Loader and Fabric API for 1.21.8.

## GitHub build
Create an empty repository, extract this ZIP, and upload the contents including the hidden `.github/workflows/build.yml` directory (prefer Git or GitHub Desktop). Push to main. In Actions > Build Fabric mod, open the run and download the artifact. Extract its JAR into your Minecraft mods folder alongside Fabric API. Do not put the artifact ZIP itself in mods. If Actions is disabled, enable it first. Local alternative: install Gradle 8.14.3 and Java 21, run `gradle build`; output is in `build/libs`.

## Controls
K opens toolkit; J ends or starts a turn during combat. Profile tab: enter final stats manually, save, refill resources, create/switch profiles. Combat tab: start combat, adjust resources, mark actions, copy card, undo profile stat edits. Tools tab: HUD toggle and copy roll templates. No commands are sent automatically. Settings/profiles stored in config/crp-toolkit.json. Combat turn state is session-only.

Movement is approximate horizontal Euclidean path distance, not verified CRP grid movement. Large position changes pause tracking; manually correct distance and resume. Small knockback/corrections may count. No world overlays or automated movement. Reaction resets at start of own turn in this prototype; manually adjust if needed. Combat card format is illustrative, not verified. Use GUI scale 2 or a window tall enough for controls. No server integration. Staff approval is not established.

## Scope / testing
Implemented: local profiles, manual resources, fixed HUD, action flags, copy card, basic movement tracking, manual correction, profile stat undo. Not implemented: full rules database, automatic build calculator, initiative, ability book, status timers, chat parsing, overlays, logs, feat progression, HUD editor. See DESIGN.md for roadmap. Build dependencies and Minecraft API signatures could not be tested in the authoring environment; first GitHub build may require fixes. No Gradle wrapper included; workflow installs Gradle. Test in a local world before joining server.

## 0.3.0 visual update
Compact gold-bordered HUD, original pixel glyphs, centered icon/text buttons, interpolated HP, AP/SP flashes, over-movement pulse, optional adjacent initiative/effect/Spellblade reference widgets, opacity and animation settings in Tools. Widgets follow the main HUD; independent dragging/scaling and server dice parsing are not implemented. No automatic movement or commands. Build and test via GitHub Actions; Minecraft runtime not available in authoring environment.

## 0.4.0 visual widgets
Open chat to drag auxiliary widgets by their header or resize their width using the bottom-right grip. Enable them in Tools. Visual tab: add effects as `Bleeding: 2`, manually set selected ability cooldown by entering a number in the top field, cycle themes, toggle sound/notices/dice, and test a D20. Click an ability widget cell to open its reference. Timers advance on local turn starts after round one; manually correct unusual timing. Dice chat matching is disabled by default until actual server output is known. Advanced users can enter a Java regex with named groups `sides` and `result` for raw single-die results; raw-die toggle enables natural 1/20 labels. No commands or rolls are sent. Dice visualization is a cycling numeral panel, not a 3D physics die. Main HUD retains existing positioning controls and fixed width. No compilation or in-game testing performed here.

## 0.4.1 TallTalesRP roll integration
Built-in parser for `Kaito Yamamoto rolls a 12/20 (11+1 dexterity).` Displays raw 11, modifier +1 and total 12/20. Automatic roll display can be disabled in Visual settings. All matching visible chat rolls are displayed; no commands are sent. Unmodified messages are provisionally recognized but do not trigger natural critical effects. The animated polygon is a 2D faceted die, not a physical 3D model. Multi-dice formats and RP variants need actual server samples. Existing custom regex remains a fallback.

## 0.4.3
Multi-die chat parsing and separate animated 2D dice. Bare rolls assume a single die; multi-die rolls require the breakdown. Up to six dice displayed. RP suffix cannot be distinguished from chat alone.

### Single-player roll testing (0.4.3)
In a local world, type `/roll 1d20`, `/roll 2d6`, `/roll 1d8 intelligence`, or `/roll 1d20 dexterity rp`. The client generates a local random result using the selected profile's stored STR/DEX/INT and feeds the existing animation parser. No cheats required. Remote multiplayer commands are unchanged. This is a local simulation, not an authoritative server roll. The `rp` suffix is accepted but does not alter the simulation. Enable automatic roll detection and the dice HUD to see animations. Command autocomplete is not included.

### Registered single-player command (0.4.4)
`/roll` is now registered with Brigadier on the integrated server, with dice suggestions, skill literals and optional `rp`. No client command interception remains. The local host's profile supplies modifiers; LAN guests cannot use the host's profile. Feedback goes through the server chat path and the existing receive-message animation listener. Reopen the world after updating to receive the command tree. Invalid dice expressions are rejected at execution. No cheats required. Remote servers are untouched. Full Fabric build and in-game command registration remain untested here.
