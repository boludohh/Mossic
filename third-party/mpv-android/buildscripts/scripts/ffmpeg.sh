#!/bin/bash -e

. ../../include/path.sh

if [ "$1" == "build" ]; then
	true
elif [ "$1" == "clean" ]; then
	rm -rf _build$ndk_suffix
	exit 0
else
	exit 255
fi

mkdir -p _build$ndk_suffix
cd _build$ndk_suffix

cpu=armv7-a
[[ "$ndk_triple" == "aarch64"* ]] && cpu=armv8-a
[[ "$ndk_triple" == "x86_64"* ]] && cpu=generic
[[ "$ndk_triple" == "i686"* ]] && cpu="i686 --disable-asm"

cpuflags=
[[ "$ndk_triple" == "arm"* ]] && cpuflags="$cpuflags -mfpu=neon -mcpu=cortex-a8"

# Mossic is an audio-only player: MpvPlayerAdapter sets vo=null, video=no and
# audio-display=no, and the JNI bridge under app/src/main/jni has no video
# renderer. Every audio decoder, demuxer, parser and audio filter this FFmpeg
# provides is kept, because libmpv was chosen for its decoding coverage and the
# indexing whitelist in core/audio is meant to be removed later. Only video-only
# components are dropped.
#
# The video lists are derived from FFmpeg's own sources instead of being
# hard-coded, so they stay correct when the pinned FFmpeg revision changes.
# Decoder names are intersected with the decoders declared in allcodecs.c, so an
# unknown name can never reach configure. Missing a name only leaves a larger
# library; it can never remove an audio format.
video_codecs=$(awk '
	/\.type[[:space:]]*=[[:space:]]*AVMEDIA_TYPE_VIDEO/ { is_video = 1 }
	/\.name[[:space:]]*=/ {
		if (is_video && match($0, /"[^"]+"/))
			print substr($0, RSTART + 1, RLENGTH - 2)
		is_video = 0
	}
' ../libavcodec/codec_desc.c | sort -u)

all_decoders=$(grep -o 'ff_[a-zA-Z0-9_]*_decoder' ../libavcodec/allcodecs.c |
	sed 's/^ff_//; s/_decoder$//' | sort -u)

video_decoders=$(comm -12 <(printf '%s\n' "$video_codecs") <(printf '%s\n' "$all_decoders") |
	paste -sd, -)

# libavfilter prefixes video filters, sources and sinks with ff_vf_, ff_vsrc_
# and ff_vsink_. The audio ones (ff_af_, ff_asrc_, ff_asink_) are left enabled.
video_filters=$(grep -o 'ff_\(vf\|vsrc\|vsink\)_[a-zA-Z0-9_]*' ../libavfilter/allfilters.c |
	sed 's/^ff_\(vf\|vsrc\|vsink\)_//' | sort -u | paste -sd, -)

echo "Video decoders disabled: ${video_decoders:-NONE (check codec_desc.c parsing)}"
echo "Video filters disabled: ${video_filters:-NONE (check allfilters.c parsing)}"

args=(
	--target-os=android --enable-cross-compile
	--cross-prefix=$ndk_triple- --cc=$CC --pkg-config=pkg-config --nm=llvm-nm
	--arch=${ndk_triple%%-*} --cpu=$cpu
	--extra-cflags="-I$prefix_dir/include $cpuflags" --extra-ldflags="-L$prefix_dir/lib"

	--disable-static --enable-shared --enable-{gpl,version3}
	--disable-{stripping,doc,programs}
	--disable-vulkan

	# JNI is not a video feature and must survive the audio-only trim. It is the
	# JavaVM registry of libavcodec (av_jni_set_java_vm / av_jni_get_java_vm).
	# mpv reads that registry from misc/jni.c to attach its own threads, so
	# without CONFIG_JNI the getter is a stub that always returns NULL, every
	# JNI-based audio output fails with "No Java virtual machine has been
	# registered", and mpv silently falls back to another audio output.
	--enable-jni

	# Dropped compared to the previous build: MediaCodec hardware video,
	# dav1d (AV1), libxml2 (DASH) and mbedtls (TLS). Encoders, muxers and devices
	# stay disabled because mpv only decodes here, and hwaccels are video-only.
	--disable-{encoders,muxers,devices,hwaccels}
)

if [ -n "$video_decoders" ]; then
	args+=(--disable-decoder="$video_decoders")
fi
if [ -n "$video_filters" ]; then
	args+=(--disable-filter="$video_filters")
fi

../configure "${args[@]}"

make -j$cores
make DESTDIR="$prefix_dir" install