package tj.shohin.tasbih
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.core.app.ActivityCompat
import java.util.Locale

data class Z(val name:String,val ar:String,val meaning:String,val aliases:List<String>)
val data=listOf(
Z("Субханаллах","سُبْحَانَ اللَّهِ","Пречист Аллах",listOf("سبحان الله","субханаллах")),
Z("Альхамдулиллях","الْحَمْدُ لِلَّهِ","Хвала Аллаху",listOf("الحمد لله","альхамдулиллях")),
Z("Аллаху Акбар","اللَّهُ أَكْبَرُ","Аллах Велик",listOf("الله أكبر","аллаху акбар")),
Z("Ля иляха илля-Ллах","لَا إِلَٰهَ إِلَّا اللَّهُ","Нет божества, кроме Аллаха",listOf("لا اله الا الله","لا إله إلا الله")),
Z("Астагфируллах","أَسْتَغْفِرُ اللَّهَ","Прошу прощения у Аллаха",listOf("استغفر الله","астагфируллах")),
Z("Ля хауля ва ля куввата илля биллях","لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ","Нет мощи и силы, кроме как у Аллаха",listOf("لا حول ولا قوة إلا بالله")),
Z("Субханаллахи ва бихамдихи","سُبْحَانَ اللَّهِ وَبِحَمْدِهِ","Пречист Аллах и хвала Ему",listOf("سبحان الله وبحمده")),
Z("Субханаллахиль-Азым","سُبْحَانَ اللَّهِ الْعَظِيمِ","Пречист Великий Аллах",listOf("سبحان الله العظيم")),
Z("Аллахумма салли аля Мухаммад","اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ","О Аллах, благослови Мухаммада",listOf("اللهم صل على محمد")),
Z("Рабби-гфир ли","رَبِّ اغْفِرْ لِي","Господи, прости меня",listOf("رب اغفر لي")),
Z("Бисмиллях","بِسْمِ اللَّهِ","С именем Аллаха",listOf("بسم الله")),
Z("ИншаАллах","إِنْ شَاءَ اللَّهُ","Если пожелает Аллах",listOf("إن شاء الله")),
Z("МашаАллах","مَا شَاءَ اللَّهُ","Так пожелал Аллах",listOf("ما شاء الله")),
Z("Аузу билляхи минаш-шайтанир-раджим","أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ","Прибегаю к защите Аллаха от шайтана",listOf("أعوذ بالله من الشيطان الرجيم")),
Z("Раббана атина","رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً","Господь наш, даруй благо в этом мире",listOf("ربنا آتنا في الدنيا حسنة")),
Z("Субхана Раббияль-Аля","سُبْحَانَ رَبِّيَ الْأَعْلَى","Пречист мой Господь Всевышний",listOf("سبحان ربي الأعلى")),
Z("Субхана Раббияль-Азым","سُبْحَانَ رَبِّيَ الْعَظِيمِ","Пречист мой Господь Великий",listOf("سبحان ربي العظيم")),
Z("Хасбияллаху ва ни'маль вакиль","حَسْبِيَ اللَّهُ وَنِعْمَ الْوَكِيلُ","Мне достаточно Аллаха, Он лучший Покровитель",listOf("حسبي الله ونعم الوكيل")),
Z("Йа Хаййу йа Каййум","يَا حَيُّ يَا قَيُّومُ","О Живой, Вседержитель",listOf("يا حي يا قيوم")),
Z("Аллахумма иннака афуввун","اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ","О Аллах, Ты Прощающий и любишь прощение",listOf("اللهم إنك عفو تحب العفو"))
)
fun norm(s:String)=s.lowercase(Locale.ROOT).replace(Regex("[ًٌٍَُِّْٰـ]"),"").replace("أ","ا").replace("إ","ا").replace("آ","ا").replace("ى","ي").replace(Regex("[^\\p{L}\\p{N} ]"),"").replace(Regex("\\s+")," ").trim()
class MainActivity:Activity(){
 var index=0;var count=0;var listening=false;var countedThisUtterance=false;var pendingAutoStart=false;var recognitionLanguage="ar-SA"
 var recognizer:SpeechRecognizer?=null
 var tone:ToneGenerator?=null
 var lastCountedAt=0L
 lateinit var countView:TextView;lateinit var status:TextView;lateinit var listenButton:Button
 val green=Color.rgb(11,59,50);val gold=Color.rgb(217,181,109)
 override fun onCreate(saved:Bundle?){super.onCreate(saved);window.statusBarColor=green;window.navigationBarColor=green;showZikrList()}
 fun wrap(v:Int)=(v*resources.displayMetrics.density).toInt()
 fun label(t:String,size:Float,color:Int=green)=TextView(this).apply{text=t;textSize=size;setTextColor(color);gravity=Gravity.CENTER;setPadding(8,10,8,10)}
 fun makeRoot()=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER_HORIZONTAL;setPadding(22,20,22,14);setBackgroundColor(Color.rgb(246,243,234))}
 fun makeButton(title:String,background:Int=green,onTap:()->Unit)=Button(this).apply{text=title;textSize=16f;setTextColor(Color.WHITE);setBackgroundColor(background);setOnClickListener{onTap()}}
 // First page: select one zikr.
 fun showZikrList(){
  stopRecognition(false)
  val root=makeRoot()
  root.addView(label("SHOHIN",14f,gold));root.addView(label("تَسْبِيح  •  ТАСБИХ",25f))
  root.addView(label("Выбери зикр для голосового подсчёта",15f,Color.DKGRAY))
  val scroll=ScrollView(this);val list=LinearLayout(this).apply{orientation=1}
  data.forEachIndexed{i,z->list.addView(makeButton(z.name+"\n"+z.ar){index=i;count=0;showCounterPage(true)},LinearLayout.LayoutParams(-1,wrap(76)).apply{bottomMargin=wrap(7)})}
  scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(label("После выбора откроется отдельная страница счётчика.",11f,Color.GRAY))
  setContentView(root)
 }
 // Second page: selected zikr, large counter and automatic microphone.
 fun showCounterPage(autoListen:Boolean){
  val root=makeRoot()
  root.addView(makeButton("←  К СПИСКУ ЗИКРОВ",Color.rgb(100,105,98)){showZikrList()},LinearLayout.LayoutParams(-1,wrap(48)))
  root.addView(label("SHOHIN TASBIH",14f,gold));root.addView(label(data[index].name,22f))
  val card=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(16,28,16,28);setBackgroundColor(green)}
  card.addView(label(data[index].ar,30f,Color.WHITE));card.addView(label(data[index].meaning,15f,Color.WHITE))
  countView=label("0",76f,gold);card.addView(countView);card.addView(label("ПОВТОРЕНИЙ",13f,Color.WHITE))
  root.addView(card,LinearLayout.LayoutParams(-1,0,1f).apply{topMargin=wrap(16);bottomMargin=wrap(12)})
  status=label("Подготовка микрофона…",14f,Color.DKGRAY);root.addView(status)
  listenButton=makeButton("🎙  НАЧАТЬ СЛУШАТЬ"){toggleListening()}
  root.addView(listenButton,LinearLayout.LayoutParams(-1,wrap(60)).apply{topMargin=wrap(8)})
  root.addView(makeButton("СБРОСИТЬ СЧЁТЧИК",Color.rgb(176,133,55)){count=0;countView.text="0";status.text="Счётчик сброшен."},LinearLayout.LayoutParams(-1,wrap(54)).apply{topMargin=wrap(8)})
  root.addView(makeButton(if(recognitionLanguage=="ar-SA")"ЯЗЫК РАСПОЗНАВАНИЯ: АРАБСКИЙ" else "ЯЗЫК РАСПОЗНАВАНИЯ: РУССКИЙ",Color.rgb(100,105,98)){
   recognitionLanguage=if(recognitionLanguage=="ar-SA")"ru-RU" else "ar-SA"
   if(listening){stopRecognition(false);startRecognition()} 
   else status.text="Выбран язык: "+if(recognitionLanguage=="ar-SA")"арабский" else "русский"
  },LinearLayout.LayoutParams(-1,wrap(48)).apply{topMargin=wrap(8)})
  root.addView(label("Говори выбранный зикр. Интернет-распознавание превратит речь в текст и проверит совпадение.",11f,Color.GRAY))
  setContentView(root)
  if(autoListen)requestPermissionAndStart()
 }
 fun requestPermissionAndStart(){
  if(ActivityCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
   pendingAutoStart=true;ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),7)
  }else startRecognition()
 }
 fun toggleListening(){if(listening)stopRecognition(true)else requestPermissionAndStart()}
 override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){
  super.onRequestPermissionsResult(r,p,g)
  if(r==7){if(g.isNotEmpty()&&g[0]==PackageManager.PERMISSION_GRANTED&&pendingAutoStart)startRecognition()
   else if(g.isEmpty()||g[0]!=PackageManager.PERMISSION_GRANTED)status.text="Разреши доступ к микрофону, чтобы считать голосом."
   pendingAutoStart=false}
 }
 fun startRecognition(){
  if(!SpeechRecognizer.isRecognitionAvailable(this)){status.text="На телефоне не найден сервис распознавания речи.";return}
  recognizer?.destroy();recognizer=SpeechRecognizer.createSpeechRecognizer(this)
  listening=true;listenButton.text="■  ОСТАНОВИТЬ ПРОСЛУШИВАНИЕ"
  status.text="Микрофон включён • онлайн-распознавание • "+if(recognitionLanguage=="ar-SA")"арабский" else "русский"
  recognizer?.setRecognitionListener(object:RecognitionListener{
   override fun onReadyForSpeech(p:Bundle?){if(listening)status.text="Слушаю… произноси зикр"}
   override fun onBeginningOfSpeech(){countedThisUtterance=false}
   override fun onRmsChanged(v:Float){};override fun onBufferReceived(b:ByteArray?){};override fun onEndOfSpeech(){}
   override fun onError(e:Int){if(listening)listenAgain()}
   override fun onResults(b:Bundle?){checkPhrase(b);if(listening)listenAgain()}
   override fun onPartialResults(b:Bundle?){checkPhrase(b)}
   override fun onEvent(t:Int,b:Bundle?){}
  })
  listenAgain()
 }
 fun listenAgain(){
  if(!listening)return
  countedThisUtterance=false
  val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{
   putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
   putExtra(RecognizerIntent.EXTRA_LANGUAGE,recognitionLanguage);putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
   putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,5);putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,false)
  }
  try{recognizer?.startListening(intent)}catch(e:Exception){status.text="Не удалось включить микрофон. Нажми «Начать слушать»."}
 }
 fun checkPhrase(bundle:Bundle?){
  if(countedThisUtterance)return
  val candidates=bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?:return
  val selected=data[index]
  for(candidate in candidates)if(matchesZikr(candidate,selected)){
   val now=SystemClock.elapsedRealtime()
   if(now-lastCountedAt<650L)return
   countedThisUtterance=true;lastCountedAt=now;count++;countView.text=count.toString();status.text="✓ Распознано: "+selected.name
   playCountSound();return
  }
 }
 fun matchesZikr(raw:String,z:Z):Boolean{
  val candidate=norm(raw);if(candidate.isBlank())return false
  val targets=(z.aliases+z.ar+z.name).map{norm(it)}.filter{it.isNotBlank()}
  if(targets.any{it==candidate||candidate.contains(it)})return true
  for(target in targets){
   if(target.length>=8&&similarity(candidate,target)>=0.78f)return true
   if(candidate.length>=target.length&&candidate.contains(target))return true
   val a=target.split(" ").filter{it.isNotBlank()}.toSet();val b=candidate.split(" ").filter{it.isNotBlank()}.toSet()
   if(a.size>=3&&a.count{it in b}.toFloat()/a.size>=0.80f)return true
  }
  return false
 }
 fun similarity(a:String,b:String):Float{
  if(a.isEmpty()||b.isEmpty())return 0f
  val previous=IntArray(b.length+1){it}
  for(i in a.indices){val current=IntArray(b.length+1);current[0]=i+1
   for(j in b.indices){val cost=if(a[i]==b[j])0 else 1;current[j+1]=minOf(current[j]+1,previous[j+1]+1,previous[j]+cost)}
   for(j in previous.indices)previous[j]=current[j]}
  return 1f-previous[b.length].toFloat()/maxOf(a.length,b.length).toFloat()
 }
 fun playCountSound(){
  try{if(tone==null)tone=ToneGenerator(AudioManager.STREAM_MUSIC,75);tone?.startTone(ToneGenerator.TONE_PROP_ACK,150)}catch(_:Exception){}
 }
 fun stopRecognition(showStatus:Boolean){
  listening=false;try{recognizer?.cancel();recognizer?.destroy()}catch(_:Exception){};recognizer=null
  if(::listenButton.isInitialized)listenButton.text="🎙  НАЧАТЬ СЛУШАТЬ"
  if(showStatus&&::status.isInitialized)status.text="Прослушивание остановлено"
 }
 override fun onDestroy(){stopRecognition(false);try{tone?.release()}catch(_:Exception){};tone=null;super.onDestroy()}
}
