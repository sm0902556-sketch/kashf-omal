const {execSync}=require('child_process');const sh=c=>{try{return execSync('adb '+c,{encoding:'utf8',maxBuffer:5e7})}catch(e){return 'ERR '+e.message}},zz=ms=>new Promise(r=>setTimeout(r,ms)),log=(...a)=>console.log('RESULT',...a);
const P='com.msaeed.kroot',up=()=>/kroot/.test((sh('shell dumpsys activity activities').match(/(?:topResumedActivity|mResumedActivity)[^\n]*/)||[''])[0])&&sh('shell pidof '+P).trim();
(async()=>{sh('uninstall '+P);log(sh('install kroot/kroot-net.apk').trim());let bad=0;
 for(const off of[0,1]){if(off){sh('shell cmd connectivity airplane-mode enable');sh('shell svc wifi disable');sh('shell svc data disable')}
  for(let i=0;i<15;i++){sh('shell am force-stop '+P);await zz(400);sh('shell am start -W -n '+P+'/.MainActivity');const a=up();await zz(6500);const b=up();if(!a||a!==b){bad++;log('LOST off='+off,'run',i,'pid',a,b)}}log('loop off='+off,'lost so far',bad)}
 log('EXIT',sh('shell dumpsys activity exit-info '+P).split('\n').filter(l=>/reason=|description=|timestamp=/.test(l)).map(l=>l.trim()).filter(l=>!/force stop|USER REQUESTED/i.test(l)).slice(0,14).join(' ## ').slice(0,3500));
 log('done bad='+bad);process.exit(bad?1:0)})();
