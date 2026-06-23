# 3D Champion Models — drop your `.glb` files here

The in-game **3D viewer** (tap a champion in **Profile → Champion Collection**) renders a
3D model for that champion's **class**. Put files in this folder named exactly:

```
app/src/main/assets/models/
├─ warrior.glb
├─ mage.glb
├─ ranger.glb
├─ assassin.glb
└─ guardian.glb
```

Only **5 files** are needed — one per class — and every champion reuses its class model.
Until a file exists, the viewer shows a friendly "add a model" placeholder; the rest of the
game is unaffected.

## Where to get FREE 3D models (CC0 / open-source)

All of these are free to use, including commercially:

- **Quaternius** — https://quaternius.com  (huge CC0 character & RPG packs; "Ultimate
  Modular Characters", "RPG Characters". Download glTF/GLB.)
- **Kenney** — https://kenney.nl/assets  (CC0 "Mini Characters", "Blocky Characters".)
- **Poly Pizza** — https://poly.pizza  (search "knight", "wizard", "archer"; filter CC0.)
- **Sketchfab** — https://sketchfab.com  (filter **Downloadable** + license **CC0/CC-BY**;
  download as **glTF (.glb)**. If CC-BY, credit the author in your store listing.)

### How to use them
1. Download a model as **`.glb`** (binary glTF). If you only get `.gltf` + textures, open it in
   the free **Blender** and export as **`.glb`** (File ▸ Export ▸ glTF Binary).
2. Rename it to one of the names above (e.g. a knight → `warrior.glb`).
3. Drop it into this `models/` folder.
4. Rebuild and run — tap a champion in the Collection to see it spin in 3D.

### Tips
- Keep models small (**< 2–3 MB** each) so the app stays light and loads fast.
- Low-poly stylized models look best on phones and match the game's clean style.
- You can swap models any time — just replace the file and rebuild.

## Why a viewer (and not the whole battle in 3D)?
Rendering one model at a time (a viewer) works great inside this Jetpack Compose app.
A *full real-time 3D battlefield* (20 animated characters fighting) needs a dedicated 3D
game engine like **Unity** or **Godot** — that's a separate, much larger project. This viewer
is the clean way to bring real 3D models into the current game.
