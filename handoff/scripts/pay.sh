cd /home/user/loom; export ANDROID_HOME=~/android-sdk
/tmp/claude-0/gw.sh $PWD detekt :shared:features:account:jvmTest :shared:features:expenses:jvmTest :shared:features:home:jvmTest :shared:entrypoint:jvmTest --tests '*PaymentOptionsUiTest*' --tests '*PayWithIban*' --tests '*PayLinks*' --tests '*SafetyAndDetails*' --tests '*BalanceShareText*' --continue > /tmp/claude-0/pay.log 2>&1
echo PAYDONE >> /tmp/claude-0/pay.log
