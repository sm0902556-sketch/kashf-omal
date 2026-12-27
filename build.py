#!/usr/bin/env python3
# بيبني index.html من src ويحدّث version.json — python3 build.py 1.1 "وصف التعديل"
import base64,json,sys,os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
v=json.load(open('version.json'))['version'] if len(sys.argv)<2 else sys.argv[1]
f=lambda n:base64.b64encode(open(f'src/fonts/alexandria-{n}-wght-normal.woff2','rb').read()).decode()
css=''.join(f"@font-face{{font-family:Alexandria;font-weight:100 900;src:url(data:font/woff2;base64,{f(n)}) format('woff2');unicode-range:{r}}}" for n,r in(('arabic','U+0600-06FF,U+0750-077F,U+FB50-FDFF,U+FE70-FEFF'),('latin','U+0000-00FF,U+2000-206F')))
s=open('src/index.src.html').read().replace('/*FONT*/',css).replace('/*VER*/',v).replace('/*APK*/',open('android/version.txt').read().strip())
open('index.html','w').write(s)
if len(sys.argv)>1: json.dump({'version':v,'notes':sys.argv[2:]},open('version.json','w'),ensure_ascii=False)
