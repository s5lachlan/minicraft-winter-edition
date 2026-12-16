# Minicraft+ Winter Edition

![Minicraft+](minicraft-winter-edition-logo.png)

Minicraft+ Winter Edition is a modification of Minicraft+ Revived, with the goal of making the game feel colder and more harsh. The base of this project is Minicraft+ which is an overhaul mod of Minicraft, a game made by Markus Persson, better known as **Notch** in the Ludum Dare 22 contest.

My primary inspirations for creating this mod are Don't Starve and a game on the Minecraft Diamondfire server called "The Northern Reaches" which was a game about surviving in the cold harsh winter.

Check the [releases](https://github.com/s5lachlan/minicraft-winter-edition/releases) page to download the latest
version, or older versions.

## The cold harsh winter is here

Ever since the Air Wizard was defeated, the lands were peaceful, until one of his relatives took his place. Now the whole world is frozen over, and a new adventure awaits.

## Roadmap

- [X] Winter ambience
- [X] Snow instead of grass
- [X] Ability to shovel snow
- [X] Snowy trees
- [X] Winter-styled enemies
- [X] OpenAL Sound System with Ogg Vorbis support
- [X] Add ice that can be mined into water
- [X] Water freezes back into ice
- [X] Disable acorns, trees are now no longer renewable, break them wisely
- [X] Days are now shorter, evenings are longer.
- [ ] Add crafting descriptions
- [ ] Add tool hotbar keys or a last item used key
- [ ] Add a yeti monster that spawns rarely on the overworld and does tons of damage
- [ ] Adjust Enemy HP as they die really easily
- [ ] Remove old version checks and set version to 1.0.0
- [ ] Create Ice Equipment, like an Ice Bow maybe.
- [ ] Remove white tutorial text which is hard to see
- [X] Add pebbles on the ground instead of flowers, kill all the flowers because they can't even survive here
- [X] Add sticks on the ground for you to pick up
- [X] Add snowballs, an arrow like projectile that can be crafted from snow that does 1 damage.
- [X] Create pebble adze which allows you to hit stuff like your hand normally would, and then make your hand do 0 dmg by default
- [ ] Add polar bears which are a food source that fights back if you attack it
- [ ] Add penguins that fight back when you attack it and make them lay or drop eggs maybe like in Dont Starve
- [ ] Make passive mobs attack you
- [ ] Remove passive mobs like cows and pigs that wouldn't survive in this climate
- [ ] Make farming impossible due to the climate
- [ ] Stepping on ice lowers your temperature greatly
- [ ] Swimming in water lowers your temperature greatly
- [ ] Add some festive items like candy canes that greatly replenish health but are dungeon loot, presents, etc, but do not go overboard on them
- [ ] Add Ghosts like in Dont Starve where if you die you become a ghost and get to spectate your world
- [ ] Add snowmen and make them hard to craft, you need to shovel snow and then use a loom to craft a top-hat out of black wool, you also need a carrot which can be a rare dungeon drop maybe, and some pebbles for eyes and mouth.
- [ ] Add campfires that help warm you up and turn ice and snow into water
- [ ] Add a thirst meter and add the ability to dig up snow and turn it into water or drink water from a wooden cup, etc
- [ ] Add/edit books to explain what's going on, e.g Antidious becomes a survival log about the harsh cold
- [ ] Convert the air wizard into the ice wizard. Have the story be that the Ice Wizard has frozen the entire world, killing most life and making survival a pain
- [ ] Temperature bar that decreases if you aren't near a campfire or source of warmth and other temperature mechanics
- [ ] Snowing overlay effect. Could draw a semi transparent white instead of something annoying
- [X] Redo repository media to match Winter theme
- [X] Remove world themes
- [ ] Custom Logo utilizing the original font

## System Prerequisites

The game only supports Windows, MacOS and Linux. Furthermore, newer platform versions are required for controllers.

For Java, you may check out [system requirements for Java](https://www.java.com/en/download/help/sysreq.html).

## Getting the game and run the game

Head over [releases](https://github.com/s5lachlan/minicraft-winter-edition/releases) and find the latest version of
Minicraft+ Winter Edition.
There, you can find an file called `minicraft_winter_plus.jar`. Click the file, and after you have downloaded the file, you
must double-click the file in downloads folder to open it.
You must first confirm that you have [Java](https://www.java.com/en/download/) (at least version 8) installed on your
computer.

## How to build/run in development

Because this project uses a build tool called gradle it is very easy to build or run the project from the source code.

1. Download the source code by clicking the green code button, and download it as a ZIP.
2. Extract the contents of the folder.
3. Open command prompt and enter `cd <folder_location>`, this will open the folder in the command prompt.
4. Type `gradlew run` or `gradlew build` to run or build the program. This might take some time. If on unix, add "./" to
   the front. If on Windows using an IDE or Windows Powershell, add ".\" to the front.
    1. If you built the project, the jar file is found in `build/libs`
    2. If you get an error screaming that you're missing java. You need
       to [set up](https://confluence.atlassian.com/doc/setting-the-java_home-variable-in-windows-8895.html) your
       JAVA_HOME environment variable, or download a JDK if you haven't already.
