// Pure workout planning and logging model. No medical targets or auto-completion.
(function(root){
  const MUSCLE_GROUPS=['chest','back','shoulders','arms','legs','core','full_body','cardio','mobility','other'];
  const EQUIPMENT=['bodyweight','dumbbell','barbell','band','machine','other'];
  const TYPES=['strength','cardio','walk','mobility'];

  function normalizeExercise(input,fallbackId){
    const x=input&&typeof input==='object'?input:{};
    const id=String(x.id||fallbackId||'').trim().slice(0,100);
    const name=String(x.name||'').trim().slice(0,60);
    const muscleGroup=MUSCLE_GROUPS.includes(x.muscleGroup)?x.muscleGroup:'other';
    const type=TYPES.includes(x.type)?x.type:'strength';
    const equipment=EQUIPMENT.includes(x.equipment)?x.equipment:'other';
    const notes=String(x.notes||'').trim().slice(0,240);
    if(!id||!name)return null;
    return {id,name,muscleGroup,type,equipment,notes,archived:!!x.archived};
  }

  function normalizePlan(input,fallbackId){
    const x=input&&typeof input==='object'?input:{};
    const id=String(x.id||fallbackId||'').trim().slice(0,100);
    const title=String(x.title||'').trim().slice(0,60);
    const days=Array.isArray(x.days)?[...new Set(x.days.map(Number).filter(n=>Number.isInteger(n)&&n>=0&&n<=6))].sort((a,b)=>a-b):[];
    const items=Array.isArray(x.items)?x.items.map(item=>{
      const e=item&&typeof item==='object'?item:{};
      const exerciseId=String(e.exerciseId||'').trim().slice(0,100);
      const sets=Number(e.sets),reps=Number(e.reps),restSeconds=Number(e.restSeconds||0),targetWeight=e.targetWeight===null||e.targetWeight===undefined||e.targetWeight===''?null:Number(e.targetWeight);
      if(!exerciseId||!Number.isInteger(sets)||sets<1||sets>30||!Number.isInteger(reps)||reps<1||reps>500||!Number.isInteger(restSeconds)||restSeconds<0||restSeconds>3600||(targetWeight!==null&&(!Number.isFinite(targetWeight)||targetWeight<0||targetWeight>10000)))return null;
      return {exerciseId,sets,reps,restSeconds,targetWeight};
    }):[];
    if(!id||!title||!days.length||!items.length||items.some(x=>!x))return null;
    return {id,title,days,items,enabled:x.enabled!==false,notes:String(x.notes||'').trim().slice(0,240)};
  }

  function normalizeSet(input){
    const x=input&&typeof input==='object'?input:{},reps=Number(x.reps),weight=x.weight===null||x.weight===undefined||x.weight===''?0:Number(x.weight);
    if(!Number.isInteger(reps)||reps<1||reps>500||!Number.isFinite(weight)||weight<0||weight>10000)return null;
    return {reps,weight};
  }

  function isValidIsoDate(value){
    const match=/^(\\d{4})-(\\d{2})-(\\d{2})$/.exec(String(value||''));
    if(!match)return false;
    const year=Number(match[1]),month=Number(match[2]),day=Number(match[3]);
    if(year<1||month<1||month>12||day<1)return false;
    const leap=year%4===0&&(year%100!==0||year%400===0);
    const monthDays=[31,leap?29:28,31,30,31,30,31,31,30,31,30,31];
    return day<=monthDays[month-1];
  }

  function normalizeSession(input){
    const x=input&&typeof input==='object'?input:{};
    const id=String(x.id||'').trim().slice(0,100),date=String(x.date||'');
    const durationMinutes=Number(x.durationMinutes);
    const entries=Array.isArray(x.entries)?x.entries.map(entry=>{
      const e=entry&&typeof entry==='object'?entry:{},exerciseId=String(e.exerciseId||'').trim().slice(0,100);
      const type=TYPES.includes(e.type)?e.type:'strength';
      if(!exerciseId)return null;
      if(type==='strength'){
        const sets=Array.isArray(e.sets)?e.sets.map(normalizeSet):[];
        if(!sets.length||sets.some(s=>!s))return null;
        return {exerciseId,type,sets,durationMinutes:0,distanceKm:0};
      }
      const minutes=Number(e.durationMinutes),distance=e.distanceKm===null||e.distanceKm===undefined||e.distanceKm===''?0:Number(e.distanceKm);
      if(!Number.isFinite(minutes)||minutes<1||minutes>1440||!Number.isFinite(distance)||distance<0||distance>1000)return null;
      return {exerciseId,type,sets:[],durationMinutes:minutes,distanceKm:distance};
    }):[];
    if(!id||!/^\d{4}-\d{2}-\d{2}$/.test(date)||!Number.isInteger(durationMinutes)||durationMinutes<1||durationMinutes>1440||!entries.length||entries.some(e=>!e))return null;
    return {id,date,durationMinutes,entries,note:String(x.note||'').trim().slice(0,500)};
  }

  function normalizeExercises(input){
    if(!Array.isArray(input))return [];
    return input.map(x=>normalizeExercise(x,x&&x.id)).filter(Boolean);
  }
  function normalizePlans(input){
    if(!Array.isArray(input))return [];
    return input.map(x=>normalizePlan(x,x&&x.id)).filter(Boolean);
  }
  function normalizeSessions(input){
    if(!Array.isArray(input))return [];
    return input.map(normalizeSession).filter(Boolean);
  }
  function validateStores(input){
    if(!input||typeof input!=='object'||Array.isArray(input))return false;
    return Array.isArray(input.exercises)&&input.exercises.every(x=>normalizeExercise(x,x&&x.id))&&
      Array.isArray(input.plans)&&input.plans.every(x=>normalizePlan(x,x&&x.id))&&
      Array.isArray(input.sessions)&&input.sessions.every(x=>normalizeSession(x));
  }
  function weeklyPlans(plans,weekday){
    if(!Number.isInteger(weekday)||weekday<0||weekday>6)return [];
    return normalizePlans(plans).filter(p=>p.enabled&&p.days.includes(weekday));
  }
  function sessionStats(sessions,fromDate,toDate){
    const rows=normalizeSessions(sessions).filter(s=>(!fromDate||s.date>=fromDate)&&(!toDate||s.date<=toDate));
    let minutes=0,strengthVolume=0,cardioDistanceKm=0,strengthSets=0;
    rows.forEach(s=>{minutes+=s.durationMinutes;s.entries.forEach(e=>{
      if(e.type==='strength'){strengthSets+=e.sets.length;e.sets.forEach(set=>strengthVolume+=set.reps*set.weight)}
      else cardioDistanceKm+=e.distanceKm;
    })});
    return {sessions:rows.length,minutes,strengthVolume:Math.round(strengthVolume*100)/100,strengthSets,cardioDistanceKm:Math.round(cardioDistanceKm*100)/100};
  }
  function exerciseProgress(sessions,exerciseId){
    const rows=normalizeSessions(sessions).flatMap(s=>s.entries.filter(e=>e.exerciseId===exerciseId).map(e=>({date:s.date,entry:e}))).sort((a,b)=>a.date.localeCompare(b.date));
    return rows.map(x=>({date:x.date,sets:x.entry.sets.length,volume:Math.round(x.entry.sets.reduce((n,set)=>n+set.reps*set.weight,0)*100)/100,durationMinutes:x.entry.durationMinutes,distanceKm:x.entry.distanceKm}));
  }
  const api={MUSCLE_GROUPS,EQUIPMENT,TYPES,isValidIsoDate,normalizeExercise,normalizePlan,normalizeSet,normalizeSession,normalizeExercises,normalizePlans,normalizeSessions,validateStores,weeklyPlans,sessionStats,exerciseProgress};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.Workouts=api;
})(typeof window!=='undefined'?window:this);
