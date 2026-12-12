# Custom HitColor (Fabric, Minecraft 26.2)

Client-side. Pick the hit flash colour for players/mobs and for armor, each switchable on/off.

Open the menu with **H** (rebindable) or `/hitcolor`.

## Build without installing anything (GitHub)
1. Create a new repository on github.com.
2. Upload the *contents* of this folder, including the hidden `.github` folder.
   If `.github` does not upload, use "Add file > Create new file", name it
   `.github/workflows/build.yml` and paste that file's text.
3. Open the Actions tab, wait for "build" to turn green, open the run and
   download `custom-hitcolor-mod`. Unzip it to get the .jar.

## Build on your PC
Install JDK 25, then double-click `build.bat` (Mac/Linux: `./gradlew build`).
The jar is in `build/libs`.

## Install
Put the jar and Fabric API (26.2 version) into `.minecraft/mods`.

## Credit
The armor flash technique follows Extended HitColor by xkzuto (MIT). Its licence notice:

MIT License

Copyright (c) 2026 xkzuto

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
