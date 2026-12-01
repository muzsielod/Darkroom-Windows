# Darkroom for Windows

Darkroom develops full-resolution JPEG and supported RAW photos into new
film-inspired JPEGs, without changing the originals. It is optimized for the
Sony A7 (ILCE-7) and also supports JPEGs and RAW files from other cameras,
depending on their format and encoding.

Drag photos into the app, choose a film for the whole batch or individual
photos, and adjust film settings before developing. Custom `.film` profiles
can be shared with the Darkroom camera app.

See [desktop/README.md](desktop/README.md) for installation, supported formats,
film sharing, build instructions and licenses.

## Disclaimer

**Development status and validation.** Darkroom for Windows is a work in progress. JPEG and RAW decoding, camera-specific metadata handling, colour rendering, profile compatibility, and performance vary with file format, camera model, decoder, Windows version, and hardware. Automated tests and successful builds do not validate every camera or image-processing workflow. Film profiles are creative simulations, not calibrated film emulations.

**Photo and system safety.** Test with copies of photographs and retain untouched originals and backups. Verify the selected input files, output location, metadata, dimensions, and rendered results before using or distributing exports. Unsupported or unusual RAW files may fail or decode differently; memory use and processing time can vary substantially with image size.

**No warranty or liability.** This software is provided “AS IS”, without warranties or guarantees of any kind. To the fullest extent permitted by applicable law, the author and contributors disclaim responsibility and liability for loss or damage arising from installation, use, misuse, failure, or inability to operate, including damage to computers, storage devices, source photographs, exported images, metadata, or other products. Nothing in this notice excludes liability that cannot lawfully be excluded.

**Reuse and licensing.** This repository's existing `LICENSE` remains in force. Reuse, modification, and redistribution must comply with it and with all bundled decoder, JPEG-library, runtime, and other third-party licenses and notices. Review the notices under `desktop/vendor` and preserve the applicable attributions.
