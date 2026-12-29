cd /home/user/loom-g2; export ANDROID_HOME=~/android-sdk
python3 tools/audit_project.py > /tmp/claude-0/g2-audit.log 2>&1 & A=$!
/tmp/claude-0/gw.sh $PWD detekt jvmTest :androidApp:assembleDebug :androidApp:compileDebugAndroidTestKotlin :shared:entrypoint:compileKotlinIosSimulatorArm64 -PloomGalleryCapture=true --continue > /tmp/claude-0/g2-full.log 2>&1
wait $A; grep -E "^e:|FAILED|tests completed|BUILD|^/home.*:[0-9]+:" /tmp/claude-0/g2-full.log|sort -u|cut -c1-280|head -30; grep -v PASS /tmp/claude-0/g2-audit.log
