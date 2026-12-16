# German Master app icon

The website and Android launcher share a drawn lowercase “ü” with square umlaut dots, an open bowl and a taller right stem on the existing primary blue. `design/app-icon.svg` defines the mark. `tools/generate-app-icons.mjs` generates the Android adaptive foreground and uses Sharp to render the checked-in raster assets. Sharp is an authoring-only dependency that can be supplied as an optional module entry path.

Web assets include SVG and 64px PNG favicons, a 32px ICO fallback for the learner product, a 180px Apple touch icon, 192/512px install icons and a full-background 512px maskable icon. Both web entry points reference the generated assets, and the v2 wordmark displays the source mark. Versioned favicon URLs distinguish the icon from previously cached files.

Android uses normal and round raster icons in five densities, a vector adaptive foreground and the same silhouette for themed monochrome icons. The adaptive foreground is scaled into the central safe region. The generator also writes the Play listing PNG and the matching PNG under the Android app source tree.
