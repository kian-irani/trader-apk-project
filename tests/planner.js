const P=require('../app/src/main/assets/planner.js');
let failed=0;
function test(name,fn){try{if(!fn())throw new Error('assertion failed');console.log('PASS '+name)}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']')}}
const valid={id:'a1',title:'مطالعه',days:[0,2,4],start:480,duration:45,priority:'high',reminder:10,notes:'کتاب',enabled:true};
test('normalizes valid recurring task',()=>{const x=P.normalizeTask(valid);return x&&x.title==='مطالعه'&&x.days.join(',')==='0,2,4'&&x.priority==='high'});
test('rejects task without stable id',()=>P.normalizeTask({...valid,id:''})===null);
test('rejects empty title',()=>P.normalizeTask({...valid,title:'  '})===null);
test('rejects invalid time and duration',()=>P.normalizeTask({...valid,start:1440})===null&&P.normalizeTask({...valid,duration:4})===null);
test('deduplicates and bounds weekdays',()=>P.normalizeTask({...valid,days:[0,0,8,-1,6]}).days.join(',')==='0,6');
test('defaults invalid priority, category and reminder safely',()=>{const x=P.normalizeTask({...valid,priority:'urgent',category:'unknown',reminder:7});return x.priority==='normal'&&x.category==='personal'&&x.reminder===0});
test('preserves valid task category',()=>P.normalizeTask({...valid,category:'exercise'}).category==='exercise');
test('filters disabled and nonmatching tasks by day',()=>P.tasksForDay([valid,{...valid,id:'b',enabled:false},{...valid,id:'c',days:[1]}],0).length===1);
test('sorts daily tasks by start time',()=>P.tasksForDay([{...valid,id:'b',start:600},{...valid,id:'a',start:480}],0)[0][6]==='a'&&P.tasksForDay([ {...valid,category:'study'} ],0)[0][9]==='study');
test('uses stable task ID for completion key',()=>P.taskKey([480,525,'مطالعه',0,'',1,'a1'])==='task:a1');
test('keeps legacy fallback completion key',()=>P.taskKey([480,525,'مطالعه'])==='مطالعه480');
test('reminder lead crossing midnight rolls to previous weekday',()=>{const x=P.reminderTime([10,40,'آلارم',0,'',1,'a1',15]);return x.dayOffset===-1&&x.minute===1435});
test('detects overlapping activities',()=>P.findConflicts([[480,540,'a'],[520,600,'b']]).length===1);
test('does not flag adjacent activities',()=>P.findConflicts([[480,540,'a'],[540,600,'b']]).length===0);
if(failed)process.exitCode=1;
