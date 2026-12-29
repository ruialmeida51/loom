"""imps.py dir... : adds missing imports for the game's own top level names, removes unused, sorts."""
import re,sys,glob,os
root=sys.argv[1]; game=sys.argv[2]; low=set(sys.argv[3].split(',')) if len(sys.argv)>3 else set()
base=f'/home/user/loom/shared/games/{game}/src'
idx={}
for r in [base+'/commonMain','/home/user/loom/shared/games/common/src/commonMain']:
    for f in glob.glob(r+'/**/*.kt',recursive=True):
        t=open(f).read(); pk=re.search(r'^package (\S+)',t,re.M).group(1)
        for m in re.finditer(r'^(?:@\w+(?:\([^)]*\))?\s+)*(?:public |internal |abstract |open |sealed |data |enum |const |inline |suspend |operator |value |@Composable\s+)*(?:class|interface|object|fun|val|var)\s+(?:<[^>]*>\s*)?(?:[\w<>?, *]+\.)?(\w+)',t,re.M):
            line=t[m.start():m.end()]
            if 'private' in line: continue
            st=t.rfind('\n',0,m.start())+1
            if t[st:m.start()].strip(): continue
            idx.setdefault(m.group(1),set()).add(pk)
for f in glob.glob(root+'/**/*.kt',recursive=True) if os.path.isdir(root) else [root]:
    t=open(f).read(); pk=re.search(r'^package (\S+)',t,re.M).group(1)
    imps=re.findall(r'^import (\S+)(?: as (\w+))?$',t,re.M)
    body=re.sub(r'^(package|import) .*$','',t,flags=re.M); code=re.sub(r'//.*|/\*.*?\*/','',body,flags=re.S if False else 0)
    code=re.sub(r'/\*.*?\*/','',code,flags=re.S); code=re.sub(r'"(?:[^"\\$]|\\.)*"','""',code)
    words=set(re.findall(r'\w+',code)); local=set(re.findall(r'(?:class|interface|object|fun|val|var)\s+(?:<[^>]*>\s*)?(?:[\w<>?, *]+\.)?(\w+)',code))
    have={(a or i.split('.')[-1]) for i,a in imps}
    allw=set(re.findall(r'\w+',body))
    keep=[(i,a) for i,a in imps if (a or i.split('.')[-1]) in allw or i.split('.')[-1] in('getValue','setValue','provideDelegate')]
    new=[]
    for w in words-have-local:
        ps=idx.get(w)
        if w[0].islower() and w not in low: continue
        if not ps or pk in ps or len(ps)>1: continue
        new.append((next(iter(ps))+'.'+w,''))
    if set(keep)==set(imps) and not new: continue
    lines=sorted({'import '+i+(f' as {a}' if a else '') for i,a in keep+new})
    t2=re.sub(r'^import .*\n','',t,flags=re.M)
    head,rest=re.split(r'^package \S+\n',t2,maxsplit=1,flags=re.M) if False else ('',t2.split('\n',1)[1])
    t2='package '+pk+'\n\n'+'\n'.join(lines)+'\n\n'+rest.lstrip('\n') if lines else 'package '+pk+'\n\n'+rest.lstrip('\n')
    open(f,'w').write(t2); print(os.path.basename(f),'+',[n[0].split('.')[-1] for n in new],'-',[i.split('.')[-1] for i,a in imps if (i,a) not in keep])
