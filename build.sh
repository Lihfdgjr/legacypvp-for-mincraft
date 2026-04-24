#!/usr/bin/env bash
# Manual build for environments without Maven. Downloads paper-api + its
# transitive deps once, then compiles + packages the plugin jar.
#
# Requires: JDK 21+, curl, bash. Re-run any time.

set -e
cd "$(dirname "$0")"

PAPER_VER="26.1.2.build.19-alpha"
ADV_VER="4.26.1"
OUT="target/LegacyPvp-1.0.0.jar"

mkdir -p .build/classes .build/lib target
[ -z "$JAVA_HOME" ] && JAVA_HOME="$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.home/{print $2; exit}')"
JAR="$JAVA_HOME/bin/jar"
JAVAC="$JAVA_HOME/bin/javac"
command -v "$JAVAC" >/dev/null 2>&1 || JAVAC="javac"
command -v "$JAR"   >/dev/null 2>&1 || JAR="jar"

fetch() {
    local url="$1" out="$2"
    [ -f "$out" ] && return 0
    echo "  fetching $(basename "$out")"
    curl -sSLf -o "$out" "$url"
}

echo "==> downloading dependencies"
fetch "https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/${PAPER_VER}/paper-api-${PAPER_VER}.jar" \
      ".build/lib/paper-api.jar"
for a in adventure-api adventure-key adventure-text-minimessage adventure-text-serializer-plain \
         adventure-text-serializer-legacy adventure-text-serializer-gson adventure-text-logger-slf4j; do
    fetch "https://repo1.maven.org/maven2/net/kyori/${a}/${ADV_VER}/${a}-${ADV_VER}.jar" ".build/lib/${a}.jar"
done
fetch "https://repo1.maven.org/maven2/org/jspecify/jspecify/1.0.0/jspecify-1.0.0.jar"                       ".build/lib/jspecify.jar"
fetch "https://repo1.maven.org/maven2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.jar"              ".build/lib/annotations.jar"
fetch "https://repo1.maven.org/maven2/org/checkerframework/checker-qual/3.49.2/checker-qual-3.49.2.jar"     ".build/lib/checker-qual.jar"
fetch "https://repo1.maven.org/maven2/com/google/guava/guava/33.5.0-jre/guava-33.5.0-jre.jar"               ".build/lib/guava.jar"
fetch "https://repo1.maven.org/maven2/com/google/guava/failureaccess/1.0.2/failureaccess-1.0.2.jar"         ".build/lib/failureaccess.jar"
fetch "https://repo1.maven.org/maven2/net/md-5/bungeecord-chat/1.21-R0.2/bungeecord-chat-1.21-R0.2.jar"     ".build/lib/bungeecord-chat.jar"
fetch "https://repo1.maven.org/maven2/net/kyori/examination-api/1.3.0/examination-api-1.3.0.jar"            ".build/lib/examination-api.jar"

echo "==> compiling"
rm -rf .build/classes target
mkdir -p .build/classes target
find src/main/java -name "*.java" > .build/sources.txt
CP=$(ls .build/lib/*.jar | tr '\n' ';')
"$JAVAC" -encoding UTF-8 -J-Duser.language=en -d .build/classes -cp "$CP" --release 21 @.build/sources.txt

echo "==> packaging"
cp -r src/main/resources/* .build/classes/
( cd .build/classes && "$JAR" cf "../../${OUT}" . )

echo
echo "built: ${OUT}"
ls -la "${OUT}"
