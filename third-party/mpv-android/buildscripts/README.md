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

```
third-party/mpv-android/
├── LICENSE
├── README.md
└── buildscripts/    # copied verbatim from the mpv-android snapshot
```

`buildscripts/deps`, `buildscripts/prefix` and `buildscripts/sdk` are generated
by the CI workflow and are not part of the snapshot.

## How the native libraries are built

The workflow `.github/workflows/build-native.yml` builds `libmpv` and the FFmpeg
shared libraries for `arm64-v8a` and `armeabi-v7a`, then publishes them as
artifacts. It does not run Gradle and does not touch the app module.

The workflow deliberately does not call `scripts/mpv-android.sh`, because that
script also builds and signs the upstream Android application. Only
`buildall.sh --arch <arch> mpv` is used.

The mpv source is always taken from `third-party/mpv-0.42.0`, never cloned from
upstream, so the version stays pinned.

## Local modifications

None in this directory so far. The build scripts are kept verbatim so that the
first build uses the configuration that upstream actually tests.

The JNI bridge that Mossic derives from mpv-android lives separately and will
document its own modifications.

## Outstanding compliance work

Distributing an APK that contains GPLv2+/GPLv3 binaries requires offering the
corresponding source for every linked component, not only for mpv. The mechanism
(mirrored sources, a source archive published with each release, or a written
offer with exact versions and URLs) has not been decided yet and must be resolved
before publishing a release build.