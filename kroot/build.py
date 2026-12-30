#!/usr/bin/env python3
# حاسبة كروت النت: بيبني index.html من src ويحدث version.json — python3 build.py 1.4
import base64,json,sys,os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
j=json.load(open('version.json')) if os.path.exists('version.json') else {'version':'1.3','apk':4,'win':4}
if len(sys.argv)>1:j['version']=sys.argv[1]
b=lambda p:base64.b64encode(open(p,'rb').read()).decode()
U={'arabic':'U+0600-06FF,U+0750-077F,U+FB50-FDFF,U+FE70-FEFC','latin':'U+0000-00FF,U+2000-206F,U+2212'}
css=''.join(f"@font-face{{font-family:Cairo;font-weight:{w};unicode-range:{U[k]};src:url(data:font/woff2;base64,{b(f'src/fonts/cairo-{k}-{w}-normal.woff2')}) format('woff2')}}\n" for k in U for w in(500,700,900))
s=open('src/index.src.html').read()
for k,v in(('/*FONT*/',css),('/*LOGO*/','data:image/png;base64,'+b('src/logo.png')),('/*VER*/',j['version'])):
    assert k in s,k
    s=s.replace(k,v)
open('index.html','w').write(s);json.dump(j,open('version.json','w'))
