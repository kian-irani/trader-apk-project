const D=require('../app/src/main/assets/dashboard.js');
let failed=0;
function test(name,fn){try{if(!fn())throw new Error('assertion failed');console.log('PASS '+name)}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']')}}
const rows=[[450,'wake','',0,480],[500,'study','',0,550],[1380,'sleep','',0,1500]];
test('before first activity selects first item',()=>D.getNextActivity(rows,360).nextActivity[1]==='wake');
test('active activity selects following item',()=>{const r=D.getNextActivity(rows,460);return r.activeIndex===0&&r.nextActivity[1]==='study'});
test('overnight activity remains active after midnight',()=>D.getNextActivity(rows,30).activeIndex===2);
test('after final item wraps to first next-day item',()=>D.getNextActivity(rows.slice(0,2),600).nextActivity[1]==='wake');
test('empty schedule returns no next activity',()=>D.getNextActivity([],600).nextActivity===null);
test('closed market label is explicit',()=>D.getSessionLabel(0,['London','US','NY','Outside'],true)==='تعطیل');
test('session label uses configured name',()=>D.getSessionLabel(1,['London','US','NY','Outside'],false)==='US');
test('invalid session falls back to outside window',()=>D.getSessionLabel(99,['London','US','NY','Outside'],false)==='Outside');
test('summary preserves planned sleep and activity count',()=>{const x=D.getSummary({plannedSleepHours:7.5,activityCount:4,sessionIndex:0,sessionNames:['London','US','NY','Outside']});return x.sleepHours===7.5&&x.activityCount===4&&x.sessionLabel==='London'});
test('missing sleep remains unknown instead of fabricated',()=>D.getSummary({plannedSleepHours:null,activityCount:0}).sleepHours===null);
if(failed)process.exitCode=1;
