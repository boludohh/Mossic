# mpv-android (vendored build scripts)

## Origin

This directory contains a source snapshot of the **mpv-android** project supplied
by the maintainer. The upstream repository URL and the exact commit of the
snapshot still need to be recorded here.

Only the parts that Mossic reuses are vendored. Nothing in this directory is
compiled by the app module.

## License

The mpv-android code is distributed under the MIT license. See `LICENSE`.
The copyright and permission notice must be preserved in all copies or
substantial portions of the software, including derived copies.

This license covers the mpv-android code only. It does **not** cover mpv, FFmpeg
or any other dependency fetched by the build scripts. Those components keep
their own licenses:

- `third-party/mpv-0.42.0` is GPLv2+ by default (`Copyright`, `LICENSE.GPL`).
- FFmpeg is built with `--enable-gpl --enable-version3`, which makes the
  resulting binaries GPLv3.
- The remaining dependencies are fetched by `buildscripts/include/download-deps.sh`
  at the versions pinned in `buildscripts/include/depinfo.sh`.

Mossic itself is GPL-3.0, which is compatible with the combination above.

## Layout