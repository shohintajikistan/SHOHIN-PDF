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
 var index=0; var count=0; var listening=false; var countedThisUtterance=false; var recognizer:SpeechRecognizer?=null
 lateinit var countView:TextView; lateinit var status:TextView; lateinit var phrase:TextView; lateinit var button:Button
 val green=Color.rgb(11,59,50); val gold=Color.rgb(217,181,109)
 override fun onCreate(saved:Bundle?){super.onCreate(saved); window.statusBarColor=green; window.navigationBarColor=green
 val root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER_HORIZONTAL;setPadding(22,24,22,12);setBackgroundColor(Color.rgb(246,243,234))}
 fun label(t:String,size:Float,color:Int=green)=TextView(this).apply{text=t;textSize=size;setTextColor(color);gravity=Gravity.CENTER;setPadding(4,8,4,8)}
 root.addView(label("SHOHIN",14f,gold));root.addView(label("تَسْبِيح  •  ТАСБИХ",25f))
 root.addView(label("Голосовой счётчик зикров",15f,Color.DKGRAY))
 val card=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(18,22,18,22);setBackgroundColor(green)}
 phrase=label(data[index].ar,30f,Color.WHITE);card.addView(phrase)
 card.addView(label(data[index].name,21f,gold))
 countView=label("0",68f,Color.WHITE);card.addView(countView)
 card.addView(label("ЦЕЛЬ: 33",13f,gold));root.addView(card)
 button=Button(this).apply{text="🎙 НАЧАТЬ СЛУШАТЬ";setTextColor(Color.WHITE);setBackgroundColor(green);setOnClickListener{toggle()}}
 root.addView(button,LinearLayout.LayoutParams(-1,wrap(58)).apply{topMargin=16})
 root.addView(Button(this).apply{text="＋  СЧИТАТЬ  +1";textSize=20f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(176,133,55));setOnClickListener{count++;countView.text=count.toString();status.text="Добавлено: 1"}},LinearLayout.LayoutParams(-1,wrap(72)).apply{topMargin=8})
 status=label("Выбери зикр и начни произносить",14f);root.addView(status)
 root.addView(Button(this).apply{text="Сбросить";setOnClickListener{count=0;countView.text="0"}})
 root.addView(label("СПИСОК ЗИКРОВ",17f))
 val scroll=ScrollView(this);val list=LinearLayout(this).apply{orientation=1}
 data.forEachIndexed{i,z->list.addView(Button(this).apply{text=z.name+"   •   "+z.ar;textSize=14f;setOnClickListener{stop();index=i;count=0;countView.text="0";phrase.text=z.ar;status.text="Выбран: "+z.name}})}
 scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(label("Офлайн зависит от поддержки арабской речи на устройстве. Счёт только при совпадении фразы.",10f,Color.GRAY))
 setContentView(root)
 }
 fun wrap(v:Int)= (v*resources.displayMetrics.density).toInt()
 fun toggle(){if(listening){stop();return};if(ActivityCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),7);return};start()}
 override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){super.onRequestPermissionsResult(r,p,g);if(r==7&&g.isNotEmpty()&&g[0]==PackageManager.PERMISSION_GRANTED)start()}
 fun start(){if(!SpeechRecognizer.isRecognitionAvailable(this)){status.text="Распознавание речи недоступно";return}
 val offline=android.os.Build.VERSION.SDK_INT>=31&&SpeechRecognizer.isOnDeviceRecognitionAvailable(this)
 recognizer?.destroy();recognizer=if(offline)SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else SpeechRecognizer.createSpeechRecognizer(this)
 listening=true;button.text="ОСТАНОВИТЬ СЛУШАНИЕ";status.text=if(offline)"Слушаю офлайн" else "Слушаю: офлайн-движок не найден, возможен интернет"
 recognizer?.setRecognitionListener(object:RecognitionListener{
 override fun onReadyForSpeech(p:Bundle?){ }
 override fun onBeginningOfSpeech(){countedThisUtterance=false}
 override fun onRmsChanged(v:Float){}
 override fun onBufferReceived(b:ByteArray?){}
 override fun onEndOfSpeech(){}
 override fun onError(e:Int){if(listening)listenAgain()}
 override fun onResults(b:Bundle?){checkPhrase(b);if(listening)listenAgain()}
 override fun onPartialResults(b:Bundle?){checkPhrase(b)}
 override fun onEvent(t:Int,b:Bundle?){}
 });listenAgain()
 }
 fun listenAgain(){if(!listening)return;countedThisUtterance=false;val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-SA");putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,5);putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true)};try{recognizer?.startListening(i)}catch(e:Exception){status.text="Не удалось запустить микрофон"}}
 fun checkPhrase(b:Bundle?){if(countedThisUtterance)return;val candidates=b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?:return;val z=data[index];for(s in candidates){if(matchesZikr(s,z)){countedThisUtterance=true;count++;countView.text=count.toString();status.text="Распознано: "+z.name+" ✓";return}}}
 fun matchesZikr(raw:String,z:Z):Boolean{val candidate=norm(raw);if(candidate.isBlank())return false;val targets=(z.aliases+z.ar).map{norm(it)};if(targets.any{it==candidate})return true;val words=candidate.split(" ").filter{it.isNotBlank()}.toSet();for(target in targets){val targetWords=target.split(" ").filter{it.isNotBlank()}.toSet();if(targetWords.isEmpty())continue;val matched=targetWords.count{it in words};val ratio=matched.toFloat()/targetWords.size.toFloat();if(targetWords.size<=2&&ratio==1f)return true;if(targetWords.size>2&&ratio>=0.75f)return true;if(target.length>=8&&similarity(candidate,target)>=0.82f)return true};return false}
 fun similarity(a:String,b:String):Float{if(a.isEmpty()||b.isEmpty())return 0f;val prev=IntArray(b.length+1){it};for(i in a.indices){val cur=IntArray(b.length+1);cur[0]=i+1;for(j in b.indices){val cost=if(a[i]==b[j])0 else 1;cur[j+1]=minOf(cur[j]+1,prev[j+1]+1,prev[j]+cost)};for(j in prev.indices)prev[j]=cur[j]};return 1f-prev[b.length].toFloat()/maxOf(a.length,b.length).toFloat()}
 fun stop(){listening=false;recognizer?.stopListening();recognizer?.destroy();recognizer=null;button.text="🎙 НАЧАТЬ СЛУШАТЬ";status.text="Прослушивание остановлено"}
 override fun onDestroy(){stop();super.onDestroy()}
}