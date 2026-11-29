#!/usr/bin/env python3
import re,sys,zipfile,hashlib
from pathlib import Path
ROOT=Path(__file__).resolve().parent.parent
SCOPE=ROOT/'.unlazy/nox-prestige-merge'
DL=Path.home()/'Downloads/clients'

def read(p):
    try:return Path(p).read_text(errors='replace')
    except FileNotFoundError:return ''
def fail(x):print('FAIL:',x);return 1
def req(c,x):
    if not c:raise AssertionError(x)

def inventory():
    jar=DL/'prestige-0.1.0.jar'; src=DL/'OpenPrestige-main.zip'
    req(jar.exists() and src.exists(),'prestige artifacts missing')
    req(zipfile.ZipFile(jar).testzip() is None,'prestige jar corrupt')
    doc=read(ROOT/'research/prestige-0.1.0.md')
    for t in ['prestige-0.1.0.jar','OpenPrestige-main.zip','121','Module count','Mace','Spear','Auto Totem','manifest_live.json']:
        req(t.lower() in doc.lower(),f'research missing {t}')
    rows=[l for l in doc.splitlines() if l.startswith('|')]
    req(len(rows)>=140,f'prestige matrix too thin {len(rows)}')
    print('inventory verification passed')

def plan():
    doc=read(SCOPE/'PLAN.md')
    for t in ['Prestige','DonutSMP','AutoTotem','Mace','Shield','AntiTrap','Target','Reject']:
        req(t.lower() in doc.lower(),f'plan missing {t}')
    print('plan verification passed')

def modules():
    mm=read(ROOT/'src/main/java/dev/noxclient/module/ModuleManager.java')
    regs=re.findall(r'reg\(new\s+([A-Za-z0-9_.]+)\(',mm)
    for n in ['MaceKit','ShieldGuard','TrapFilter','PearlSense','ThreatTotem','QuickRefill']:
        req(any(x.endswith(n) for x in regs),f'missing prestige-derived {n}')
    plan=read(SCOPE/'PLAN.md')
    req('PRESTIGE-IMPLEMENTED' in plan,'implementation markers missing')
    print('module verification passed')

def final():
    req('0 errors' in read(SCOPE/'build-evidence.txt'),'build evidence missing')
    req('sha match: True' in read(SCOPE/'deploy-evidence.txt'),'deploy evidence missing')
    req((SCOPE/'live/final.png').exists(),'live png missing')
    doc=read(SCOPE/'live/state.txt')
    req('screen=' in doc,'live state missing')
    print('final verification passed')

def main():
    if len(sys.argv)!=2:return 2
    fn={'inventory':inventory,'plan':plan,'modules':modules,'final':final}.get(sys.argv[1])
    if not fn:return 2
    try:fn();return 0
    except Exception as e:return fail(str(e))
if __name__=='__main__':sys.exit(main())
