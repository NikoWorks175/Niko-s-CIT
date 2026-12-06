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

1. Search existing Issues to avoid duplicates
2. Make sure you are on the latest version of the mod
3. Confirm the problem is not caused by another mod or an invalid resource pack

When you open a bug report, include:

- Minecraft version
- Fabric Loader version
- Fabric API version
- Niko’s CIT version
- Other relevant mods (if any)
- Steps to reproduce
- Expected behavior
- Actual behavior
- Logs (`logs/latest.log`)
- Screenshots or a minimal resource pack if useful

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
- Whether it should stay client-side only

Keep requests focused. Large ideas can be split into smaller issues.

## Pull requests

### Before you start

1. Open an issue first for larger changes, so we can discuss the design
2. Fork the repository
3. Create a branch from `main`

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

- Keep the mod **client-side only**
- Do not add OptiFine, Forge or NeoForge dependencies
- Prefer small, focused changes
- Keep code readable and documented where useful
- Match the existing package and class structure
- Do not break existing JSON rule compatibility without a strong reason
- Invalid resource pack data must not crash the game

### Commit messages

Use short, clear commits:

```text
Fix CIT reload hanging on invalid JSON
Add durability max condition validation
Update example resource pack format for 26.3
```

### Submitting the pull request

1. Make sure the project builds
2. Test your change in-game when possible
3. Update docs if behavior or format changes
4. Open a pull request against `main`

Your PR description should include:

- What changed
- Why it changed
- How you tested it
- Related issue number, if any (`Fixes #12`)

### Review process

- Maintainers may request changes
- Small focused PRs are easier to review and merge
- Not every PR will be accepted

## Resource pack / JSON format changes

If your PR changes the CIT JSON format:

- Document the new fields in `README.md`
- Update the example resource pack when useful
- Prefer backward-compatible changes
- Log clear warnings for invalid or unsupported data

## What not to do

- Do not copy code from OptiFine or CIT Resewn
- Do not submit generated/minified-only patches with no explanation
- Do not include build outputs (`build/`, `.gradle/`, compiled jars) in PRs
- Do not drive-by reformat the entire codebase

## License

By contributing, you agree that your contributions are licensed under the same license as the project.

## Questions

If you are unsure about something:

- Open a GitHub Discussion, or
- Comment on a related issue

Thanks for helping improve Niko’s CIT.
