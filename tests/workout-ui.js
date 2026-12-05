const UI=require('../app/src/main/assets/workout-ui.js');
let failed=0;function test(name,fn){try{if(!fn())throw new Error('assertion failed');console.log('PASS '+name)}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']')}}
test('converts Persian and Arabic-Indic digits to ASCII',()=>UI.asciiDigits('۱۲۳ ٤٥٦')==='123 456');
test('parses multiple reps and repeats a single weight',()=>{const x=UI.parseStrengthSets('12,10,8','20');return !!x&&x.length===3&&x[1].reps===10&&x[2].weight===20});
test('parses Persian digits and Persian comma',()=>{const x=UI.parseStrengthSets('۱۲،۱۰،۸','۰');return !!x&&x.map(s=>s.reps).join(',')==='12,10,8'});
test('rejects mismatched rep and weight lists',()=>UI.parseStrengthSets('12,10,8','20,15')===null);
test('rejects invalid strength values',()=>UI.parseStrengthSets('12,0,8','20')===null&&UI.parseStrengthSets('12,10','-1')===null);
test('builds valid cardio and walking entries',()=>{const x=UI.buildSessionEntry('walk1','walk',{minutes:'25',distance:'2.4'});return !!x&&x.durationMinutes===25&&x.distanceKm===2.4});
test('builds cardio entries from Persian digits',()=>{const x=UI.buildSessionEntry('walk1','walk',{minutes:'۲۵',distance:'۲٫۴'});return !!x&&x.durationMinutes===25&&x.distanceKm===2.4});
test('rejects invalid activity duration and distance',()=>UI.buildSessionEntry('walk1','walk',{minutes:'0',distance:'1'})===null&&UI.buildSessionEntry('walk1','cardio',{minutes:'20',distance:'-1'})===null);
if(failed)process.exitCode=1;
