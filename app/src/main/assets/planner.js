// Structured planner model. Kept pure so Android WebView and Node tests share the same rules.
(function(root){
  const PRIORITIES=['critical','high','normal','low'];
  const CATEGORIES=['personal','health','exercise','study','trading','family','finance','other'];
  const REMINDERS=[0,5,10,15,30];
  const STATUSES=['planned','started','done','skipped','cancelled','rescheduled'];

  function normalizeTask(input,fallbackId){
    const x=input&&typeof input==='object'?input:{};
    const title=String(x.title||'').trim().slice(0,60);
    const id=String(x.id||fallbackId||'').trim();
    const start=Number(x.start),duration=Number(x.duration);
    const days=[...new Set((Array.isArray(x.days)?x.days:[]).map(Number)
      .filter(n=>Number.isInteger(n)&&n>=0&&n<=6))].sort((a,b)=>a-b);
    const priority=PRIORITIES.includes(x.priority)?x.priority:'normal';
    const category=CATEGORIES.includes(x.category)?x.category:'personal';
    const reminder=REMINDERS.includes(Number(x.reminder))?Number(x.reminder):0;
    const notes=String(x.notes||'').trim().slice(0,250);
    if(!id||!title||!Number.isInteger(start)||start<0||start>=1440||
      !Number.isInteger(duration)||duration<5||duration>720||!days.length)return null;
    return {id,title,days,start,duration,priority,category,reminder,notes,enabled:x.enabled!==false};
  }

  function tasksForDay(tasks,day){
    if(!Array.isArray(tasks)||!Number.isInteger(day)||day<0||day>6)return [];
    return tasks.map(x=>normalizeTask(x,x&&x.id)).filter(x=>x&&x.enabled&&x.days.includes(day))
      .map(x=>[x.start,x.start+x.duration,x.title,0,x.notes,1,x.id,x.reminder,x.priority,x.category])
      .sort((a,b)=>a[0]-b[0]);
  }

  function normalizeStatus(value,legacyDone){return STATUSES.includes(value)?value:(legacyDone?'done':'planned')}

  function applyOverrides(rows,overrides){
    const map=overrides&&typeof overrides==='object'&&!Array.isArray(overrides)?overrides:{};
    return (Array.isArray(rows)?rows:[]).map(row=>{
      if(!Array.isArray(row)||!row[6]||!map[row[6]])return Array.isArray(row)?row.slice():row;
      const start=Number(map[row[6]].start),duration=Number(row[1])-Number(row[0]);
      if(!Number.isInteger(start)||start<0||start>2879||!Number.isFinite(duration)||duration<=0)return row.slice();
      const next=row.slice();next[0]=start;next[1]=start+duration;return next;
    }).sort((a,b)=>a[0]-b[0]);
  }

  function taskKey(row){
    return Array.isArray(row)&&row[6]?'task:'+String(row[6]):Array.isArray(row)?String(row[2])+String(row[0]):'';
  }

  function reminderTime(row){
    const raw=Array.isArray(row)?Number(row[0])-Math.max(0,Number(row[7])||0):0;
    const offset=Math.floor(raw/1440);
    return {dayOffset:offset,minute:((raw%1440)+1440)%1440};
  }

  function filterRecurringAlarms(alarms,weekday,movedIds){
    const ids=movedIds instanceof Set?movedIds:new Set(Array.isArray(movedIds)?movedIds:[]);
    return (Array.isArray(alarms)?alarms:[]).filter(a=>!(a&&a.taskDay===weekday&&a.id&&ids.has(String(a.id))));
  }

  function buildOneTimeReminder(row,nowMinutes,nowEpoch,key){
    if(!Array.isArray(row)||!Number.isFinite(+row[0]))return null;
    const lead=Math.max(0,Number(row[7])||0);
    const delay=Math.max(0,Number(row[0])-Number(nowMinutes)-lead);
    const epoch=Number(nowEpoch);
    return {once:true,key:String(key||''),at:(Number.isFinite(epoch)?epoch:0)+Math.max(1000,delay*60000),t:String(row[2]||''),n:String(row[4]||'')};
  }

  function findConflicts(rows){
    const sorted=(Array.isArray(rows)?rows:[]).filter(x=>Array.isArray(x)&&Number.isFinite(+x[0])&&Number.isFinite(+x[1])&&+x[1]>+x[0])
      .slice().sort((a,b)=>a[0]-b[0]);
    const conflicts=[];
    for(let i=0;i<sorted.length;i++){
      for(let j=i+1;j<sorted.length&&sorted[j][0]<sorted[i][1];j++){
        if(sorted[i][0]<sorted[j][1])conflicts.push([sorted[i],sorted[j]]);
      }
    }
    return conflicts;
  }

  const api={normalizeTask,tasksForDay,normalizeStatus,applyOverrides,filterRecurringAlarms,taskKey,reminderTime,buildOneTimeReminder,findConflicts,PRIORITIES,CATEGORIES,REMINDERS,STATUSES};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;
  else root.Planner=api;
})(typeof window!=='undefined'?window:this);
