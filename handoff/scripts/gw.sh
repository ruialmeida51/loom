#!/bin/bash
# one build at a time on this machine; usage: gw.sh <checkout> <gradle args…>
export ANDROID_HOME=~/android-sdk; cd "$1"; shift
exec 9>/tmp/claude-0/gradle.lock; flock 9
big=$(ps -eo rss,args | awk '/GradleDaemo[n]/{if($1>m)m=$1}END{print int(m/1024)}')
[ "${big:-0}" -gt 6000 ] && ./gradlew --stop >/dev/null 2>&1 9>&-
./gradlew "$@" 9>&-
