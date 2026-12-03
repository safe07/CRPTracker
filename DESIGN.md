# TallTalesRP — CRP Toolkit
## Client-side Minecraft mod development brief

### Instructions for the next AI
Help me develop a client-side Minecraft mod for TallTalesRP's combat roleplay (CRP). Use this brief as the project requirements, not as a verified complete rulebook. Start by establishing the server's Minecraft version, mod loader, Java version and development environment. I prefer Fabric if compatible. Review the official rules linked below before implementing formulas or ability interactions. Build incrementally, with working code and tests for each milestone. Do not invent server commands or chat formats; ask me for actual examples when needed.

## 1. Vision
Create a dedicated RPG combat interface inside Minecraft that reduces manual CRP bookkeeping. Support every archetype, weapon, armor, feat, Art of War and magic type, not just my Fire Spellblade. Suggested names: CRP Toolkit or Combat Companion. Use a clean, configurable dark-fantasy UI that fits TallTalesRP without obstructing gameplay.

## 2. Client-side boundaries
- No server-side installation or required server plugin.
- The player physically moves with WASD; no automatic movement, path execution, teleportation, combat bots or input simulation.
- The player manually performs attacks, rolls, emotes and combat actions. The mod may prepare/copy commands and track results; do not automatically submit combat actions.
- Only use information legitimately visible to the client, manually entered information, and published rules. No hidden-player detection, through-wall entity overlays or private stats inference.
- Tracking and warnings are advisory, never enforce movement or block actions. Allow manual corrections and undo.
- A friend indicated client-side assistance is acceptable, provided movement is manual. This is not official staff approval; confirm server policy before public release, particularly chat parsing and world overlays.

## 3. Feature requirements
| Feature | Behavior |
|---|---|
| Character profiles | Save multiple characters locally; select archetype, stats, feats, mastery, armor, weapons, magic and equipment. |
| Build calculator | Calculate HP, AC, AP, SP, movement, spell DC, damage formulas and feat slot usage from verified rules. |
| Live HUD | HP/max HP, temporary HP, AC, AP, SP, movement, round, turn, action, bonus action, reaction, consumables and statuses. |
| Combat card generator | Generate and copy an up-to-date CRP card using the server's actual format. |
| Initiative tracker | Manually add participants and initiative, optionally parse supported chat rolls; sort, resolve ties manually, advance/rewind turns and rounds. |
| Ability book | Search/filter known spells, weapon abilities, feats, Arts of War and passives; display descriptions, costs, range, target count, duration, saves, attack rolls and damage. |
| Context-aware assistance | Highlight eligible abilities, track resource costs, prerequisites and combo triggers; require manual confirmation where chat is ambiguous. |
| Movement tracker | Track manual movement per turn, remaining allowance, trail, origin marker, corrections and special movement. |
| Range visualizer | Optional ground outlines for movement, melee range, spell radius, cones, lines and manually placed AOE markers. |
| Status/cooldown tracker | Track buffs, debuffs, expiration timing, damage-over-time reminders and once-per-combat abilities. |
| Chat parser | Recognize actual supported roll and combat-card messages; show uncertain matches for confirmation. |
| Rules validator | Advisory warnings for incompatible equipment, insufficient resources, action economy and prerequisites. |
| Damage calculator | Min/average/max damage, optional criticals, hit/save probabilities, conditional dice and multi-target totals. |
| Combat history | Local log of rolls, damage, healing, effects, resource changes and turns; optional export. |
| Emote library | Save and copy personal RP emotes and roll templates. |
| Lore encyclopedia | Searchable, versioned reference for official rules and abilities. |
| Feat progression | Track training sessions, teacher, milestones, cooldowns and requirements. |
| Optional polish | Local dice animations, combat sounds, equipment inspector, combat statistics and event-log replay. |

## 4. Movement tracking — detailed design
When the player starts a CRP turn via keybind or UI, record their position and movement allowance. Sample local player coordinates on client ticks and track the path taken, not just displacement. Walking four blocks forward and four back should consume eight movement under a simple path-distance model. The actual metric must follow official CRP grid/diagonal/vertical rules, which are not yet verified. Keep raw samples separate from the rule-specific movement cost calculation. Avoid counting camera rotation, jitter, knockback, server corrections or teleports as normal walking without confirmation. Do not silently discard legitimate movement.

HUD example: `5 / 8 blocks remaining`, segmented movement bar, distance used, warning when over allowance. Start/end turn controls, manual +/- adjustment, undo, pause/resume, and a reason for special adjustments. No automatic movement or hard limit.

World rendering: optional starting-block marker, traveled path, reachable area that shrinks with remaining allowance, crosshair distance, visible-player distance and ability previews. A reachable-area calculation should account for terrain and obstacles if the rules require it; a simple radius is only an approximation. Respect visibility and server policy. Use configurable colors and opacity. Do not reveal hidden entities.

Special cases: Dash, movement buffs/debuffs, difficult terrain, restrained, forced movement, teleportation, spell movement (e.g. Combustion and Backdraft), vertical movement and opportunity attacks. Use manual movement modes or adjustments when classification is uncertain. Dash doubling was an illustrative UI example, not a verified server rule. Verify each mechanic before coding its exact cost.

## 5. Context-aware combat example — Fire Spellblade
My character concept: Infernal Duelist, Sorcerer, Fire attunement, Adamantine Rapier, Boiled Leather, empty offhand. Spellblade occupies two of five feat slots. Other feats are not finalized. Target INT +5 is a proposed endgame goal, not a verified progression path.

