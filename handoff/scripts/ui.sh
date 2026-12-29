#!/bin/bash
# ui.sh <checkout> <Class>... : UI test classes, short failures
c=$1; shift; rm -f $c/shared/entrypoint/build/test-results/jvmTest/*.xml; a=(); for x in "$@"; do a+=(--tests "*.$x"); done
cd $c; bash /tmp/claude-0/gw.sh $c :shared:entrypoint:jvmTest "${a[@]}" --continue -q > /tmp/claude-0/ui-$(basename $c).log 2>&1; echo "exit $?"
grep -E "^e: " /tmp/claude-0/ui-$(basename $c).log | sed 's#file:///home/user/[^/]*/shared/.*/##' | head -30
python3 - <<P
import glob,xml.etree.ElementTree as E,os
for f in sorted(glob.glob('$c/shared/entrypoint/build/test-results/jvmTest/*.xml')):
    r=E.parse(f).getroot()
    for t in r.iter('testcase'):
        for x in t.findall('failure'):
            m=(x.get('message') or '')[:420]; l=[k.strip() for k in (x.text or '').split('\n') if 'com.eyther.lumbridge.app' in k and 'Test.kt' in k][:2]
            print('FAIL',t.get('classname').split('.')[-1],t.get('name'),'\n  ',m.replace('\n',' | '),'\n  ',l)
P
