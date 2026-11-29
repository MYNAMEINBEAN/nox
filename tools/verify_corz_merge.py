#!/usr/bin/env python3
import re,sys,zipfile,hashlib
from pathlib import Path
ROOT=Path(__file__).resolve().parent.parent
SCOPE=ROOT/'.unlazy/nox-corz-merge'
PRISM=Path.home()/'.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances'

def read(p):
    try:return Path(p).read_text(errors='replace')
    except FileNotFoundError:return ''
def fail(x):print('FAIL:',x);return 1
def req(c,x):
    if not c:raise AssertionError(x)

def inventory():
    jar=Path.home()/'Downloads/CorzClientCrackedBYM4 (1).jar'
    req(jar.exists(),'corz 2.0.3 artifact missing')
    with zipfile.ZipFile(jar) as z:req(z.testzip() is None,'corz jar corrupt')
    doc=read(ROOT/'research/corz-2.0.3.md')
    for t in ['149 modules','AutoBuilder','auto_auction_flipper','silent_home','config-policy.json','corz-module-ids.properties','ACTOR','RISKY','GUARD']:
        req(t.lower() in doc.lower(),f'research missing {t}')
    rows=[l for l in doc.splitlines() if l.startswith('| `')]
    req(len(rows)>=140,f'corz inventory too thin {len(rows)}')
    print('inventory verification passed')

def plan():
    doc=read(SCOPE/'PLAN.md')
    for t in ['SchematicBuilder','SilentHome','ChestSeller','XpGrinder','AutoMiner','HuntScanner','CombatKit','MarketHunter','Reject','AutoAuctionFlipper']:
        req(t.lower() in doc.lower(),f'plan missing {t}')
    req('CORZ-IMPLEMENTED' in doc,'implementation markers missing')
    print('plan verification passed')

def modules():
    mm=read(ROOT/'src/main/java/dev/noxclient/module/ModuleManager.java')
    regs=re.findall(r'reg\(new\s+([A-Za-z0-9_.]+)\(',mm)
    for n in ['SchematicBuilder','SilentHome','ChestSeller','XpGrinder','AutoMiner','HuntScanner','CombatKit','MarketHunter']:
        req(any(x.endswith(n) for x in regs),f'missing corz-derived {n}')
    for n in regs:
        simple=n.split('.')[-1]
        req(list((ROOT/'src/main/java/dev/noxclient/module').rglob(simple+'.java')),f'missing source {simple}')
    req(14<=len(regs)<=40,f'registration count outside curated range {len(regs)}')
    print('module verification passed')

def movesafety():
    bad=[]
    for f in (ROOT/'src/main/java/dev/noxclient/module/competitor').glob('*.java'):
        text=re.sub(r'/\*.*?\*/','',f.read_text(errors='replace'),flags=re.S)
        text=re.sub(r'//[^\n]*','',text)
        if 'ServerboundMovePlayerPacket' in text:bad.append(f.name)
    req(not bad,'direct move packets in competitor modules: '+', '.join(bad))
    print('move safety verification passed')

def final():
    req('gradle build' in read(SCOPE/'build-evidence.txt') and '0 errors' in read(SCOPE/'build-evidence.txt'),'build evidence missing')
    req('bash tools/devloop.sh' in read(SCOPE/'deploy-evidence.txt') and 'sha match: True' in read(SCOPE/'deploy-evidence.txt'),'deploy evidence missing')
    jar=ROOT/'build/libs/nox-0.2.0-beta.jar'
    inst=PRISM/'NOX(1)/minecraft/mods'/jar.name
    req(jar.exists() and inst.exists(),'jar or deployed jar missing')
    sh=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
    req(sh(jar)==sh(inst),'built/deployed sha mismatch')
    req(len(read(SCOPE/'live/state.txt'))>20,'live state thin')
    req(len(read(SCOPE/'live/mods.txt'))>20,'live mods thin')
    pngs=list((SCOPE/'live').glob('*.png'))
    ok=0
    for p in pngs:
        b=p.read_bytes()
        if len(b)>20000 and b.startswith(b'\x89PNG\r\n\x1a\n'):ok+=1
    req(ok>=1,'live png missing/invalid')
    print('final verification passed')

def main():
    if len(sys.argv)!=2:return 2
    fn={'inventory':inventory,'plan':plan,'modules':modules,'movesafety':movesafety,'final':final}.get(sys.argv[1])
    if not fn:return 2
    try:fn();return 0
    except Exception as e:return fail(str(e))
if __name__=='__main__':sys.exit(main())
