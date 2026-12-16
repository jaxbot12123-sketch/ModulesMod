# Cherry HUD (Minecraft 1.21.11 Fabric)

A semi-transparent dark gray and light-pink cherry blossom HUD & utility mod template for Minecraft **1.21.11** using **Fabric**.

## How to Build in GitHub (Browser Only)

1. Create a new repository on GitHub (or upload the contents of this zip into a new repo).
2. Upload all files and folders from this zip into the repository root (`build.gradle`, `gradle.properties`, `settings.gradle`, `.github/workflows/build.yml`, `src/...`).
3. Go to the **Actions** tab in your GitHub repository and run the **Build Fabric Mod** workflow (or push a commit to `main`).
4. Once the workflow succeeds, open the completed run and download the built `.jar` artifact from **Artifacts** (found in `build/libs/`).

> **Note:** Because Minecraft `1.21.11` uses split render-state classes (`LivingEntityRenderState`, `ItemEntityRenderState`, `OrderedRenderCommandQueue`, `CameraRenderState`), double-check exact method signatures against your `yarn_mappings` build if you expand the visual/entity mixins.
