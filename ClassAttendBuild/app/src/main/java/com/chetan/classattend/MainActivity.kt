package com.chetan.classattend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val Navy = Color(0xFF101B2D)
private val Orange = Color(0xFFFF8A32)
private val subjects = listOf("AML-II","GNN","Computer Vision","AI for EC","EAI&MI","RES","Soft Skills","EC Lab","MLMO Lab")
private data class Session(val subject:String,val time:String)
private val timetable = mapOf(
 "Monday" to listOf(Session("T&P","9:00–10:30"),Session("GNN","10:45–12:15"),Session("Computer Vision","1:15–2:45"),Session("EC Lab","3:00–4:30")),
 "Tuesday" to listOf(Session("AML-II","9:00–10:30"),Session("RES","10:45–12:15"),Session("AI for EC","1:15–2:45"),Session("T&P","3:00–4:30")),
 "Wednesday" to listOf(Session("Soft Skills","9:00–10:30"),Session("T&P","1:15–2:45"),Session("AML-II","3:00–4:30")),
 "Thursday" to listOf(Session("EAI&MI","9:00–10:30"),Session("EC Lab","10:45–12:15"),Session("GNN","1:15–2:45"),Session("RES","3:00–4:30")),
 "Friday" to listOf(Session("Computer Vision","9:00–10:30"),Session("EAI&MI","10:45–12:15"),Session("T&P","1:15–2:45"),Session("AI for EC","3:00–4:30"))
)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent { MaterialTheme(colorScheme=darkColorScheme(primary=Orange,background=Navy,surface=Color(0xFF20334D))){ AttendanceApp() } }
 }
}

@Composable private fun AttendanceApp(){
 val ctx=androidx.compose.ui.platform.LocalContext.current
 val prefs=remember{ctx.getSharedPreferences("classattend_local",0)}
 var ready by remember{mutableStateOf(prefs.getBoolean("ready",false))}
 var name by remember{mutableStateOf(prefs.getString("name","")?:"")}
 var roll by remember{mutableStateOf(prefs.getString("roll","")?:"")}
 var batch by remember{mutableStateOf(prefs.getString("batch","Batch 1")?:"Batch 1")}
 var refresh by remember{mutableIntStateOf(0)}
 var initialTotal by remember{mutableStateOf(subjects.associateWith{prefs.getInt("total_$it",0)})}
 var initialAtt by remember{mutableStateOf(subjects.associateWith{prefs.getInt("att_$it",0)})}
 fun total(s:String)=prefs.getInt("total_$s",0)
 fun att(s:String)=prefs.getInt("att_$s",0)
 fun save(s:String,t:Int,a:Int){prefs.edit().putInt("total_$s",t.coerceAtLeast(0)).putInt("att_$s",a.coerceIn(0,t.coerceAtLeast(0))).apply();refresh++}
 if(!ready){
  Setup(name,{name=it},roll,{roll=it},batch,{batch=it},initialTotal,{initialTotal=it},initialAtt,{initialAtt=it}){
   val e=prefs.edit().putString("name",name).putString("roll",roll).putString("batch",batch).putBoolean("ready",true)
   subjects.forEach{s->e.putInt("total_$s",initialTotal[s]?:0).putInt("att_$s",(initialAtt[s]?:0).coerceIn(0,initialTotal[s]?:0))}
   e.apply();ready=true
  }
 }else{
  Home(name,roll,batch,refresh,total={total(it)},att={att(it)},marked={prefs.getBoolean("done_$it",false)},mark={key,s,present->
   if(!prefs.getBoolean("done_$key",false)){save(s,total(s)+2,att(s)+if(present)2 else 0);prefs.edit().putBoolean("done_$key",true).apply();refresh++}
  },reset={prefs.edit().clear().apply();ready=false})
 }
}

