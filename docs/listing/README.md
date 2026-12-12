# MapWallProof alpha.1 listing kit

Draft material, not submitted. [English-first and Russian copy](MAPWALLPROOF.md) ·
[Separate 400×400 avatar](mapwallproof-avatar-400.png) ·
[Genuine EAST-wall audit screenshot](mapwallproof-alpha1-east-audit.png)

**GitHub:** [v0.1.0-alpha.1](https://github.com/Beykus-Y/MapWallProof/releases/tag/v0.1.0-alpha.1) ·
[MapWallProof-0.1.0+26.4.jar](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/MapWallProof-0.1.0+26.4.jar) ·
[SHA256SUMS.txt](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/SHA256SUMS.txt)

For a future CurseForge listing subject to approval, use the exact verified
JAR as **Alpha**, tag Fabric / Minecraft Java 26.4, declare Fabric API required,
select MIT, and keep external download links out of the platform description.
No app or Rewards approval is claimed. See the [official moderation policy](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies)
and [submission guide](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project).

## Release evidence and screenshot

Alpha.1 resolves to `67af0a81a41be19a2409031a2b79e5e3ea09403b`; the
unchanged internal mod version is `0.1.0+26.4`.
[Build and product checks](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903021482)
and [real client CI](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903109580)
passed at that commit. The real client audited a 2×2 EAST-facing wall with
three observed empty frames and one unknown cell; the same-save disconnect
and reopen checked corner ownership. There was no remote-server test.
The NORTH fixture for tracked map IDs, rotation and duplicate warning
was added after the release tag; it is not alpha.1 client-test evidence.

Suggested caption: “A 2×2 EAST-facing fixture reports three observed
empty frames and one unknown cell. Unknown does not mean absent.”
The included 854×480 PNG is byte-for-byte `mapwallproof_east_audit.png`
from [the exact alpha.1 client diagnostics](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903109580/artifacts/16584693360),
SHA-256 `7080a01975327d2920d6cc63b91054f989f90ee4715b5ea1c95d0b338e4b8195`.
Only the filename changed. The capture includes vanilla Minecraft artwork;
it is not represented as MIT-licensed artwork of this project.

## Avatar source

Derived only from the [128×128 project icon](../../src/main/resources/assets/mapwallproof/icon.png),
Git blob `bf07a546ecee8908fe0b646ea7c791ef431f08ae); see [NOTICE](../../NOTICE.md)
and [MIT LICENSE](../../LICENSE). Apply nearest-neighbor 3× scaling (384×384)
and center on a neutral opaque 400×400 square, with 8 pixels of placement margin.
No outside art. The avatar is not a gameplay image.

```python
from PIL import Image

source = Image.open("src/main/resources/assets/mapwallproof/icon.png").convert("RGBA")
assert source.size == (128, 128)
canvas = Image.new("RGBA", (400, 400), "#192327")
canvas.alpha_composite(source.resize((384, 384), Image.Resampling.NEAREST), (8, 8))
canvas.convert("RGB").save("docs/listing/mapwallproof-avatar-400.png", optimize=True)
```
