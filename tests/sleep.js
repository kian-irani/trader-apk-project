const S=require('../app/src/main/assets/sleep.js');
let failed=0;
function test(name,fn){try{if(!fn())throw new Error('assertion failed');console.log('PASS '+name)}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']')}}
test('calculates pre-bed reminder time from configured lead',()=>S.preBedReminderStart(1440,30)===1410&&S.preBedReminderStart(600,0)===600);
test('rejects invalid pre-bed reminder settings',()=>S.preBedReminderStart(600,-5)===null);
test('calculates overnight sleep duration',()=>S.durationMinutes(1380,420)===480);
test('rejects equal bedtime and wake time',()=>S.durationMinutes(480,480)===null);
test('normalizes completed sleep entry',()=>{const x=S.normalizeEntry({bedtime:1380,wakeTime:420,quality:4,notes:'ok'});return x.durationMinutes===480&&x.quality===4});
test('rejects invalid time and quality',()=>S.normalizeEntry({bedtime:1440,wakeTime:420})===null&&S.normalizeEntry({bedtime:480,wakeTime:600,quality:6})===null);
test('starts a new sleep session',()=>S.startSleep({},'2026-12-05',1380).ok);
test('prevents a second open sleep session for same date',()=>{const x=S.startSleep({},'2026-12-05',1380);return S.startSleep(x.log,'2026-12-05',1390).reason==='already-open'});
test('does not overwrite a completed sleep record with quick start',()=>{const x=S.saveManual({},'2026-12-05',1380,420,4,'');return S.startSleep(x.log,'2026-12-05',1400).reason==='already-recorded'&&S.latestEntry(x.log).entry.durationMinutes===480});
test('finds an open session from previous date',()=>{const x=S.startSleep({},'2026-12-04',1380);return S.getOpenEntry(x.log,['2026-12-05','2026-12-04']).date==='2026-12-04'});
test('records wake and computes overnight duration',()=>{const x=S.startSleep({},'2026-12-04',1380),w=S.recordWake(x.log,['2026-12-05','2026-12-04'],420);return w.ok&&w.entry.durationMinutes===480});
test('does not fabricate wake when no open session exists',()=>S.recordWake({},['2026-12-05'],420).reason==='no-open-entry');
test('manual correction saves a complete entry',()=>S.saveManual({},'2026-12-05',1320,420,5,'note').entry.durationMinutes===540);
test('updates quality only for a completed entry',()=>{const x=S.saveManual({},'2026-12-05',1320,420,null,''),q=S.setQuality(x.log,'2026-12-05',4,'rested');return q.ok&&q.entry.quality===4&&q.entry.notes==='rested'});
test('weekly summary averages completed nights only',()=>{const log={'2026-12-04':{bedtime:1380,wakeTime:420,quality:4},'2026-12-05':{bedtime:1320,wakeTime:420,quality:2},'2026-12-06':{bedtime:1380,wakeTime:null,quality:null}};const x=S.weeklySummary(log,['2026-12-04','2026-12-05','2026-12-06']);return x.recordedDays===2&&x.averageMinutes===510&&x.averageQuality===3});
if(failed)process.exitCode=1;

test('imports Health Connect session with source provenance and overnight duration',()=>{const x=S.importSessions({},[{date:'2026-12-05',bedtime:1380,wakeTime:420,sourceId:'hc-1',sourcePackage:'com.samsung.android.health',startEpochMs:1796501400000,endEpochMs:1796530200000,startOffsetSeconds:12600,endOffsetSeconds:12600,timeZone:'Asia/Tehran'}]);const e=x.log['2026-12-05'];return x.imported===1&&e.durationMinutes===480&&e.source==='health_connect'&&e.sourceId==='hc-1'&&e.sourcePackage==='com.samsung.android.health'&&e.quality===null});
test('deduplicates Health Connect sessions by source id and interval',()=>{const row={date:'2026-12-05',bedtime:1380,wakeTime:420,sourceId:'hc-1',startEpochMs:1796501400000,endEpochMs:1796530200000};const first=S.importSessions({},[row]),second=S.importSessions(first.log,[row]);return second.imported===0&&second.duplicates===1});
test('does not overwrite manual sleep with imported Health Connect data',()=>{const manual=S.saveManual({},'2026-12-05',1380,420,4,'manual');const imported=S.importSessions(manual.log,[{date:'2026-12-05',bedtime:1380,wakeTime:420,sourceId:'hc-2',startEpochMs:1796501400000,endEpochMs:1796530200000}]);return imported.imported===0&&imported.conflicts===1&&imported.log['2026-12-05'].quality===4});
test('rejects invalid Health Connect provenance',()=>S.importSessions({},[{date:'2026-12-05',bedtime:1380,wakeTime:420,sourceId:'',startEpochMs:10,endEpochMs:5}]).invalid===1);
