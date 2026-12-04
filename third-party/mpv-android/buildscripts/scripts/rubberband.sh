#!/bin/bash -e

. ../../include/path.sh

build=_build$ndk_suffix

if [ "$1" == "build" ]; then
	true
elif [ "$1" == "clean" ]; then
	rm -rf $build
	exit 0
else
	exit 255
fi

unset CC CXX # meson wants these unset

# Build Rubber Band Library for Android.
# Uses builtin FFT and resampler (no external dependencies).
# Disables CLI tools, tests, and JNI bindings (not needed for libmpv integration).
meson setup $build --cross-file "$prefix_dir"/crossfile.txt \
	-Dcmdline=disabled \
	-Dtests=disabled \
	-Djni=disabled

ninja -C $build -j$cores
DESTDIR="$prefix_dir" ninja -C $build install