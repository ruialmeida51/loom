/tmp/claude-0/gw.sh /home/user/loom-box :shared:games:buttonbox:jvmTest detekt --continue -i > /tmp/claude-0/box.log 2>&1
grep -E "^e: |e: file|FAILED|^BUILD|AssertionError|careful:|limited:|careless|bottomless:|^ {4}[0-9]+ par" /tmp/claude-0/box.log | cut -c1-700
