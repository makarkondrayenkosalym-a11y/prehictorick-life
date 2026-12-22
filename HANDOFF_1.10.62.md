# Prehistoric Survival 1.10.62 — startup crash hotfix

- Minecraft: 1.20.1
- Forge: 47.2.x
- Java: 17
- Target branch: `main`
- Version: `1.10.62`

## Fixed
- Fixed the fatal startup crash introduced by the one-block field bedroll in 1.10.61.
- Root cause: `BedrollBlock` extended the generic `Block` class but copied the properties from vanilla `Blocks.BROWN_BED`. That object carries bed-specific behavior/state assumptions. During custom block registration, a vanilla bed state predicate attempted to read the `part` property from the new generic block's state, which does not define `BedPart`; Forge aborted registry dispatch.
- The bedroll now uses fresh generic `BlockBehaviour.Properties.of()` and keeps only its explicit durability, wool sound and no-occlusion settings. It no longer borrows stateful properties from a vanilla bed.
- The later missing-registry errors for `prehistoric_survival:bedroll` and `sawhorse` were cascading errors after the first bedroll registration failure, not separate root causes.

## Validation
- Java 17 compile and JAR packaging are checked by GitHub Actions for this main-branch commit.
- The attached player log confirms that the first fatal exception originates at `BedrollBlock.<init>` and the constructor's properties-copy line.
- A live launch with the user's full modpack is not available from this build environment; after replacing the JAR, verify the client reaches the title screen.
