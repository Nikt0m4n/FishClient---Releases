# DustClient

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## Seed ore finder

Set a seed with `/seed <long>`, then run `/scan` to list the nearest predicted diamond coordinates within a 16-chunk radius. The closest scanned coordinate is also shown in the HUD. Right Shift opens the ClickGUI.

The scanner reports deterministic candidate placements from Minecraft's chunk random sources. It does not evaluate biome feature ordering, terrain replacement, or exposure, so the results are simulated positions rather than a guarantee of generated ore blocks.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
