// Versioned, validated and rollback-safe storage for workout data.
(function(root){
  const VERSION=1;
  const KEYS={exercises:'exercises',plans:'workoutPlans',sessions:'workoutSessions',version:'workoutSchemaVersion'};
  function model(explicit){
    if(explicit)return explicit;
    if(root.Workouts)return root.Workouts;
    if(typeof require==='function')return require('./workouts.js');
    return null;
  }
  function emptyStores(){return {exercises:[],plans:[],sessions:[]}}
  function fail(error,extra){return Object.assign({ok:false,error},extra||{})}
  function uniqueIds(rows){const ids=rows.map(x=>x.id);return new Set(ids).size===ids.length}
  function normalizeStores(input,W){
    if(!W)return fail('model_unavailable');
    if(!input||typeof input!=='object'||Array.isArray(input)||
      !Array.isArray(input.exercises)||!Array.isArray(input.plans)||!Array.isArray(input.sessions))return fail('invalid_shape');
    const exercises=input.exercises.map(x=>W.normalizeExercise(x,x&&x.id));
    const plans=input.plans.map(x=>W.normalizePlan(x,x&&x.id));
    const sessions=input.sessions.map(x=>W.normalizeSession(x));
    if(exercises.some(x=>!x)||plans.some(x=>!x)||sessions.some(x=>!x))return fail('invalid_data');
    if(!uniqueIds(exercises)||!uniqueIds(plans)||!uniqueIds(sessions))return fail('duplicate_id');
    if(!W.validateStores({exercises,plans,sessions}))return fail('invalid_data');
    const byId=new Map(exercises.map(x=>[x.id,x]));
    for(const plan of plans)for(const item of plan.items){
      const exercise=byId.get(item.exerciseId);
      if(!exercise)return fail('invalid_reference',{id:item.exerciseId,source:'plan'});
      if(exercise.type!=='strength')return fail('invalid_reference',{id:item.exerciseId,source:'plan_type'});
    }
    for(const session of sessions)for(const entry of session.entries){
      const exercise=byId.get(entry.exerciseId);
      if(!exercise)return fail('invalid_reference',{id:entry.exerciseId,source:'session'});
      if(exercise.type!==entry.type)return fail('invalid_reference',{id:entry.exerciseId,source:'session_type'});
    }
    return {ok:true,stores:{exercises,plans,sessions}};
  }
  function readKey(storage,key,fallback){
    let raw;
    try{raw=storage.getItem(key)}catch(e){return fail('storage_read_failed',{key})}
    if(raw===null)return {ok:true,value:fallback,present:false,raw:null};
    try{return {ok:true,value:JSON.parse(raw),present:true,raw}}
    catch(e){return fail('invalid_json',{key,raw})}
  }
  function load(storage,explicitModel){
    const W=model(explicitModel);
    if(!storage||typeof storage.getItem!=='function')return fail('storage_unavailable');
    const ex=readKey(storage,KEYS.exercises,[]),pl=readKey(storage,KEYS.plans,[]),se=readKey(storage,KEYS.sessions,[]);
    if(!ex.ok)return ex;if(!pl.ok)return pl;if(!se.ok)return se;
    const vr=readKey(storage,KEYS.version,0);if(!vr.ok)return vr;
    if(!Number.isInteger(vr.value)||vr.value<0)return fail('invalid_version');
    if(vr.value>VERSION)return fail('unsupported_version',{storedVersion:vr.value,currentVersion:VERSION});
    const normalized=normalizeStores({exercises:ex.value,plans:pl.value,sessions:se.value},W);
    if(!normalized.ok)return normalized;
    const hasData=ex.present||pl.present||se.present;
    const needsMigration=vr.value<VERSION&&(hasData||vr.present);
    if(needsMigration){
      const migrated=save(storage,normalized.stores,W);
      if(!migrated.ok)return fail('migration_write_failed',{cause:migrated.error,rollbackFailed:migrated.rollbackFailed});
      return {ok:true,stores:normalized.stores,migrated:true,version:VERSION};
    }
    return {ok:true,stores:normalized.stores,migrated:false,version:vr.value};
  }
  function save(storage,input,explicitModel){
    const W=model(explicitModel);
    if(!storage||typeof storage.getItem!=='function'||typeof storage.setItem!=='function')return fail('storage_unavailable');
    const normalized=normalizeStores(input,W);
    if(!normalized.ok)return normalized;
    const stores=normalized.stores;
    const entries=[
      [KEYS.exercises,JSON.stringify(stores.exercises)],
      [KEYS.plans,JSON.stringify(stores.plans)],
      [KEYS.sessions,JSON.stringify(stores.sessions)],
      [KEYS.version,JSON.stringify(VERSION)]
    ];
    const previous={};
    try{entries.forEach(([key])=>{previous[key]=storage.getItem(key)})}
    catch(e){return fail('storage_read_failed')}
    try{
      entries.forEach(([key,value])=>storage.setItem(key,value));
      return {ok:true,stores,version:VERSION};
    }catch(e){
      let rollbackFailed=false;
      for(let i=entries.length-1;i>=0;i--){
        const key=entries[i][0],old=previous[key];
        try{if(old===null)storage.removeItem(key);else storage.setItem(key,old)}
        catch(rollbackError){rollbackFailed=true}
      }
      return fail('storage_write_failed',{rollbackFailed});
    }
  }
  const api={VERSION,KEYS,emptyStores,normalizeStores,load,save};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.WorkoutStore=api;
})(typeof window!=='undefined'?window:this);
