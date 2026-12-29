exec(open('/tmp/claude-0/w.py').read())
import glob,subprocess
C='/home/user/loom-cat/'
TAB={}
for m in('catrunner','sockmatch','buttonbox','common','duststorm'):
    for f in glob.glob(C+f'shared/games/{m}/src/common*/**/*.kt',recursive=True):
        for i in re.findall(r'^import (\S+)$',open(f).read(),re.M):
            if '.catrunner.' in i or '.generated.' in i or '.sockmatch.' in i or '.buttonbox.' in i or '.duststorm.' in i: continue
            TAB.setdefault(i.split('.')[-1],set()).add(i)
for f in glob.glob(C+'shared/games/common/src/commonMain/**/*.kt',recursive=True):
    t=open(f).read(); pk=re.search(r'^package (\S+)',t,re.M).group(1)
    for m in re.finditer(r'^(?:data |enum |sealed |abstract |const )*(?:class|interface|object|fun|val)\s+(?:[\w<>?]+\.)?(\w+)',t,re.M): TAB.setdefault(m.group(1),set()).add(pk+'.'+m.group(1))
TAB['Path']={'androidx.compose.ui.graphics.Path'}; TAB['PathFillType']={'androidx.compose.ui.graphics.PathFillType'}
SKIP={'getValue','setValue','state','fish','title','text','update','next','items','translate','run'}
WANT={'Offset':'androidx.compose.ui.geometry.Offset','Rect':'androidx.compose.ui.geometry.Rect','Text':'androidx.compose.material3.Text','items':None}
def done2():
    global IDX
    IDX={}; index()
    for f,pk,body,imp in PEND:
        code=re.sub(r'"(?:[^"\\\n]|\\.)*"',lambda m:' '.join(re.findall(r'\$\{([^}]*)\}|\$(\w+)',m.group(0)) and [' '.join(x) for x in re.findall(r'\$\{([^}]*)\}|\$(\w+)',m.group(0))]),re.sub(r'""".*?"""','',re.sub(r'//.*|/\*[\s\S]*?\*/','',body),flags=re.S))
        im=set(imp); own=set(re.findall(r'(?:fun|class|object|interface|val|var) (?:[\w<>?]+\.)?(\w+)',code))
        for k,n in re.findall(r'Res\.(string|plurals|array)\.(\w+)',code): im|={PK+'generated.resources.Res',PK+'generated.resources.'+n}
        if re.search(r'va[lr] \w+(?:: [\w<>?]+)? by ',code): im.add('androidx.compose.runtime.getValue')
        if re.search(r'var \w+(?:: [\w<>?]+)? by ',code): im.add('androidx.compose.runtime.setValue')
        bare=set(re.findall(r'(?<![.\w])([A-Za-z]\w*)',code)); dot=set(re.findall(r'(?<=\.)([a-z]\w*)',code)); called=set(re.findall(r'(\w+)\s*(?:<[^>(]*>)?[({]',code)); refs=set(re.findall(r'::(\w+)',code))
        named=set(re.findall(r'(\w+) = ',code))
        for w in bare|dot:
            if w in own or w in SKIP: continue
            if w in STD and w in bare: im.add(STD[w]); continue
            if w in IDX:
                if pk in IDX[w]: continue
                if len(IDX[w])==1 and (w[0].isupper() or w in called or w in refs or (w in dot or w in bare) and w in PROPS): im.add(next(iter(IDX[w]))+'.'+w)
                continue
            if w in TAB and (w[0].isupper() and w in bare or w[0].islower() and (w in called or w in refs or w in('dp','sp') )):
                c={x for x in TAB[w] if not x.startswith(pk+'.'+w)}
                if len(c)>1:
                    c2={x for x in c if x==WANT.get(w)}
                    c=c2 or c
                    if len(c)>1: print('?',os.path.basename(f),w,c); continue
                im|=c
        t='package '+pk+'\n\n'+(''.join('import '+i+'\n' for i in sorted(im))+'\n' if im else '')+body.strip('\n')+'\n'
        open(f,'w').write(t)
PROPS=set()
