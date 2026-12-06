# How to Contribute

Thanks for your interest in contributing to **Niko’s CIT**.  
This document explains how to report issues, suggest features and submit pull requests.

## Code of Conduct

Be respectful and constructive.  
Harassment, spam or bad-faith behavior will not be tolerated.

## Ways to contribute

- Report bugs
- Suggest features or improvements
- Improve documentation
- Submit code fixes or new features
- Test builds and resource packs

## Reporting bugs

Before opening a new issue:

1. Search existing Issues to avoid duplicates.
2. Make sure you are using the latest version of the mod.
3. Confirm the problem is not caused by another mod or an invalid resource pack.

When opening a bug report, include:

- Minecraft version
- Fabric Loader version
- Fabric API version
- Niko’s CIT version
- Other relevant mods (if any)
- Steps to reproduce
- Expected behavior
- Actual behavior
- Logs (`logs/latest.log`)
- Screenshots or a minimal resource pack, if useful

Use a clear title, for example:

```text
[Bug] CIT rules not loaded after resource pack reload on 26.3
```

## Feature requests

Feature requests are welcome.

Please describe:

- What you want
- Why it is useful
- How you expect it to work
- Whether it should remain client-side only

Keep requests focused. Large ideas can be split into smaller issues.

## Pull requests

### Before you start

1. Open an issue first for larger changes, so we can discuss the design.
2. Fork the repository.
3. Create a branch from `main`.

Suggested branch names:

```text
fix/rule-loading
feat/armor-support
docs/readme-update
```

### Development setup

Requirements:

- Java 25
- Minecraft 26.3
- Fabric Loader / Fabric API matching the project

Build:

```bash
./gradlew clean build
```

### Coding guidelines

- Keep the mod **client-side only**.
- Do not add OptiFine, Forge or NeoForge dependencies.
- Prefer small, focused changes.
- Keep code readable and documented where useful.
- Match the existing package and class structure.
- Do not break existing JSON rule compatibility without a strong reason.
- Invalid resource pack data must not crash the game.

### Commit messages

Use short, clear commits:

```text
Fix CIT reload hanging on invalid JSON
Add durability max condition validation
Update example resource pack format for 26.3
```

### Submitting the pull request

1. Make sure the project builds.
2. Test your change in-game when possible.
3. Update documentation if behavior or format changes.
4. Open a pull request against `main`.

Your PR description should include:

- What changed
- Why it changed
- How you tested it
- Related issue number, if any (`Fixes #12`)

### Review process

- Maintainers may request changes.
- Small, focused PRs are easier to review and merge.
- Not every PR will be accepted.

## Resource pack / JSON format changes

If your PR changes the CIT JSON format:

- Document the new fields in `README.md`.
- Update the example resource pack when useful.
- Prefer backward-compatible changes.
- Log clear warnings for invalid or unsupported data.

## Resources

The following resources can help contributors set up their development environment and learn Java and Fabric modding.

### Java

- [Java Downloads (Oracle)](https://www.oracle.com/java/technologies/downloads/)
- [Eclipse Temurin (OpenJDK)](https://adoptium.net/)
- [Java Documentation](https://docs.oracle.com/en/java/)
- [dev.java – Learn Java](https://dev.java/learn/)

### Fabric

- [Fabric Website](https://fabricmc.net/)
- [Fabric Documentation](https://docs.fabricmc.net/)
- [Fabric Wiki](https://wiki.fabricmc.net/)
- [Fabric API – GitHub](https://github.com/FabricMC/fabric)
- [Fabric Loom – GitHub](https://github.com/FabricMC/fabric-loom)

### Learning Java and Fabric Modding

- [The Java Tutorials](https://dev.java/learn/)
- [W3Schools – Java Tutorial](https://www.w3schools.com/java/)
- [Fabric Documentation – Developer Guides](https://docs.fabricmc.net/develop/)
- [Fabric Example Mod](https://github.com/FabricMC/fabric-example-mod)
- [Minecraft Wiki – Resource Packs](https://minecraft.wiki/w/Resource_pack)

### Development Tools

- [Visual Studio Code](https://code.visualstudio.com/)
- [Gradle Documentation](https://docs.gradle.org/current/userguide/userguide.html)
- [Git Documentation](https://git-scm.com/doc)
- [GitHub Desktop](https://desktop.github.com/)

>[!IMPORTANT]
>Niko’s CIT targets Java 25 and Minecraft 26.3. Always check the project's development configuration before choosing a Java version or Fabric dependency.

## What not to do

- Do not copy code from OptiFine or CIT Resewn.
- Do not submit generated/minified-only patches with no explanation.
- Do not include build outputs (`build/`, `.gradle/`, compiled JARs) in PRs.
- Do not perform drive-by reformatting of the entire codebase.

## License

By contributing, you agree that your contributions are licensed under the same license as the project.

## Questions

If you are unsure about something:

- Open a GitHub Discussion
- Comment on a related issue

Thanks for helping improve Niko’s CIT.
