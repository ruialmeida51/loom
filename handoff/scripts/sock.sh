/tmp/claude-0/gw.sh /home/user/loom-box :shared:games:sockmatch:jvmTest detekt --continue -i > /tmp/claude-0/sock.log 2>&1
grep -E "^e: |e: file|FAILED|^BUILD|AssertionError|Short line|full lines|Endless:" /tmp/claude-0/sock.log | cut -c1-400
