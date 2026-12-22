# Minicraft+ Winter Edition

![Minicraft+](minicraft-winter-edition-logo.png)

Minicraft+ Winter Edition is a modification of Minicraft+ Revived, with the goal of making the game feel colder and more harsh. The base of this project is Minicraft+ which is an overhaul mod of Minicraft, a game made by Markus Persson, better known as **Notch** in the Ludum Dare 22 contest.

My primary inspirations for creating this mod are Don't Starve and a game on the Minecraft Diamondfire server called ["The Northern Reaches"](https://www.youtube.com/watch?v=jVWoMGKw8xk) which was a game about surviving in the cold harsh winter. I aim to create something like The Northern Reaches but with an objective, some way of beating the game rather than endless survival.

Check the [releases](https://github.com/s5lachlan/minicraft-winter-edition/releases) page to download the latest
version, or older versions.

**There currently are no released versions, if you compile from latest, there may be bugs. Wait until the mod's 1.0.0 release**

## The cold harsh winter is here

Ever since the Air Wizard was defeated, the lands were peaceful, until one of his relatives took his place. Now the whole world is frozen over, and a new adventure awaits.

## Notable features

- Full winter reskin, the world is snowy and cold, trees are snowy, water is iced over
- OpenAL Sound System with .ogg file support
- Music/ambience has been added to the game
- You can shovel snow and craft snowballs
- You can no longer punch trees and rocks with your bare hands, you now need an [Adze](https://en.wikipedia.org/wiki/Adze)
- Days are now shorter, evenings are longer
- Trees are no longer renewable, break them wisely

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