Example flow:
1. Start turn; HUD shows available resources and action types.
2. Select Linger in ability book and manually cast/roll/emote.
3. Confirm the spell was used; deduct its verified SP cost and mark action spent.
4. Track Arcane Strike (+1 hit and +1d4 attunement damage on the eligible next melee attack, expires according to rules).
5. Highlight Steelweaver as an eligible bonus action after a qualifying SP-powered action.
6. Show its damage formula and prepare the roll for manual use.
7. Track consumption of Arcane Strike and the restriction on consecutive use of the same triggering spell/weapon ability.

Important: Steelweaver is 1d6 and benefits from Arcane Strike but not weapon properties. Whether Arcane Weapon adds INT damage to Steelweaver is unresolved; do not assume it. Display the verified formula and an explicit configurable ruling if necessary. Parry and other reactions should share the reaction resource. Track the combined AP/SP spending restriction (verify exceptions). Distinguish prepared spells from known spells. Do not infer damage or hit success solely from a generic dice roll.

Illustrative HUD for this build: HP 28/37, AC 13, SP 4/6, AP 2/4, movement 8/8, action and bonus action available, reaction used, Arcane Strike and Bleeding timers. These are sample values, not a live combat state.

## 6. UI and controls
- HUD editor: drag, resize, toggle modules, adjust opacity, save layout.
- Ability cards: icon, name, action type, cost, range, description, damage and copy-roll button.
- Initiative panel: ordered participants, current turn, round, previous/next buttons.
- Character builder: equipment and feat selectors, calculated stats, compatibility warnings and copy combat card.
- Keybinds: open toolkit, start/end turn, toggle movement overlay, open ability book, quick correction. Make configurable and avoid Minecraft conflicts.
- Keep UI readable at different GUI scales; support keyboard navigation where practical.

## 7. Suggested architecture (proposed, not existing code)
- Fabric client entrypoint and version-specific rendering/input/chat adapters.
- Pure Java rules engine separated from Minecraft UI and world access.
- Data-driven JSON definitions with stable IDs, rule source links, version and verification status. Model abilities, costs, triggers, durations, modifiers, restrictions and damage dice.
- CharacterProfile, CombatSession, Participant, TurnState, ResourcePool, StatusInstance, AbilityDefinition, MovementSample, CombatEvent and RuleSet data models.
- Event-based combat state updates with undo/redo or replayable snapshots. Manual edits should be logged.
- Local JSON persistence for profiles, settings and combat history. No external service required. Avoid storing unrelated chat; offer clear/delete/export controls.
- Chat parser as an optional adapter with fixtures from actual server messages; deduplicate events and avoid false positives.
- Unit tests for dice math, action economy, resource changes, turn/round expiration, movement path accounting, manual correction and persistence.

## 8. Development roadmap
### V1 — Combat essentials
Set up project, character profiles, manual stat entry/calculation, combat card generator, configurable HUD, manual resource tracking, start/end combat and turns. Test persistence and undo.
### V2 — Combat intelligence
Initiative, status timers, ability book, chat parser, contextual combo tracking and advisory rules validation. Start with Spellblade as a test case, then expand to all builds.
### V3 — Visual combat
Manual movement tracking, movement trail, range and AOE overlays, special movement adjustments, optional dice animations. Verify official movement rules and server approval first.
### V4 — Complete companion
Combat logs, statistics, replay, feat progression, searchable lore, full rules coverage and optional sound effects.

## 9. Official rule sources to review
- CRP Rules: https://docs.google.com/document/d/1NC8BXXy_nY8aBJF6m2vp_H67me1AXs0MTdKQ09MY9S4/edit
- Arts of War: https://docs.google.com/document/d/1djKnHhfWjN5XSb1Doqr_GGvDC7lmJUEMF78o6_pwebY/edit
- Spellblade tab: https://docs.google.com/document/d/1djKnHhfWjN5XSb1Doqr_GGvDC7lmJUEMF78o6_pwebY/edit?tab=t.l39x8a26vrvt
- Lore Library: https://docs.google.com/document/d/1qWMy2crAxr6fzoi1MsUYHyDy3QyDZG9G_3WTXSHxntg/edit
- Might & Magic FAQ: https://docs.google.com/document/d/1dNEDPOtQjLeQkBEasVHKb2zSFLIM5Y2R7LbIHo8r1d8/edit
- Lore Items: https://docs.google.com/document/d/1yLipFLjFdxR2wcbtXz2xoXRdQmhxZxw_FtcxgeyJwMI/edit
- Runewalking: https://docs.google.com/document/d/1fj4bCqIyUG4N33YoPxg960GYmvjIR5YqxTNSSD2-rKw/edit
- Astrology: https://docs.google.com/document/d/1UVDB1Cx6v2oSwsj7fUt183kgZDeEk7_ShgGUuyGZahM/edit
- Houndsworn: https://docs.google.com/document/d/1SLmNh7p5Pb7xMfuj2P1aik9CogbzyUI078tCSdaKEGE/edit

Read all relevant tabs, not just introductions. Rules can change; keep the ruleset versioned. Earlier discussion identified Runewalking as paused and custom item compatibility as uncertain. Do not encode outdated or disputed rules as settled. If documents cannot be accessed, ask me to provide them.

## 10. First task for the next AI
Use this brief to help me create the actual mod. Confirm the Minecraft version and loader first, then propose the project structure and implement V1 in small testable steps. Prioritize a working in-game HUD and manual combat session before attempting advanced parsing or world overlays. Ask for real chat examples and combat card formatting when implementing those features. This is a design handoff, not existing source code.

0.4.4: Integrated-server Brigadier registration replaces local outgoing command interception. Suggestions for common dice, skills and rp; local host only. Server feedback feeds existing chat parser. No multiplayer command override.
