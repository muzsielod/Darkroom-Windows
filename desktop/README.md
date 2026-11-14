# Darkroom for Windows

The Windows app develops full-resolution JPEGs and supported camera RAW files into
new JPEGs. It is optimized for the Sony A7 (ILCE-7) and also supports JPEGs and
RAW files from other cameras, depending on their format and encoding. It uses
the camera app's film engine, defaults and `.film` parser. Original files are
never modified or overwritten.

The 26 built-in looks are starting points inspired by film stocks, not
calibrated reproductions. They can be refined as better references become
available.

## Use

Extract the complete `Darkroom-Windows.zip` folder and open `Darkroom\Darkroom.exe`.
No Java installation is required for the packaged app. Drag JPEG or RAW photos
onto the list, or use **Add photos**. Choose a film for each row, or select a
film and click **Apply to all**. Choose an existing output folder and click
**Develop**. Existing output names are preserved by adding a number.
Built-in and custom films are listed together alphabetically by name, ignoring
case; equal names are ordered consistently by name and film ID.

**Auto white balance for all** applies the checkbox's setting to the current
batch and photos added later. Each photo's **Auto white balance** checkbox can
then override it. The option starts off each time the app opens and is applied
before the film look. Changing film does not reset it.

For RAW files, the decoder estimates white balance from the sensor data instead
of using the camera's white balance. For JPEGs, Darkroom estimates and corrects
color cast from the rendered image; it cannot recover the original RAW data or
clipped colors. Automatic estimates can be inaccurate for strongly colored or
unusual scenes, so leave it off if you prefer the original rendering.

The executable and window use the red Darkroom camera icon. To create a shortcut
with that icon, run **Create desktop shortcut.cmd** in the extracted Darkroom
folder, then right-click the shortcut to pin it to Start or the taskbar. If you
previously pinned an older copy, close Darkroom, unpin the old shortcut and pin
the new one instead. Windows may cache an older icon; signing out and back in
can refresh it. Keep the extracted app folder in place so the shortcut and its
icon continue to work.

Select one or more photos using the same film and click **Film settings** to
adjust highlight tone, shadow tone, grain, detail, halation, contrast, saturation
and highlight rolloff. The dialog starts with the first selected photo's settings
and applies changes to every selected photo. Use Ctrl+A to select the whole batch.
Changing a photo's film or using **Apply to all** resets those photos to the
selected film's defaults. Settings are kept for the current queue, not saved
between app launches.

The included dcraw decoder handles Sony A7 ARW and many older RAW files; supported
file extensions are ARW, DNG, NEF, CR2 and RAF. Support depends on the camera and
the individual RAW encoding, and newer cameras and CR3 files are not guaranteed.
Failures are shown per file; they do not stop the remaining batch. The decoder uses
camera white balance and produces an 8-bit RGB image before Darkroom's film effect.
It decodes sensor data, not the embedded JPEG preview. RAW rendering differs from
the camera JPEG because demosaicing, white balance, tone and picture-style
processing differ. Desktop JPEG decoding, halation sampling, grain seed and JPEG
encoding can also differ from camera output.

JPEG EXIF orientation is applied to output pixels; RAW orientation is handled by
dcraw. JPEG output preserves selected capture and GPS EXIF fields from JPEG input,
normalizes orientation, and records the film and slider settings in its metadata.
Camera-specific EXIF, thumbnails and other metadata are not copied. RAW input's
EXIF is not copied, but the output contains a JPEG comment with the film settings.
The film ID is included in the output filename. Date imprint is not applied on
the PC; camera watching and camera controls do not apply to the desktop.

## Share films with the camera

The built-in profiles come from the pinned shared snapshot described below.
Choose **Custom film folder** to load `.film` files from a
folder on the PC. A custom file with the same filename/ID as a built-in replaces it.
Copy the same `.film` file to `Darkroom/films` on the camera card to use it there.
Camera-specific white balance and Creative Style linking are not applied to PC
files. Film settings initially use each profile's defaults on the PC; saved
camera sliders are not transferred. Invalid profiles are reported rather than
silently skipped.
The shared parser supports the camera app's channel mixing, shadow/highlight
saturation, colored grain, and halation color and radius profile parameters.

### Maintaining the shared snapshot

The camera repository is the intended upstream for shared film changes. This
repository retains an in-tree snapshot of `FilmLook.java`, `DevelopSettings.java`,
`FilmStock.java`, `JpegExif.java` and every built-in `.film` file. `desktop/shared-film.json`
records its exact source commit and SHA-256 for each file (UTF-8 text with CRLF
normalized to LF). The Windows build rejects changed, missing or extra profiles
and changed shared code. The checked-in snapshot means clean checkouts and CI
do not need private cross-repository credentials or Git history to build.

The manifest identifies the camera repository commit containing the shared
pure-Java `FilmStock.read` parser. Android-specific loading remains in the
camera app's `FilmCatalog`.

To update, fetch the original camera repository into this Windows checkout,
select and review an exact commit containing the shared pure-Java parser, then
run:

```powershell
git fetch https://github.com/muzsielod/Darkroom.git <camera-branch>
.\desktop\update-shared-film.ps1 -Commit <full-40-character-commit>
git diff
```

The update script requires the selected commit locally, verifies the existing
snapshot, extracts the shared files, rejects an Android-dependent parser, and
updates the manifest. Review the commit's provenance and the complete diff,
run the Windows tests and the camera's tests, then commit the snapshot and
manifest together. Land Windows-origin shared changes in the camera project
first; don't maintain independent changes in both copies. Checking for newer
camera commits and applying updates is manual: the pin prevents unnoticed
local drift but does not automatically alert maintainers to upstream changes.
The packaged source archive includes the snapshot and these scripts.

## Build on Windows

Use a Windows x64 JDK 17 with `jpackage`. Download these pinned archives:

- dcraw Windows binary: <https://github.com/ncruces/dcraw/releases/download/v9.28.9-win/dcraw-windows.zip>
- dcraw source: <https://github.com/ncruces/dcraw/archive/37c3179fba556dbc53b14ac171a2d70d47b3fa1f.zip>
- libjpeg-turbo source: <https://github.com/libjpeg-turbo/libjpeg-turbo/archive/refs/tags/3.0.3.zip>

Run `desktop\build.ps1 -Jdk <jdk-folder> -DecoderZip <dcraw.zip>
-DcrawSourceZip <dcraw-source.zip> -JpegSourceZip <libjpeg-source.zip>
-Output <new-output-folder>`. Optionally add `-RawSample <Sony-ILCE-7-ARW>` to
exercise a full-resolution RAW decode. The output folder must not already exist.
The build checks archive SHA-256 values, runs desktop tests, and produces a
portable app image and ZIP.

## Licenses

Darkroom is GPL-2.0-or-later; its source and license are included with the app.
The bundled dcraw Windows build is from ncruces/dcraw v9.28.9-win, commit
`37c3179fba556dbc53b14ac171a2d70d47b3fa1f`. Its GPL-2.0-or-later source and
license are included in `dcraw-source.zip`. Its bundled libjpeg-turbo 3.0.3
library and its notices and source are included in `libjpeg-turbo-source.zip`.
The bundled Java runtime includes its own legal notices in the runtime image.
