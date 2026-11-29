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

# Audio-only libmpv: no scripting, no network backend, no video output and no
# hardware decoding. gl must be disabled explicitly because its meson option
# defaults to 'enabled' and meson.build errors out when gl is enabled but no
# OpenGL output is found. libass and libplacebo stay: mpv links both
# unconditionally.
meson setup $build --cross-file "$prefix_dir"/crossfile.txt \
	--default-library shared \
	-Diconv=disabled -Dlua=disabled -Dlibcurl=disabled \
	-Dlibavdevice=disabled \
	-Dgl=disabled -Dplain-gl=disabled -Degl=disabled -Degl-android=disabled \
	-Dvulkan=disabled -Dandroid-media-ndk=disabled \
	-Dlibmpv=true -Dcplayer=false \
	-Dmanpage-build=disabled

ninja -C $build -j$cores
if [ -f $build/libmpv.a ]; then
	echo >&2 "Meson fucked up, forcing rebuild."
	$0 clean
	exec $0 build
fi
DESTDIR="$prefix_dir" ninja -C $build install