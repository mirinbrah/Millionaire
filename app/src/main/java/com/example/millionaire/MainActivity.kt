package com.example.millionaire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.millionaire.data.QuestionDao
import com.example.millionaire.data.QuestionEntity
import com.example.millionaire.ui.theme.MillionaireTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dao: QuestionDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch(Dispatchers.IO) {
            val mockQuestions = listOf(
                // Уровень 1
                QuestionEntity(101, "Что из этого не является цитрусовым?", "Яблоко,Лимон,Апельсин,Мандарин", 0, 1),
                QuestionEntity(102, "Сколько цветов в радуге?", "5,6,7,8", 2, 1),
                // Уровень 2
                QuestionEntity(201, "Какой орган человека качает кровь?", "Легкие,Мозг,Сердце,Печень", 2, 2),
                QuestionEntity(202, "Столица Франции?", "Берлин,Лондон,Рим,Париж", 3, 2),
                // Уровень 3
                QuestionEntity(301, "Газ, необходимый для дыхания?", "Азот,Гелий,Кислород,Метан", 2, 3),
                QuestionEntity(302, "Сколько материков на Земле?", "4,5,6,7", 3, 3),
                // Уровень 4
                QuestionEntity(401, "Кто написал 'Колобок'?", "Пушкин,Народ,Толстой,Чехов", 1, 4),
                QuestionEntity(402, "Самая большая планета?", "Марс,Венера,Юпитер,Сатурн", 2, 4),
                // Уровень 5
                QuestionEntity(501, "Год первого полета человека в космос?", "1957,1961,1965,1969", 1, 5),
                QuestionEntity(502, "Химический символ золота?", "Ag,Fe,Au,Cu", 2, 5),
                // Уровень 6
                QuestionEntity(601, "Самое глубокое озеро?", "Виктория,Танганьика,Байкал,Чад", 2, 6),
                QuestionEntity(602, "Автор романа 'Преступление и наказание'?", "Толстой,Достоевский,Тургенев,Гоголь", 1, 6),
                // Уровень 7
                QuestionEntity(701, "Самая высокая гора?", "Эльбрус,Килиманджаро,Эверест,Монблан", 2, 7),
                QuestionEntity(702, "В каком океане находится Марианская впадина?", "Атлантический,Тихий,Индийский,Северный", 1, 7),
                // Уровень 8
                QuestionEntity(801, "Кто открыл закон тяготения?", "Эйнштейн,Ньютон,Галилей,Тесла", 1, 8),
                QuestionEntity(802, "Столица Японии?", "Сеул,Пекин,Токио,Бангкок", 2, 8),
                // Уровень 9
                QuestionEntity(901, "Страна - родина Олимпийских игр?", "Рим,Египет,Греция,Китай", 2, 9),
                QuestionEntity(902, "Сколько зубов у взрослого человека?", "28,30,32,36", 2, 9),
                // Уровень 10
                QuestionEntity(1001, "Жидкий металл при комнатной температуре?", "Медь,Ртуть,Олово,Свинец", 1, 10),
                QuestionEntity(1002, "Кто написал 'Лунную сонату'?", "Бах,Моцарт,Бетховен,Шопен", 2, 10),
                // Уровень 11
                QuestionEntity(1101, "Автор картины 'Мона Лиза'?", "Микеланджело,Рафаэль,Да Винчи,Тициан", 2, 11),
                QuestionEntity(1102, "Самое быстрое сухопутное животное?", "Лев,Тигр,Гепард,Страус", 2, 11),
                // Уровень 12
                QuestionEntity(1201, "Валюта Японии?", "Юань,Вон,Иена,Доллар", 2, 12),
                QuestionEntity(1202, "Первый президент США?", "Линкольн,Вашингтон,Джефферсон,Рузвельт", 1, 12),
                // Уровень 13
                QuestionEntity(1301, "Сколько костей в теле взрослого человека?", "150,206,300,250", 1, 13),
                QuestionEntity(1302, "Самый большой остров в мире?", "Мадагаскар,Гренландия,Исландия,Новая Гвинея", 1, 13),
                // Уровень 14
                QuestionEntity(1401, "Как называется прибор для измерения землетрясений?", "Барометр,Сейсмограф,Гигрометр,Термометр", 1, 14),
                QuestionEntity(1402, "В каком году произошла Великая французская революция?", "1775,1789,1804,1812", 1, 14),
                // Уровень 15
                QuestionEntity(1501, "Сколько элементов в первой таблице Менделеева?", "50,63,100,118", 1, 15),
                QuestionEntity(1502, "Какой химический элемент составляет 78% атмосферы?", "Кислород,Азот,Водород,Углекислый газ", 1, 15)
            )
            dao.insertQuestions(mockQuestions)
        }

        setContent {
            MillionaireTheme {
                GameScreen()
            }
        }
    }
}
