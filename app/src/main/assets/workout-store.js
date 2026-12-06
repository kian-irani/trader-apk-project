// Versioned, validated and crash-recoverable storage for workout data.
(function(root){
  const VERSION=1;
  const KEYS={exercises:'exercises',plans:'workoutPlans',sessions:'workoutSessions',version:'workoutSchemaVersion',journal:'workoutStoreJournal'};
  const DATA_KEYS=[KEYS.exercises,KEYS.plans,KEYS.sessions,KEYS.version];
  function model(explicit){if(explicit)return explicit;if(root.Workouts)return root.Workouts;if(typeof require==='function')return require('./workouts.js');return null;}
  function emptyStores(){return {exercises:[],plans:[],sessions:[]};}
  function fail(error,extra){return Object.assign({ok:false,error:error},extra||{});}
  function uniqueIds(rows){const ids=rows.map(x=>x.id);return new Set(ids).size===ids.length;}
  function normalizeStores(input,W){
    if(!W)return fail('model_unavailable');
    if(!input||typeof input!=='object'||Array.isArray(input)||!Array.isArray(input.exercises)||!Array.isArray(input.plans)||!Array.isArray(input.sessions))return fail('invalid_shape');
    const exercises=input.exercises.map(x=>W.normalizeExercise(x,x&&x.id));
    const plans=input.plans.map(x=>W.normalizePlan(x,x&&x.id));
    const sessions=input.sessions.map(x=>W.normalizeSession(x));
    if(exercises.some(x=>!x)||plans.some(x=>!x)||sessions.some(x=>!x))return fail('invalid_data');
    if(!uniqueIds(exercises)||!uniqueIds(plans)||!uniqueIds(sessions))return fail('duplicate_id');
    if(!W.validateStores({exercises:exercises,plans:plans,sessions:sessions}))return fail('invalid_data');
    const byId=new Map(exercises.map(x=>[x.id,x]));
    for(const plan of plans)for(const item of plan.items){const exercise=byId.get(item.exerciseId);if(!exercise)return fail('invalid_reference',{id:item.exerciseId,source:'plan'});if(exercise.type!=='strength')return fail('invalid_reference',{id:item.exerciseId,source:'plan_type'});}
    for(const session of sessions)for(const entry of session.entries){const exercise=byId.get(entry.exerciseId);if(!exercise)return fail('invalid_reference',{id:entry.exerciseId,source:'session'});if(exercise.type!==entry.type)return fail('invalid_reference',{id:entry.exerciseId,source:'session_type'});}
    return {ok:true,stores:{exercises:exercises,plans:plans,sessions:sessions}};
  }
  function recover(storage){
    let raw;
    try{raw=storage.getItem(KEYS.journal);}catch(e){return fail('storage_read_failed',{key:KEYS.journal});}
    if(raw===null)return {ok:true,recovered:false};
    let journal;
    try{journal=JSON.parse(raw);}catch(e){return fail('invalid_journal');}
    if(!journal||typeof journal!=='object'||Array.isArray(journal)||!DATA_KEYS.every(k=>Object.prototype.hasOwnProperty.call(journal,k)&&(journal[k]===null||typeof journal[k]==='string')))return fail('invalid_journal');
    try{
      DATA_KEYS.forEach(k=>{if(journal[k]===null)storage.removeItem(k);else storage.setItem(k,journal[k]);});
      storage.removeItem(KEYS.journal);
      return {ok:true,recovered:true};
    }catch(e){return fail('recovery_failed');}
  }
  function readKey(storage,key,fallback){
    let raw;try{raw=storage.getItem(key);}catch(e){return fail('storage_read_failed',{key:key});}
    if(raw===null)return {ok:true,value:fallback,present:false,raw:null};
    try{return {ok:true,value:JSON.parse(raw),present:true,raw:raw};}catch(e){return fail('invalid_json',{key:key});}
  }
  function load(storage,explicitModel){
    const W=model(explicitModel);
    if(!storage||typeof storage.getItem!=='function'||typeof storage.setItem!=='function'||typeof storage.removeItem!=='function')return fail('storage_unavailable');
    const recovered=recover(storage);if(!recovered.ok)return recovered;
    const ex=readKey(storage,KEYS.exercises,[]),pl=readKey(storage,KEYS.plans,[]),se=readKey(storage,KEYS.sessions,[]);
    if(!ex.ok)return ex;if(!pl.ok)return pl;if(!se.ok)return se;
    const vr=readKey(storage,KEYS.version,0);if(!vr.ok)return vr;
    if(!Number.isInteger(vr.value)||vr.value<0)return fail('invalid_version');
    if(vr.value>VERSION)return fail('unsupported_version',{storedVersion:vr.value,currentVersion:VERSION});
    const normalized=normalizeStores({exercises:ex.value,plans:pl.value,sessions:se.value},W);if(!normalized.ok)return normalized;
    const hasData=ex.present||pl.present||se.present;
    const needsMigration=vr.value<VERSION&&(hasData||vr.present);
    if(needsMigration){const migrated=save(storage,normalized.stores,W);if(!migrated.ok)return fail('migration_write_failed',{cause:migrated.error,rollbackFailed:migrated.rollbackFailed});return {ok:true,stores:normalized.stores,migrated:true,version:VERSION,recovered:recovered.recovered};}
    return {ok:true,stores:normalized.stores,migrated:false,version:vr.value,recovered:recovered.recovered};
  }
  function save(storage,input,explicitModel){
    const W=model(explicitModel);
    if(!storage||typeof storage.getItem!=='function'||typeof storage.setItem!=='function'||typeof storage.removeItem!=='function')return fail('storage_unavailable');
    const pending=recover(storage);if(!pending.ok)return pending;
    const normalized=normalizeStores(input,W);if(!normalized.ok)return normalized;
    const stores=normalized.stores;
    const entries=[
      [KEYS.exercises,JSON.stringify(stores.exercises)],
      [KEYS.plans,JSON.stringify(stores.plans)],
      [KEYS.sessions,JSON.stringify(stores.sessions)],
      [KEYS.version,JSON.stringify(VERSION)]
    ];
    const previous={};
    try{DATA_KEYS.forEach(k=>{previous[k]=storage.getItem(k);});}catch(e){return fail('storage_read_failed');}
    // Write-ahead journal lets the next app launch recover if Android is killed mid-commit.
    try{storage.setItem(KEYS.journal,JSON.stringify(previous));}catch(e){return fail('storage_journal_failed');}
    try{
      entries.forEach(([key,value])=>storage.setItem(key,value));
      storage.removeItem(KEYS.journal);
      return {ok:true,stores:stores,version:VERSION};
    }catch(e){
      let rollbackFailed=false;
      DATA_KEYS.forEach(k=>{try{if(previous[k]===null)storage.removeItem(k);else storage.setItem(k,previous[k]);}catch(rollbackError){rollbackFailed=true;}});
      if(!rollbackFailed){try{storage.removeItem(KEYS.journal);}catch(cleanupError){rollbackFailed=true;}}
      return fail('storage_write_failed',{rollbackFailed:rollbackFailed});
    }
  }
  function createRepository(storage,explicitModel){return {load:function(){return load(storage,explicitModel);},save:function(stores){return save(storage,stores,explicitModel);}};}
  const api={VERSION:VERSION,KEYS:KEYS,emptyStores:emptyStores,normalizeStores:normalizeStores,load:load,save:save,recover:recover,createRepository:createRepository};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.WorkoutStore=api;
})(typeof window!=='undefined'?window:this);
