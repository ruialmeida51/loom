import re,subprocess,sys
fix='--fix' in sys.argv
fs=subprocess.run("git diff --name-only --diff-filter=AMR origin/main -- '*.kt'",shell=True,capture_output=True,text=True).stdout.split()
ops={'getValue','setValue','provideDelegate','invoke','plus','minus','times','div','unaryMinus','contains','get','set','rangeTo','collect','iterator'}
for f in fs:
    s=open(f).read(); body=re.sub(r'^import .*$','',s,flags=re.M)
    code=re.sub(r'"""[\s\S]*?"""','',body)
    bad=[]
    for l in re.findall(r'^import (.+)$',s,re.M):
        n=(l.split(' as ')[-1] if ' as ' in l else l.split('.')[-1]).strip()
        if n in ops or n=='*': continue
        pat=r'(?<![\w.])%s\b'%n if n[0].isupper() else r'\b%s\b'%n
        c=code if n[0].islower() else code
        if not re.search(pat,c): bad.append(l)
        if l in('kotlin.String','kotlin.OptIn','kotlin.Long'): bad.append(l)
    if bad:
        print(f.split('/')[-1],bad)
        if fix:
            for l in set(bad): s=s.replace('import %s\n'%l,'')
            open(f,'w').write(s)
