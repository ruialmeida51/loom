import re,os
B='/home/user/loom-cat/shared/games/catrunner/src/'
P='kotlin/com/eyther/lumbridge/games/catrunner/'
PK='com.eyther.lumbridge.games.catrunner.'
IDX={}
def index():
    import glob
    for f in glob.glob(B+'common*/'+P+'**/*.kt',recursive=True):
        t=open(f).read(); pk=re.search(r'^package (\S+)',t,re.M).group(1)
        for m in re.finditer(r'^(?:internal |data |enum |sealed |abstract |const )*(?:class|interface|object|fun|val)\s+(?:[\w<>?]+\.)?(\w+)',t,re.M):
            if pk.startswith(PK) : IDX.setdefault(m.group(1),set()).add(pk)
STD={n:'kotlin.math.'+n for n in('abs','hypot','exp','sin','min','max','floor')}
STD.update(Dice='com.eyther.lumbridge.games.common.domain.chance.Dice',Test='kotlin.test.Test',assertTrue='kotlin.test.assertTrue',assertEquals='kotlin.test.assertEquals')
def new(path,body,root='commonMain',imp=()):
    f=B+root+'/'+P+path; os.makedirs(os.path.dirname(f),exist_ok=True)
    pk=PK+os.path.dirname(path).replace('/','.')
    open(f,'w').write('package '+pk+'\n\n'+body.strip('\n')+'\n')
    PEND.append((f,pk,body,set(imp)))
PEND=[]
def done():
    index()
    for f,pk,body,imp in PEND:
        code=re.sub(r'"(?:[^"\\\n]|\\.)*"','',re.sub(r'""".*?"""','',re.sub(r'//.*|/\*[\s\S]*?\*/','',body),flags=re.S))
        im=set(imp)
        for w in set(re.findall(r'(?<![.\w])([A-Za-z]\w*)',code))|set(re.findall(r'\.([a-z]\w*)',code)):
            if w in STD and re.search(r'(?<![.\w])%s\b'%w,code): im.add(STD[w])
            elif w in IDX and pk not in IDX[w] and len(IDX[w])==1 and not re.search(r'(fun|val|var|class) %s\b(?!\.)'%w,code) :
                if w[0].isupper() or re.search(r'(?<![\w])%s\('%w,code) : im.add(next(iter(IDX[w]))+'.'+w)
        t='package '+pk+'\n\n'+(''.join('import '+i+'\n' for i in sorted(im))+'\n' if im else '')+body.strip('\n')+'\n'
        open(f,'w').write(t)