@Composable private fun Setup(name:String,onName:(String)->Unit,roll:String,onRoll:(String)->Unit,batch:String,onBatch:(String)->Unit,
 totals:Map<String,Int>,onTotals:(Map<String,Int>)->Unit,attended:Map<String,Int>,onAttended:(Map<String,Int>)->Unit,finish:()->Unit){
 var show by remember{mutableStateOf(false)}
 Box(Modifier.fillMaxSize()){
  Image(painterResource(R.drawable.campus),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
  Box(Modifier.fillMaxSize().background(Navy.copy(alpha=.9f)))
  LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   item{Text("ClassAttend",fontSize=30.sp,fontWeight=FontWeight.Bold,color=Color.White);Text("PBR VITS • AIML • III-II • Siri",color=Color.LightGray);Text("Create your local profile",fontSize=19.sp,color=Color.White)}
   item{OutlinedTextField(name,onName,label={Text("Student name")},modifier=Modifier.fillMaxWidth())}
   item{OutlinedTextField(roll,onRoll,label={Text("Roll number")},modifier=Modifier.fillMaxWidth())}
   item{Text("Lab batch",color=Color.White);Row(verticalAlignment=Alignment.CenterVertically){listOf("Batch 1","Batch 2").forEach{b->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(batch==b,{onBatch(b)});Text(b,color=Color.White)}}}}
   item{OutlinedButton(onClick={show=!show},modifier=Modifier.fillMaxWidth()){Text(if(show)"Hide previous attendance" else "Enter previous attendance (optional)")}}
   if(show){
    item{Text("Enter actual periods (not sessions). Attended must not exceed conducted.",color=Color.LightGray)}
    items(subjects){s->Column(Modifier.fillMaxWidth().background(Color.White.copy(alpha=.1f),RoundedCornerShape(12.dp)).padding(10.dp)){
     Text(s,color=Color.White,fontWeight=FontWeight.Bold)
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
      OutlinedTextField((totals[s]?:0).toString(),{onTotals(totals+(s to (it.toIntOrNull()?.coerceAtLeast(0)?:0)))},label={Text("Conducted")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
      OutlinedTextField((attended[s]?:0).toString(),{onAttended(attended+(s to (it.toIntOrNull()?.coerceAtLeast(0)?:0)))},label={Text("Attended")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
     }
    }}
   }
   item{Button(onClick=finish,enabled=name.isNotBlank()&&roll.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Start tracking")}}
  }
 }
}

@Composable private fun Home(name:String,roll:String,batch:String,refresh:Int,total:(String)->Int,att:(String)->Int,marked:(String)->Boolean,mark:(String,String,Boolean)->Unit,reset:()->Unit){
 var day by remember{mutableStateOf(LocalDate.now().dayOfWeek.name.lowercase().replaceFirstChar{it.uppercase()}.let{if(it in timetable.keys)it else "Monday"})}
 var saturdayAs by remember{mutableStateOf("Monday")}
 var saturdayHoliday by remember{mutableStateOf(false)}
 var holiday by remember{mutableStateOf(false)}
 var date by remember{mutableStateOf(LocalDate.now().toString())}
 val sessions=if(day=="Saturday"){if(saturdayHoliday) emptyList() else timetable[saturdayAs].orEmpty()}else timetable[day].orEmpty()
 val overallTotal=subjects.sumOf{total(it)};val overallAtt=subjects.sumOf{att(it)}
 val pct=if(overallTotal==0)0.0 else overallAtt*100.0/overallTotal
 val guidance=if(overallTotal==0)"Add your previous attendance to begin" else if(pct>=75){
  val skip=kotlin.math.floor((overallAtt-.75*overallTotal)/1.5).toInt().coerceAtLeast(0)
  "You can skip $skip sessions and remain at/above 75%"
 }else{
  val need=kotlin.math.ceil((.75*overallTotal-overallAtt)/.5).toInt().coerceAtLeast(0)
  "Attend $need consecutive sessions to reach 75%"
 }
 Box(Modifier.fillMaxSize()){
  Image(painterResource(R.drawable.campus),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
  Box(Modifier.fillMaxSize().background(Navy.copy(alpha=.92f)))
  LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   item{
    Text("ClassAttend",fontSize=28.sp,fontWeight=FontWeight.Bold,color=Color.White)
    Text("$name • $roll • $batch",color=Color.LightGray)
    Image(painterResource(R.drawable.classroom),null,Modifier.fillMaxWidth().height(112.dp),contentScale=ContentScale.Crop)
    Text("Date (YYYY-MM-DD)",color=Color.White)
    OutlinedTextField(date,{date=it},modifier=Modifier.fillMaxWidth(),singleLine=true)
   }
   item{Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF20334D))){Column(Modifier.fillMaxWidth().padding(16.dp)){
    Text("OVERALL ATTENDANCE",color=Color.LightGray);Text(String.format("%.1f%%",pct),fontSize=38.sp,fontWeight=FontWeight.Bold,color=if(pct>=75)Color(0xFF78E0A0) else Color(0xFFFFB36B))
    LinearProgressIndicator(progress={(pct/100).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
    Text("$overallAtt attended / $overallTotal conducted periods",color=Color.White);Text(guidance,color=Color(0xFFFFC28C),fontWeight=FontWeight.SemiBold);Text("One timetable session = 2 periods",color=Color.LightGray,fontSize=11.sp)
   }}}
   item{Text("Select day",color=Color.White,fontWeight=FontWeight.Bold);Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){listOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday").forEach{d->FilterChip(day==d,{day=d;holiday=false},{Text(d.take(3))})}}}
   if(day=="Saturday")item{Row(verticalAlignment=Alignment.CenterVertically){Checkbox(saturdayHoliday,{saturdayHoliday=it});Text("Saturday holiday",color=Color.White)}
    if(!saturdayHoliday){Text("Use this weekday timetable:",color=Color.White);Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){listOf("Monday","Tuesday","Wednesday","Thursday","Friday").forEach{d->FilterChip(saturdayAs==d,{saturdayAs=d},{Text(d.take(3))})}}}
   }else item{Row(verticalAlignment=Alignment.CenterVertically){Checkbox(holiday,{holiday=it});Text("Mark $day as holiday",color=Color.White)}}
   item{Text("Sessions",fontSize=18.sp,fontWeight=FontWeight.Bold,color=Color.White)}
   if(holiday||(day=="Saturday"&&saturdayHoliday))item{Text("Holiday — no periods counted.",color=Color(0xFF91E3AD))}
   else items(sessions.filter{it.subject!="T&P"}.map { session ->
    val labDay = if(day=="Saturday") saturdayAs else day
    if(session.subject=="EC Lab" && labDay=="Monday" && batch=="Batch 1") session.copy(subject="MLMO Lab")
    else if(session.subject=="EC Lab" && labDay=="Thursday" && batch=="Batch 2") session.copy(subject="MLMO Lab")
    else session
   }){s->
    val key="$date|$day|${if(day=="Saturday")saturdayAs else day}|${s.time}|${s.subject}"
    Card(colors=CardDefaults.cardColors(containerColor=Color(0xEE20334D))){Column(Modifier.fillMaxWidth().padding(12.dp)){
     Text(s.subject,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Text(s.time,color=Color.LightGray);Text("One tap records 2 periods",color=Color.LightGray,fontSize=11.sp)
     if(marked(key))Text("Recorded for this date",color=Color(0xFF91E3AD)) else Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
      Button(onClick={mark(key,s.subject,true)},modifier=Modifier.weight(1f)){Text("Present")}
      OutlinedButton(onClick={mark(key,s.subject,false)},modifier=Modifier.weight(1f)){Text("Absent")}
     }
    }}
   }
   item{Text("Subject attendance",fontSize=18.sp,fontWeight=FontWeight.Bold,color=Color.White)}
   items(subjects){s->val t=total(s);val a=att(s);val p=if(t==0)0.0 else a*100.0/t
    Card(colors=CardDefaults.cardColors(containerColor=Color(0xDD20334D))){Column(Modifier.fillMaxWidth().padding(12.dp)){
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(s,color=Color.White,fontWeight=FontWeight.SemiBold);Text(String.format("%.1f%%",p),color=if(p>=75)Color(0xFF91E3AD) else Color(0xFFFFB36B))}
     Text("$a / $t periods",color=Color.LightGray,fontSize=12.sp)
    }}
   }
   item{OutlinedButton(onClick=reset,modifier=Modifier.fillMaxWidth()){Text("Reset profile / edit starting attendance")};Text("Saved only on this phone • Works offline",color=Color.LightGray,fontSize=11.sp)}
  }
 }
}
