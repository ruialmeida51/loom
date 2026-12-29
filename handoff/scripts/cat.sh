/tmp/claude-0/gw.sh /home/user/loom-cat :shared:games:catrunner:jvmTest detekt --continue -i "$@" > /tmp/claude-0/cat.log 2>&1
grep -E "^e: |e: file|FAILED|^BUILD|AssertionError|stops at|Level [0-9]+|/home.*:[0-9]+:[0-9]+:" /tmp/claude-0/cat.log | sed 's#file:///home/user/loom-cat/shared/games/catrunner/src/##;s#kotlin/com/eyther/lumbridge/games/##' | cut -c1-260 | sort -u | head -60
