# Stonecutter Fabric template
## Setup
1. Review the supported Minecraft versions in `settings.gradle.kts`.
   For new entries, add `versions/.../gradle.properties` with the same keys as other versions.
2. Change `mod.group`, `mod.id` and `mod.name` properties in `gradle.properties`.
3. Rename `com.example` package in `src/main/java`.
4. Rename `src/main/resources/template.mixins.json` to use your mod's id.
5. Review the `LICENSE` file. 
   See the [license decision diagram](https://docs.codeberg.org/getting-started/licensing/#license-decision-diagram) for common options.
6. Review `src/main/resources/fabric.mod.json` to have up-to-date properties.

## Usage
- Use `"Set active project to ..."` Gradle tasks to update the Minecraft version
  available in `src/` classes.
- Use `buildAndCollect` Gradle task to store mod releases in `build/libs/`.
- Enable `mod-publish-plugin` in `stonecutter.gradle.kts` and `build.gradle.kts`
  and the corresponding code blocks to publish releases to Modrinth and Curseforge.
- Enable `maven-publish` in `build.gradle.kts` and the corresponding code block
  to publish releases to a personal maven repository.

## Use it from JitPack
Pick the tag for your Minecraft version, `<mod version>-mc<Minecraft version>`:
```groovy
repositories {
    maven { url = "https://jitpack.io" }
}

dependencies {
    modImplementation "com.github.hotpad100c:ryansrenderingkit:2.2.0-mc1.21.11"
    // Minecraft 26.1 and newer: implementation instead of modImplementation
}
```
The first request for a tag makes JitPack build it, which can take several minutes.

To release: set `mod.version`, commit, then run `scripts/jitpack_tags.sh` (every version) or
`scripts/jitpack_tags.sh 1.21.11 26.3` (only these), and push the tags it prints.

## Draw a shape on its own
Text, item, block and entity shapes are normally drawn together with vanilla's objects. Give one a `DrawScope` to have
it drawn and flushed on its own, with your code around the draw:
```java
text.setDrawScope((shape, draw) -> {
    pushMyState();
    try {
        draw.run();
    } finally {
        popMyState();
    }
});
item.setDrawScope(DrawScope.DIRECT); // on its own, no extra state
item.setDrawScope(null);             // back to the default
```
- It runs on the render thread. Not calling `draw` skips the shape. If it throws, the shape is skipped and the first error is logged.
- Works for every shape in `RenderLayer.OBJECTS`, custom ones included; line and triangle shapes throw `IllegalArgumentException`.
- The shape is not sorted with vanilla's translucent objects.
- When exactly it is drawn differs between Minecraft versions; only "after opaque terrain" is certain.
- Each shape is flushed separately, so using it on many shapes is slow.
- Since 1.21.5 the render pipeline decides blending, depth and so on, so changing GL state in it mostly does nothing, and on 26.2 and newer GL must not be called. Use it to switch passes or output targets.
- On 26.2 and newer it runs at the end of the main pass, where `SubmitFrame.collector()` is `null`: a custom shape has to draw into its own `SubmitNodeStorage` and render that itself, as the built-in ones do.

## Useful links
- [Stonecutter beginner's guide](https://stonecutter.kikugie.dev/wiki/start/): *spoiler: you* ***need*** *to understand how it works!*
- [Fabric Discord server](https://discord.gg/v6v4pMv): for mod development help.
- [Stonecutter Discord server](https://discord.kikugie.dev/): for Stonecutter and Gradle help.
- [How To Ask Questions - the guide](http://www.catb.org/esr/faqs/smart-questions.html): also in [video form](https://www.youtube.com/results?search_query=How+To+Ask+Questions+The+Smart+Way).
