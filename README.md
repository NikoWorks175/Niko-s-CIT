# Niko's CIT

**Version:** 1.0.0+mc26.3-beta.1  
**Minecraft:** 26.3  
**Loader:** Fabric  
**Java:** 25  

A modern, client-side Custom Item Textures (CIT) system inspired by OptiFine CIT and CIT Resewn.  
Resource-pack authors can assign custom textures and models to existing items based on configurable conditions using a clean JSON format.

Niko's CIT does **not** depend on OptiFine and does not require any server-side component.

---

## Features (Beta 1)

| Feature | Status |
|---------|--------|
| Name matching (exact / pattern, case-insensitive) | ✅ |
| Durability percentage matching | ✅ |
| Enchantment matching (min level) | ✅ |
| Multiple conditions (AND) | ✅ |
| Custom models & textures | ✅ |
| Rule priority + pack-order tie-break | ✅ |
| Resource reload support | ✅ |
| Safe error handling | ✅ |
| Match caching | ✅ |

---

## JSON Format

Place rule files at:

```
assets/<namespace>/cit/items/<name>.json
```

### Example

```json
{
  "type": "item",
  "items": [
    "minecraft:diamond_sword"
  ],
  "conditions": {
    "name": {
      "equals": "Excalibur",
      "ignore_case": true
    },
    "durability": {
      "min": 50
    }
  },
  "model": "nikoscit:item/excalibur",
  "texture": "nikoscit:item/excalibur",
  "priority": 10
}
```

### Supported condition keys

- **name**
  - `equals` – exact string match
  - `pattern` – Java regex
  - `ignore_case` – boolean (default `true`)
- **durability**
  - `min` / `max` – remaining durability percentage (0–100)
- **enchantment** / **enchantments**
  - `id` – enchantment identifier (e.g. `minecraft:sharpness`)
  - `min_level` – minimum level (default 1)

All listed conditions must match.  
If both `model` and `texture` are omitted the rule is skipped.

---

## Resource Pack Structure

```
assets/
└── nikoscit/
    ├── cit/
    │   └── items/
    │       └── excalibur.json
    ├── models/
    │   └── item/
    │       └── excalibur.json
    └── textures/
        └── item/
            └── excalibur.png
```

An example resource pack is included in the `example-resource-pack/` directory.

---

## Building

**Requirements**
- Java 25
- Gradle (wrapper included)

```bash
./gradlew clean build
```

The output jar is written to `build/libs/nikoscit-1.0.0+mc26.3-beta.1.jar`.

---

## Architecture

| Class | Responsibility |
|-------|----------------|
| `NikosCIT` | Mod constants & main entrypoint |
| `NikosCITClient` | Client init & reload registration |
| `CITManager` | Active rule set & match entry point |
| `CITLoader` | JSON parsing from resource packs |
| `CITRule` | Single rule data + match logic |
| `CITCondition` | Condition interface |
| `NameCondition` / `DurabilityCondition` / `EnchantmentCondition` | Concrete conditions |
| `CITMatcher` | Priority selection + cache |
| `CITModelResolver` / `CITTextureResolver` | Convenience resolvers |
| `CITResourceReloadListener` | Resource reload hook |
| `CITConfig` | Runtime defaults |

---

## Rendering Integration

The beta includes a mixin skeleton (`ItemModelMixin`) that marks the intended integration point with the 26.3 item-model pipeline.  

Because Minecraft 26.x continues to evolve the rendering layer, the exact injection target must be verified against the decompiled sources of the target version before the mod is used in production.  

The matching and loading systems are fully functional and independent of the final rendering hook.

---

## Compatibility

- **Minecraft:** 26.3  
- **Fabric Loader:** ≥ 0.20.1  
- **Fabric API:** any build for 26.3  
- **Java:** ≥ 25  

Not compatible with Forge, NeoForge, OptiFine or other loaders.

---

## License

AGPL 3.0 – see [LICENSE](LICENSE).

---

## Credits

Inspired by the original OptiFine CIT system and the community work around CIT Resewn.  
Niko's CIT is an independent implementation and does not contain code from those projects.
