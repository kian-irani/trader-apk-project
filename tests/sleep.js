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
test('maps a cross-midnight Health Connect session using its recorded UTC offset',()=>{const x=S.mapHealthConnectSession({sourceId:'cross-midnight',startEpochMs:Date.parse('2026-12-05T22:30:00Z'),endEpochMs:Date.parse('2026-12-06T03:30:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600});return !!x&&x.date==='2026-12-06'&&x.bedtime===120&&x.wakeTime===420&&S.normalizeEntry({...x,source:'health_connect'}).durationMinutes===300});
test('preserves elapsed duration across a daylight-saving offset change',()=>{const x=S.mapHealthConnectSession({sourceId:'dst',startEpochMs:Date.parse('2026-03-29T00:30:00Z'),endEpochMs:Date.parse('2026-03-29T02:30:00Z'),startOffsetSeconds:3600,endOffsetSeconds:7200});const e=x&&S.normalizeEntry({...x,source:'health_connect'});return !!e&&x.bedtime===90&&x.wakeTime===270&&e.durationMinutes===120});
test('rejects Health Connect records without both source offsets',()=>S.mapHealthConnectSession({sourceId:'missing-offset',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600})===null);
test('counts missing-offset records as invalid without importing them',()=>{const r=S.importSessions({},[{sourceId:'missing-offset',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600}]);return r.imported===0&&r.invalid===1&&Object.keys(r.log).length===0});
test('reports overlapping imported sessions as conflicts rather than duplicates',()=>{const first={sourceId:'overlap-a',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};const second={sourceId:'overlap-b',startEpochMs:Date.parse('2026-12-05T21:00:00Z'),endEpochMs:Date.parse('2026-12-06T03:00:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};const a=S.importSessions({},[first]),b=S.importSessions(a.log,[second]);return a.imported===1&&b.conflicts===1&&b.duplicates===0&&Object.keys(b.log).length===1});
test('rejects sub-minute Health Connect records',()=>S.mapHealthConnectSession({
 sourceId:'too-short',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),
 endEpochMs:Date.parse('2026-12-05T20:00:30Z'),startOffsetSeconds:0,endOffsetSeconds:0
})===null);
test('rejects imported sleep sessions longer than twenty-four hours',()=>S.mapHealthConnectSession({sourceId:'too-long',startEpochMs:Date.parse('2026-12-05T00:00:00Z'),endEpochMs:Date.parse('2026-12-06T01:00:00Z'),startOffsetSeconds:0,endOffsetSeconds:0})===null);

test('imports raw Health Connect records using recorded offsets and actual elapsed duration',()=>{
 const row={sourceId:'hc-1',sourcePackage:'com.samsung.android.health',startEpochMs:Date.parse('2026-12-05T20:30:00Z'),endEpochMs:Date.parse('2026-12-06T04:30:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const mapped=S.mapHealthConnectSession(row),result=S.importSessions({},[row]),entry=mapped&&result.log[mapped.date];
 return result.imported===1&&mapped.date==='2026-12-06'&&mapped.bedtime===0&&mapped.wakeTime===480&&entry.durationMinutes===480&&entry.source==='health_connect'&&entry.sourceId==='hc-1'&&entry.sourcePackage==='com.samsung.android.health'&&entry.quality===null&&entry.timeZone==='recorded-offsets';
});
test('deduplicates Health Connect sessions by source id',()=>{
 const row={sourceId:'hc-1',startEpochMs:Date.parse('2026-12-05T20:30:00Z'),endEpochMs:Date.parse('2026-12-06T04:30:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const first=S.importSessions({},[row]),second=S.importSessions(first.log,[row]);
 return second.imported===0&&second.duplicates===1;
});
test('deduplicates exact intervals even when source ids differ',()=>{
 const a={sourceId:'provider-a',startEpochMs:Date.parse('2026-12-05T20:30:00Z'),endEpochMs:Date.parse('2026-12-06T04:30:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const b={...a,sourceId:'provider-b'};
 const first=S.importSessions({},[a]),second=S.importSessions(first.log,[b]);
 return first.imported===1&&second.imported===0&&second.duplicates===1&&second.conflicts===0;
});
test('keeps the longest overlapping Health Connect session and reports the other as conflict',()=>{
 const longer={sourceId:'longer',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const shorter={sourceId:'shorter',startEpochMs:Date.parse('2026-12-05T21:00:00Z'),endEpochMs:Date.parse('2026-12-06T03:00:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const result=S.importSessions({},[shorter,longer]);
 return result.imported===1&&result.conflicts===1&&result.log['2026-12-05'].sourceId==='longer';
});
test('does not overwrite manual sleep with imported Health Connect data',()=>{
 const row={sourceId:'hc-manual',startEpochMs:Date.parse('2026-12-05T20:30:00Z'),endEpochMs:Date.parse('2026-12-06T04:30:00Z'),startOffsetSeconds:12600,endOffsetSeconds:12600};
 const mapped=S.mapHealthConnectSession(row),manual=S.saveManual({},mapped.date,mapped.bedtime,mapped.wakeTime,4,'manual');
 const imported=S.importSessions(manual.log,[row]);
 return imported.imported===0&&imported.conflicts===1&&imported.log[mapped.date].quality===4;
});
test('rejects Health Connect records without both source offsets',()=>S.mapHealthConnectSession({
 sourceId:'missing-offset',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),
 endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600
})===null);
test('counts missing-offset records as invalid without importing them',()=>{
 const result=S.importSessions({},[{sourceId:'missing-offset',startEpochMs:Date.parse('2026-12-05T20:00:00Z'),
 endEpochMs:Date.parse('2026-12-06T04:00:00Z'),startOffsetSeconds:12600}]);
 return result.imported===0&&result.invalid===1&&Object.keys(result.log).length===0;
});
test('preserves legacy imported sessions without offsets but marks them for review',()=>{
 const legacy={bedtime:1380,wakeTime:420,quality:null,source:'health_connect',sourceId:'legacy-hc',
 startEpochMs:Date.parse('2026-12-05T18:00:00Z'),endEpochMs:Date.parse('2026-12-06T02:00:00Z'),
 timeZone:'Asia/Tehran'};
 const entry=S.normalizeEntry(legacy);
 return !!entry&&entry.legacyTimeMapping===true&&entry.timeZone==='legacy-assumed-Asia/Tehran'&&entry.durationMinutes===480;
});
test('flags old Tehran-mapped records even when their source offsets were stored',()=>{
 const legacy={bedtime:1380,wakeTime:420,quality:null,source:'health_connect',sourceId:'legacy-with-offsets',
 startEpochMs:Date.parse('2026-12-05T18:00:00Z'),endEpochMs:Date.parse('2026-12-06T02:00:00Z'),
 startOffsetSeconds:12600,endOffsetSeconds:12600,timeZone:'Asia/Tehran'};
 const entry=S.normalizeEntry(legacy);
 return !!entry&&entry.legacyTimeMapping===true&&entry.timeZone==='recorded-offsets';
});
test('preserves actual duration across spring DST offset change',()=>{
 const row={sourceId:'dst-spring',startEpochMs:Date.parse('2026-03-29T00:30:00Z'),endEpochMs:Date.parse('2026-03-29T02:30:00Z'),startOffsetSeconds:3600,endOffsetSeconds:7200};
 const mapped=S.mapHealthConnectSession(row),entry=mapped&&S.normalizeEntry({...mapped,source:'health_connect'});
 return !!entry&&mapped.bedtime===90&&mapped.wakeTime===270&&entry.durationMinutes===120;
});
test('preserves actual duration when fall DST repeats the same wall-clock time',()=>{
 const row={sourceId:'dst-fall',startEpochMs:Date.parse('2026-10-25T00:30:00Z'),endEpochMs:Date.parse('2026-10-25T01:30:00Z'),startOffsetSeconds:7200,endOffsetSeconds:3600};
 const mapped=S.mapHealthConnectSession(row),entry=mapped&&S.normalizeEntry({...mapped,source:'health_connect'});
 return !!entry&&mapped.bedtime===150&&mapped.wakeTime===150&&entry.durationMinutes===60;
});
test('rejects imported sleep sessions longer than twenty-four hours',()=>S.mapHealthConnectSession({
 sourceId:'too-long',startEpochMs:Date.parse('2026-12-05T00:00:00Z'),
 endEpochMs:Date.parse('2026-12-06T01:00:00Z'),startOffsetSeconds:0,endOffsetSeconds:0
})===null);
test('rejects unsafe or missing epoch values instead of coercing null to the Unix epoch',()=>S.mapHealthConnectSession({
 sourceId:'missing-epoch',startEpochMs:null,endEpochMs:Date.parse('2026-12-06T04:00:00Z'),
 startOffsetSeconds:0,endOffsetSeconds:0
})===null);
if(failed)process.exitCode=1;
