#!/usr/bin/env python3
import re, sys, zipfile, hashlib
from pathlib import Path
ROOT=Path(__file__).resolve().parent.parent
SCOPE=ROOT/'.unlazy/nox-competitor-rebuild'
PRISM=Path.home()/'.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances'

def read(p):
    try:return Path(p).read_text(errors='replace')
    except FileNotFoundError:return ''
def fail(x):print('FAIL:',x);return 1
def req(c,x):
    if not c:raise AssertionError(x)

def baseline_paths():
    out=[]
    for ln in read(SCOPE/'baseline-modules.txt').splitlines():
        if '\t' in ln:out.append(ln.split('\t',1)[1])
    return out

def inventory():
    req((SCOPE/'baseline-modules.txt').is_file(),'baseline snapshot missing')
    lines=[l for l in read(SCOPE/'baseline-modules.txt').splitlines() if '\t' in l]
    req(len(lines)>=150,f'baseline too small {len(lines)}')
    doc=read(ROOT/'research/competitor-rebuild.md')
    for t in ['Anubis','Corz','67Client','.unlazy/dsmp-max/decomp/anubis-beta','CorzClientCRACKED.jar','67ClientCRACKED.jar','feature selection','best-in-class']:
        req(t.lower() in doc.lower(),f'research evidence missing {t}')
    rows=[l for l in doc.splitlines() if l.strip().startswith('|') and '---' not in l]
    req(len(rows)>=20,f'feature evidence matrix too thin {len(rows)}')
    print('inventory verification passed')

def purge():
    missing=[]
    for rel in baseline_paths():
        if (ROOT/rel).exists():missing.append(rel)
    req(not missing,'old baseline module source files still present: '+', '.join(missing[:12]))
    mm=read(ROOT/'src/main/java/dev/noxclient/module/ModuleManager.java')
    oldnames=[l.split('\t',1)[0] for l in read(SCOPE/'baseline-modules.txt').splitlines() if '\t' in l]
    # Same conceptual names may exist in a rewrite, but exact old classes must not be registered.
    oldclasses={Path(p).stem for p in baseline_paths()}
    regs=re.findall(r'reg\(new\s+(?:dev\.noxclient\.module\.)?([A-Za-z0-9_]+)\(',mm)
    bad=sorted(oldclasses.intersection(regs))
    req(not bad,'old module classes still registered: '+', '.join(bad[:20]))
    print('purge verification passed')

def module_sources():
    mm=read(ROOT/'src/main/java/dev/noxclient/module/ModuleManager.java')
    regs=re.findall(r'reg\(new\s+(?:dev\.noxclient\.module\.)?([A-Za-z0-9_.]+)\(',mm)
    req(14<=len(regs)<=40,f'new module registration count outside curated range: {len(regs)}')
    missing=[]
    for cls in regs:
        simple=cls.split('.')[-1]
        hits=list((ROOT/'src/main/java/dev/noxclient/module').rglob(simple+'.java'))
        if not hits:missing.append(simple)
    req(not missing,'registered source missing: '+', '.join(missing))
    plan=read(SCOPE/'PLAN.md')
    for name in ['Combat','Movement','Render','DonutSMP','Automation']:
        req(name.lower() in plan.lower(),f'plan lacks {name} coverage')
    print('module source verification passed')

def movesafety():
    bad=[]
    for f in (ROOT/'src/main/java').rglob('*.java'):
        rel=f.relative_to(ROOT).as_posix()
        text=re.sub(r'/\*.*?\*/','',f.read_text(errors='replace'),flags=re.S)
        text=re.sub(r'//[^\n]*','',text)
        if 'new ServerboundMovePlayerPacket' in text or ('ServerboundMovePlayerPacket.' in text and '.send(' in text):
            if not (rel.endswith('util/MoveGuard.java') or rel.endswith('mixin/MovePacketMixin.java')):bad.append(rel)
    req(not bad,'direct move packets outside MoveGuard: '+', '.join(bad[:8]))
    print('move safety verification passed')

def build():
    jar=ROOT/'build/libs/nox-0.2.0-beta.jar'
    req(jar.exists(),'built jar missing')
    with zipfile.ZipFile(jar) as z:req(z.testzip() is None,'jar corrupt')
    doc=read(SCOPE/'build-evidence.txt')
    req('gradle build' in doc and '0 errors' in doc,'build/doctor evidence missing')
    print('build verification passed')

def deploy():
    doc=read(SCOPE/'deploy-evidence.txt')
    req('bash tools/devloop.sh' in doc and 'sha match: True' in doc,'deploy evidence incomplete')
    jar=ROOT/'build/libs/nox-0.2.0-beta.jar'
    inst=PRISM/'NOX(1)/minecraft/mods'/jar.name
    req(inst.exists(),'deployed jar missing')
    sh=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
    req(sh(jar)==sh(inst),'built/deployed sha mismatch')
    print('deploy verification passed')

def live():
    d=SCOPE/'live'
    for n in ['state.txt','mods.txt','gui.txt']:
        req(len(read(d/n))>20,f'live {n} thin')
    shots=list(d.glob('*.png'))
    valid=0
    for p in shots:
        b=p.read_bytes()
        if len(b)>20000 and b.startswith(b'\x89PNG\r\n\x1a\n') and b.endswith(b'\0\0\0\0IEND\xaeB`\x82'):valid+=1
    req(valid>=1,'no valid live png')
    print('live verification passed')

def main():
    if len(sys.argv)!=2:print('usage: verify_competitor_rebuild.py <gate>');return 2
    fn={'inventory':inventory,'purge':purge,'modules':module_sources,'movesafety':movesafety,'build':build,'deploy':deploy,'live':live}.get(sys.argv[1])
    if not fn:print('unknown gate');return 2
    try:fn();return 0
    except Exception as e:return fail(str(e))
if __name__=='__main__':sys.exit(main())
