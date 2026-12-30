const {_android:A}=require('playwright-core'),{execSync}=require('child_process'),fs=require('fs');
const sh=c=>{try{return execSync('adb '+c,{encoding:'utf8',maxBuffer:5e7})}catch(e){return 'ERR '+e.message}},zz=ms=>new Promise(r=>setTimeout(r,ms));
const top=()=>(sh('shell dumpsys activity activities').match(/(?:topResumedActivity|mResumedActivity)[^\n]*/)||[''])[0].trim();
fs.mkdirSync('shots',{recursive:true});const shot=n=>execSync(`adb exec-out screencap -p > shots/${n}.png`),log=(...a)=>console.log('RESULT',...a);
(async()=>{let bad=0;const ok=(n,c,x='')=>{if(!c)bad++;log(c?'PASS':'FAIL',n,x)};
 // التحديث فوق النسخة القديمة بنفس المفتاح
 log('release install',sh('install kroot/kroot-net.apk').trim());sh('shell am start -W -n com.msaeed.kroot/.MainActivity');await zz(9000);shot('0-release');ok('release runs',/kroot/.test(top()),top());sh('uninstall com.msaeed.kroot');
 log('install',sh('install kroot-test/kroot-debug.apk').trim());sh('logcat -c');sh('shell am start -W -n com.msaeed.kroot/.MainActivity');await zz(9000);
 const [d]=await A.devices();let g=await(await d.webView({pkg:'com.msaeed.kroot'},{timeout:60000})).page();g.setDefaultTimeout(15000);
 const js=(q,a)=>g.evaluate(q,a),click=q=>js(q=>document.querySelector(q).click(),q),put=(q,v)=>js(([q,v])=>{const e=document.querySelector(q);e.value=v;e.dispatchEvent(new Event('input',{bubbles:true}))},[q,v]);
 log('url',await js('location.href'),await js("navigator.userAgent.match(/Chrome.[0-9]+/)[0]"));
 for(const[i,n]of[100,100,30,10].entries())await put('#n'+i,String(n));await put('#shop','محل التجربة');await click('#pay10');await zz(800);
 ok('math',/2600/.test(await js("document.getElementById('total').textContent"))&&/310/.test(await js("document.getElementById('gain').textContent")));shot('1-calc');
 await js("document.getElementById('cv').scrollIntoView()");await zz(600);shot('2-invoice');
 await click('#psave');await zz(3000);const l=sh('shell "find /sdcard/Download -type f"');ok('pdf saved',/\.pdf/.test(l),l.trim());ok('said saved',/اتحفظت/.test(await js("document.getElementById('pst').textContent")),await js("document.getElementById('pst').textContent"));
 await click('#pwa');await zz(4000);shot('3-share');ok('share opens',/Chooser|Resolver|intentresolver/i.test(top()),top());sh('shell input keyevent 4');await zz(1500);
 await click('#copy');await zz(500);ok('copy',/اتنسخت/.test(await js("document.getElementById('copy').textContent")));
 // السيرفر الحقيقي من جوه التطبيق، من غير ما نعمل أي حساب
 const U=(await js("document.scripts[document.scripts.length-1].textContent")).match(/https:\/\/script\.google\.com[^']+/)[0];
 const call=o=>js(async([u,o])=>{try{return await(await fetch(u,{method:'POST',headers:{'Content-Type':'text/plain;charset=utf-8'},body:JSON.stringify({app:'kroot',...o})})).json()}catch(e){return{x:String(e)}}},[U,o]);
 const r=await call({action:'usync',token:'x',since:0,changes:[]});ok('real sync server answers',r.relogin===1,JSON.stringify(r));const q=await call({action:'login',user:'kroot-test',pass:'1'});ok('real server accepts this app',q.ok===false&&/4/.test(q.err||''),JSON.stringify(q));
 await click('#t1');await click('#clear');await put('#n4','7');await put('#shop','اخر لحظة');await click('#rec');sh('shell am force-stop com.msaeed.kroot');sh('shell am start -W -n com.msaeed.kroot/.MainActivity');await zz(8000);g=await(await d.webView({pkg:'com.msaeed.kroot'},{timeout:60000})).page();ok('killed right after saving: kept',await js("Object.keys(JSON.parse(localStorage.getItem('kroot-calc-v1')).inv).length")===2);
 await click('#t2');await zz(600);ok('log has 2',await js("document.querySelectorAll('.iv').length")===2);shot('4-log');
 const ui=()=>{sh('shell uiautomator dump /sdcard/u.xml');return sh('shell cat /sdcard/u.xml')};
 sh('shell am force-stop com.msaeed.kroot');sh('shell cmd connectivity airplane-mode enable');sh('shell svc wifi disable');sh('shell svc data disable');await zz(3000);sh('logcat -c');log('start',sh('shell am start -W -n com.msaeed.kroot/.MainActivity').replace(/\n/g,' | '));for(let k=0;k<4;k++){await zz(1500);log('top',k,top())}
 let off=false,last='';for(let k=0;k<12&&!off;k++){last=ui();off=/700/.test(last);await zz(1500)}shot('5-offline');ok('opens offline with data',off,off?'':(last.match(/text="[^"]+"/g)||[last.slice(0,300)]).slice(0,12).join(' '));
 if(!off)log('LC',sh('logcat -d').split('\n').filter(l=>/kroot|msaeed|chromium|Force|died|Killing|SIG|has died|DEBUG|libc|crash/i.test(l)&&!/AppsFilter|ziparchive|nativeloader|SplashScreen|Graphics/.test(l)).slice(-60).map(l=>l.slice(19,230)).join(' ## '));
 const c=sh('logcat -d -b crash').trim();ok('no crash',!/com\.msaeed\.kroot/.test(c),c.slice(0,600));log('done bad='+bad);process.exit(bad?1:0)})().catch(e=>{log('ERROR',e.stack.slice(0,900).replace(/\n/g,' | '));process.exit(1)});
