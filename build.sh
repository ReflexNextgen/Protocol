#!/bin/bash
set -e
cd "$(dirname "$0")"
mkdir -p build/jars/via build/jars/teavm build/jars/tool build/netty build/shim build/classes build/over/reflex/via build/tool build/meta/META-INF/services build/via

VIA=https://repo.viaversion.com/com/viaversion
MAVEN=https://repo.maven.apache.org/maven2
TEAVM=0.17.1

get() {
	[ -f "$2" ] || curl -fsSL "$1" -o "$2"
}

get $VIA/viaversion-common/5.13.2/viaversion-common-5.13.2.jar build/jars/via/viaversion.jar
get $VIA/viabackwards-common/5.13.2/viabackwards-common-5.13.2.jar build/jars/via/viabackwards.jar
get $VIA/viarewind-common/4.2.1/viarewind-common-4.2.1.jar build/jars/via/viarewind.jar
get $MAVEN/com/google/guava/guava/33.8.0-jre/guava-33.8.0-jre.jar build/jars/guava.jar

teavm() {
	get $MAVEN/org/teavm/teavm-$2/$TEAVM/teavm-$2-$TEAVM.jar build/jars/$1/teavm-$2.jar
}

SHARED="core extension-apis extension-spi extension-spi-util interop metaprogramming-api relocated-libs-asm relocated-libs-asm-analysis relocated-libs-asm-commons relocated-libs-asm-tree relocated-libs-asm-util relocated-libs-hppc relocated-libs-rhino"
for name in $SHARED tooling; do
	teavm tool $name
done
for name in $SHARED classlib jso jso-apis jso-impl metaprogramming-impl platform; do
	teavm teavm $name
done
get $MAVEN/commons-cli/commons-cli/1.11.0/commons-cli-1.11.0.jar build/jars/tool/commons-cli.jar
get $MAVEN/com/jcraft/jzlib/1.1.3/jzlib-1.1.3.jar build/jars/teavm/jzlib.jar
get $MAVEN/joda-time/joda-time/2.12.2/joda-time-2.12.2.jar build/jars/teavm/joda-time.jar

unzip -Z1 build/jars/teavm/teavm-classlib.jar > build/classlib.txt
for jar in viaversion viabackwards viarewind; do
	unzip -Z1 build/jars/via/$jar.jar
done | grep '^assets/.*[^/]$' | grep -v config.yml | sort -u > build/over/reflex/via/resources.txt
echo reflex.via.Resources > build/meta/META-INF/services/org.teavm.classlib.ResourceSupplier

ALL="build/netty:build/jars/via/*:build/jars/guava.jar:build/jars/teavm/*"
javac --release 17 -nowarn -encoding UTF-8 -d build/netty $(find bridge/io -name "*.java")
javac --release 17 -nowarn -encoding UTF-8 -d build/shim $(find shim -name "*.java")
javac --release 17 -nowarn -encoding UTF-8 -proc:none -d build/classes -cp "$ALL" bridge/reflex/via/*.java
javac --release 17 -nowarn -encoding UTF-8 -proc:none -d build/over -cp "$ALL" over/*.java
javac -nowarn -encoding UTF-8 -d build/tool -cp "build/jars/tool/*" tool/*.java

java -cp "build/tool:build/jars/tool/*" Transform build/via-in.jar build/over build/classes build/netty build/jars/via/viaversion.jar build/jars/via/viabackwards.jar build/jars/via/viarewind.jar build/jars/guava.jar
java -Xmx4G -cp "build/tool:build/jars/tool/*" Compile build/via-in.jar:build/over:build/meta:build/jars/teavm release
cp build/via.js via.js
