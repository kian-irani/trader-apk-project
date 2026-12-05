// Pure habit model, logging and analytics helpers.
(function(root){
  const CATEGORIES=['personal','health','exercise','study','nutrition','trading','family','other'];
  const TYPES=['binary','measurable'];
  const STATUSES=['planned','started','done','partial','skipped','missed'];
  function normalizeHabit(input,fallbackId){
    const x=input&&typeof input==='object'?input:{};
    const id=String(x.id||fallbackId||'').trim().slice(0,100),title=String(x.title||'').trim().slice(0,60);
    const category=CATEGORIES.includes(x.category)?x.category:'personal',type=TYPES.includes(x.type)?x.type:'binary';
    const days=Array.isArray(x.days)?[...new Set(x.days.map(Number).filter(n=>Number.isInteger(n)&&n>=0&&n<=6))].sort((a,b)=>a-b):[];
    const target=type==='binary'?1:Number(x.target),unit=type==='binary'?'':String(x.unit||'').trim().slice(0,16);
    const reminderTime=x.reminderTime===null||x.reminderTime===undefined||x.reminderTime===''?null:String(x.reminderTime),createdDate=/^\d{4}-\d{2}-\d{2}$/.test(String(x.createdDate||''))?String(x.createdDate):'0001-01-01';
    if(!id||!title||!days.length||!Number.isFinite(target)||target<=0||target>1000000)return null;
    if(reminderTime!==null&&!/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(reminderTime))return null;
    return {id,title,category,type,target,unit,days,reminderTime,createdDate,enabled:x.enabled!==false,archived:!!x.archived,notes:String(x.notes||'').trim().slice(0,200)};
  }
  function normalizeLogEntry(input){
    const x=input&&typeof input==='object'?input:{},status=STATUSES.includes(x.status)?x.status:null;
    const value=x.value===null||x.value===undefined||x.value===''?null:Number(x.value);
    if(!status||(value!==null&&(!Number.isFinite(value)||value<0||value>1000000)))return null;
    return {status,value,note:String(x.note||'').trim().slice(0,160)};
  }
  function normalizeLog(input){
    const src=input&&typeof input==='object'&&!Array.isArray(input)?input:{},out={};
    Object.entries(src).forEach(([date,items])=>{
      if(!/^\d{4}-\d{2}-\d{2}$/.test(date)||!items||typeof items!=='object'||Array.isArray(items))return;
      const clean={};Object.entries(items).forEach(([id,entry])=>{const n=normalizeLogEntry(entry);if(n)clean[id]=n});
      if(Object.keys(clean).length)out[date]=clean;
    });
    return out;
  }
  function validateLog(input){
    if(!input||typeof input!=='object'||Array.isArray(input))return false;
    return Object.entries(input).every(([date,items])=>/^\d{4}-\d{2}-\d{2}$/.test(date)&&items&&typeof items==='object'&&!Array.isArray(items)&&Object.values(items).every(entry=>normalizeLogEntry(entry)!==null));
  }
  function logEntry(log,date,habitId,entry){
    if(typeof date!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(date)||!habitId)return null;
    const item=normalizeLogEntry(entry);if(!item)return null;
    const data=normalizeLog(log);data[date]=Object.assign({},data[date]||{},{[habitId]:item});return data;
  }
  function reminderSchedule(input){
    const habit=normalizeHabit(input,input&&input.id);
    if(!habit||!habit.enabled||habit.archived||!habit.reminderTime)return [];
    const parts=habit.reminderTime.split(':').map(Number),minute=parts[0]*60+parts[1];
    return habit.days.map(day=>({d:day,m:minute,t:habit.title,n:'یادآوری عادت؛ انجام آن را خودت ثبت کن',id:'habit:'+habit.id,taskDay:day}));
  }
  function statusForDay(habit,log,date,dayIndex,todayDate){
    if(!habit)return 'rest';if(date<habit.createdDate)return 'not-created';if(!habit.days.includes(dayIndex))return 'rest';
    const data=normalizeLog(log),entry=data[date]&&data[date][habit.id];
    if(entry)return entry.status;
    return todayDate&&date<todayDate?'missed':'planned';
  }
  function streak(habit,log,datesNewestFirst,dayIndexes,todayDate){
    if(!habit)return 0;const data=normalizeLog(log);let count=0;
    for(let i=0;i<datesNewestFirst.length;i++){
      const date=datesNewestFirst[i],day=dayIndexes[i];if(date<habit.createdDate||!habit.days.includes(day))continue;
      const entry=data[date]&&data[date][habit.id];
      if(date===todayDate&&(!entry||entry.status==='planned'||entry.status==='started'))continue;
      if(entry&&entry.status==='done')count++;else break;
    }
    return count;
  }
  function stats(habit,log,datesNewestFirst,dayIndexes,todayDate){
    const data=normalizeLog(log),s={scheduledDays:0,done:0,partial:0,skipped:0,missed:0,pending:0,restDays:0,averageValue:null,completionRate:0,streak:streak(habit,data,datesNewestFirst,dayIndexes,todayDate)};
    const values=[];
    datesNewestFirst.forEach((date,i)=>{
      if(date<habit.createdDate)return;if(!habit.days.includes(dayIndexes[i])){s.restDays++;return}
      const entry=data[date]&&data[date][habit.id];
      if(date===todayDate&&(!entry||entry.status==='planned'||entry.status==='started')){s.pending++;return}
      s.scheduledDays++;
      if(entry&&entry.status==='done')s.done++;
      else if(entry&&entry.status==='partial')s.partial++;
      else if(entry&&entry.status==='skipped')s.skipped++;
      else s.missed++;
      if(entry&&entry.value!==null)values.push(entry.value);
    });
    s.completionRate=s.scheduledDays?Math.round(s.done/s.scheduledDays*100):0;
    s.averageValue=values.length?Math.round(values.reduce((a,b)=>a+b,0)/values.length*100)/100:null;
    return s;
  }
  function monthlyTrend(habit,log,datesNewestFirst,dayIndexes,todayDate){
    const data=normalizeLog(log),months={};
    datesNewestFirst.forEach((date,i)=>{
      if(date<habit.createdDate||!habit.days.includes(dayIndexes[i]))return;
      const entry=data[date]&&data[date][habit.id];
      if(date===todayDate&&(!entry||entry.status==='planned'||entry.status==='started'))return;
      const key=date.slice(0,7),m=months[key]||(months[key]={month:key,scheduled:0,done:0,partial:0,skipped:0,missed:0});
      m.scheduled++;if(entry&&entry.status==='done')m.done++;else if(entry&&entry.status==='partial')m.partial++;else if(entry&&entry.status==='skipped')m.skipped++;else m.missed++;
    });
    return Object.values(months).sort((a,b)=>b.month.localeCompare(a.month));
  }
  const api={CATEGORIES,TYPES,STATUSES,normalizeHabit,normalizeLogEntry,normalizeLog,validateLog,logEntry,reminderSchedule,statusForDay,streak,stats,monthlyTrend};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.Habits=api;
})(typeof window!=='undefined'?window:this);
