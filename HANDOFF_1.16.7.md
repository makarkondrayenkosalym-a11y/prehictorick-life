# Prehistoric Survival 1.16.7 handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 build baseline / Java 17.
- Version: 1.16.7.
- Fixed the hunting progression weapon check: the Steel Spear is now accepted for both ordinary and reinforced permits, in line with its late-game recipe and top-tier weapon stats.
- The same shared predicate is used by hasPermit and the requirement message, so the combat gate and displayed missing-equipment explanation cannot disagree.
- No XP, discovery, track, hunt-count, self-defence damage or threat values were changed.
- Documented Visceral: Ragdoll & Gore as an optional modpack companion, not a hard dependency. The README records the author's Forge 1.20.1 / Forge 47.3.10+ requirement and automatic modded-mob / weapon detection; exact classification still needs in-game review with the user's selected versions.
- Validation required: CI build, packaged-JAR inspection and a live hunting-gate test with Steel Spear against at least one reinforced-permit species. Verify Bone / Reinforced / Field Spear progression remains unchanged.
- main remains untouched. Do not merge without explicit user approval.
