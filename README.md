# CRP Toolkit 0.1.0 — Fabric Minecraft 1.21.8
Experimental V1 source, not a tested binary. Java 21 required. Install Fabric Loader and Fabric API for 1.21.8.

## GitHub build
Create an empty repository, extract this ZIP, and upload the contents including the hidden `.github/workflows/build.yml` directory (prefer Git or GitHub Desktop). Push to main. In Actions > Build Fabric mod, open the run and download the artifact. Extract its JAR into your Minecraft mods folder alongside Fabric API. Do not put the artifact ZIP itself in mods. If Actions is disabled, enable it first. Local alternative: install Gradle 8.14.3 and Java 21, run `gradle build`; output is in `build/libs`.

## Controls
K opens toolkit; J ends or starts a turn during combat. Profile tab: enter final stats manually, save, refill resources, create/switch profiles. Combat tab: start combat, adjust resources, mark actions, copy card, undo profile stat edits. Tools tab: HUD toggle and copy roll templates. No commands are sent automatically. Settings/profiles stored in config/crp-toolkit.json. Combat turn state is session-only.

Movement is approximate horizontal Euclidean path distance, not verified CRP grid movement. Large position changes pause tracking; manually correct distance and resume. Small knockback/corrections may count. No world overlays or automated movement. Reaction resets at start of own turn in this prototype; manually adjust if needed. Combat card format is illustrative, not verified. Use GUI scale 2 or a window tall enough for controls. No server integration. Staff approval is not established.

## Scope / testing
Implemented: local profiles, manual resources, fixed HUD, action flags, copy card, basic movement tracking, manual correction, profile stat undo. Not implemented: full rules database, automatic build calculator, initiative, ability book, status timers, chat parsing, overlays, logs, feat progression, HUD editor. See DESIGN.md for roadmap. Build dependencies and Minecraft API signatures could not be tested in the authoring environment; first GitHub build may require fixes. No Gradle wrapper included; workflow installs Gradle. Test in a local world before joining server.
