// Pure sleep logging and reporting helpers shared by Android WebView and tests.
(function(root){
  function validMinute(value){const n=Number(value);return Number.isInteger(n)&&n>=0&&n<1440?n:null}
  function preBedReminderStart(sleepMinute,lead){const sleep=Number(sleepMinute),minutes=Number(lead);return Number.isInteger(sleep)&&Number.isInteger(minutes)&&minutes>=0&&minutes<=1440?sleep-minutes:null}
  function durationMinutes(bedtime,wakeTime){
    const start=validMinute(bedtime),end=validMinute(wakeTime);
    if(start===null||end===null||start===end)return null;
    return end>start?end-start:end+1440-start;
  }
  function normalizeEntry(input){
    const x=input&&typeof input==='object'?input:{};
    const bedtime=validMinute(x.bedtime),wakeTime=x.wakeTime===null||x.wakeTime===undefined?null:validMinute(x.wakeTime);
    const quality=x.quality===null||x.quality===undefined||x.quality===''?null:Number(x.quality);
    if(bedtime===null||(x.wakeTime!==null&&x.wakeTime!==undefined&&wakeTime===null))return null;
    if(quality!==null&&(!Number.isInteger(quality)||quality<1||quality>5))return null;
    const duration=wakeTime===null?null:durationMinutes(bedtime,wakeTime);
    if(wakeTime!==null&&duration===null)return null;
    const entry={bedtime,wakeTime,durationMinutes:duration,quality,notes:String(x.notes||'').trim().slice(0,200)};
    if(x.source==='health_connect'){
      const sourceId=String(x.sourceId||'').trim(),startEpochMs=Number(x.startEpochMs),endEpochMs=Number(x.endEpochMs);
      if(!sourceId||!Number.isFinite(startEpochMs)||!Number.isFinite(endEpochMs)||endEpochMs<=startEpochMs)return null;
      entry.source='health_connect';entry.sourceId=sourceId;
      entry.sourcePackage=String(x.sourcePackage||'').slice(0,200);
      entry.startEpochMs=startEpochMs;entry.endEpochMs=endEpochMs;
      entry.startOffsetSeconds=Number.isInteger(x.startOffsetSeconds)?x.startOffsetSeconds:null;
      entry.endOffsetSeconds=Number.isInteger(x.endOffsetSeconds)?x.endOffsetSeconds:null;
      entry.timeZone=String(x.timeZone||'Asia/Tehran').slice(0,64);
    }
    return entry;
  }
  function startSleep(log,date,minute){
    const entry=normalizeEntry({bedtime:minute,wakeTime:null});
    if(!entry||typeof date!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(date))return {ok:false,reason:'invalid',log:log||{}};
    const data=log&&typeof log==='object'&&!Array.isArray(log)?Object.assign({},log):{};
    if(data[date]&&normalizeEntry(data[date]))return {ok:false,reason:data[date].wakeTime===null?'already-open':'already-recorded',log:data};
    data[date]=entry;
    return {ok:true,log:data,date,entry};
  }
  function getOpenEntry(log,candidateDates){
    const data=log&&typeof log==='object'&&!Array.isArray(log)?log:{};
    for(const date of Array.isArray(candidateDates)?candidateDates:[]){
      const entry=normalizeEntry(data[date]);
      if(entry&&entry.wakeTime===null)return {date,entry};
    }
    return null;
  }
  function recordWake(log,candidateDates,minute){
    const open=getOpenEntry(log,candidateDates),wake=validMinute(minute);
    if(!open||wake===null)return {ok:false,reason:open?'invalid-time':'no-open-entry',log:log||{}};
    const entry=normalizeEntry(Object.assign({},open.entry,{wakeTime:wake}));
    if(!entry)return {ok:false,reason:'invalid-duration',log:log||{}};
    const data=Object.assign({},log);data[open.date]=entry;
    return {ok:true,log:data,date:open.date,entry};
  }
  function saveManual(log,date,bedtime,wakeTime,quality,notes){
    if(typeof date!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(date))return {ok:false,reason:'invalid-date',log:log||{}};
    const entry=normalizeEntry({bedtime,wakeTime,quality,notes});
    if(!entry||entry.wakeTime===null)return {ok:false,reason:'invalid-entry',log:log||{}};
    const data=log&&typeof log==='object'&&!Array.isArray(log)?Object.assign({},log):{};
    data[date]=entry;
    return {ok:true,log:data,date,entry};
  }
  function setQuality(log,date,quality,notes){
    const data=log&&typeof log==='object'&&!Array.isArray(log)?Object.assign({},log):{};
    const current=normalizeEntry(data[date]);
    const q=quality===null||quality===undefined||quality===''?null:Number(quality);
    if(!current||current.wakeTime===null||(q!==null&&(!Number.isInteger(q)||q<1||q>5)))return {ok:false,log:data};
    data[date]=normalizeEntry(Object.assign({},current,{quality:q,notes:notes===undefined?current.notes:notes}));
    return {ok:true,log:data,date,entry:data[date]};
  }
  function importSessions(log,sessions){
    const data=log&&typeof log==='object'&&!Array.isArray(log)?Object.assign({},log):{};
    const rows=Array.isArray(sessions)?sessions.slice():[];
    let imported=0,duplicates=0,conflicts=0,invalid=0;
    rows.sort((a,b)=>(Number(b&&b.endEpochMs)-Number(b&&b.startEpochMs))-(Number(a&&a.endEpochMs)-Number(a&&a.startEpochMs)));
    for(const row of rows){
      const date=String(row&&row.date||''),entry=normalizeEntry(Object.assign({},row,{source:'health_connect'}));
      if(!/^\d{4}-\d{2}-\d{2}$/.test(date)||!entry||entry.wakeTime===null){invalid++;continue}
      const existingEntries=Object.values(data).map(normalizeEntry).filter(Boolean);
      if(existingEntries.some(x=>x.source==='health_connect'&&x.sourceId===entry.sourceId)){duplicates++;continue}
      if(existingEntries.some(x=>x.source==='health_connect'&&x.startEpochMs<entry.endEpochMs&&x.endEpochMs>entry.startEpochMs)){duplicates++;continue}
      if(data[date]&&normalizeEntry(data[date])){conflicts++;continue}
      data[date]=entry;imported++;
    }
    return {ok:true,log:data,imported,duplicates,conflicts,invalid};
  }
  function latestEntry(log){
    const data=log&&typeof log==='object'&&!Array.isArray(log)?log:{};
    const dates=Object.keys(data).sort().reverse();
    for(const date of dates){const entry=normalizeEntry(data[date]);if(entry)return {date,entry}}
    return null;
  }
  function history(log,dates){
    const data=log&&typeof log==='object'&&!Array.isArray(log)?log:{};
    return (Array.isArray(dates)?dates:[]).map(date=>({date,entry:normalizeEntry(data[date])})).filter(x=>x.entry).sort((a,b)=>b.date.localeCompare(a.date));
  }
  function weeklySummary(log,dates){
    const rows=history(log,dates).filter(x=>x.entry.wakeTime!==null);
    const minutes=rows.map(x=>x.entry.durationMinutes),qualities=rows.map(x=>x.entry.quality).filter(x=>x!==null);
    return {recordedDays:rows.length,averageMinutes:minutes.length?Math.round(minutes.reduce((a,b)=>a+b,0)/minutes.length):null,averageQuality:qualities.length?Math.round(qualities.reduce((a,b)=>a+b,0)/qualities.length*10)/10:null};
  }
  const api={validMinute,preBedReminderStart,durationMinutes,normalizeEntry,startSleep,getOpenEntry,recordWake,saveManual,setQuality,importSessions,latestEntry,history,weeklySummary};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;
  else root.Sleep=api;
})(typeof window!=='undefined'?window:this);
