package com.example.ui.theme

data class GrammarTopic(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val level: String // "A1", "A2", "B1", "B2"
)

val GrammarTopics = listOf(
    // A1
    GrammarTopic("a1_articles", "Definite & Indefinite Articles", "حروف تعریف معین و نامعین (der, die, das)", "A1"),
    GrammarTopic("a1_conjugation", "Verb Conjugation (Präsens)", "صرف فعل در زمان حال ساده", "A1"),
    GrammarTopic("a1_nominativ", "Nominative Case", "حالت فاعلی (Nominativ)", "A1"),
    GrammarTopic("a1_akkusativ", "Accusative Case", "حالت مفعولی مستقیم (Akkusativ)", "A1"),
    GrammarTopic("a1_pronouns", "Personal Pronouns", "ضمیرهای شخصی (ich, du, er, sie, es)", "A1"),
    GrammarTopic("a1_wquestions", "W-Questions", "جملات سوالی با کلمات پرسشی (W-Fragen)", "A1"),

    // A2
    GrammarTopic("a2_dativ", "Dative Case", "حالت مفعولی غیرمستقیم (Dativ)", "A2"),
    GrammarTopic("a2_prepositions", "Wechselpräpositionen (Two-Way)", "حروف اضافه دووجهی (Dativ/Akkusativ)", "A2"),
    GrammarTopic("a2_subordinate", "Subordinate Clauses (weil, dass)", "جملات پیرو با weil و dass", "A2"),
    GrammarTopic("a2_past", "Simple Past (war, hatte)", "زمان گذشته ساده (بودن و داشتن)", "A2"),
    GrammarTopic("a2_reflexive", "Reflexive Verbs", "افعال انعکاسی (sich waschen, sich freuen)", "A2"),
    GrammarTopic("a2_comparison", "Comparative & Superlative", "صفات تفضیلی و عالی (Komparativ / Superlative)", "A2"),

    // B1
    GrammarTopic("b1_passiv", "Passive Voice (Präsens)", "مجهول حال ساده (Passiv)", "B1"),
    GrammarTopic("b1_konjunktiv", "Konjunktiv II (Polite/Wish)", "حالت التزامی نوع دوم (خواهش مودبانه و آرزو)", "B1"),
    GrammarTopic("b1_relative", "Relative Clauses", "جملات موصولی (Relativsätze)", "B1"),
    GrammarTopic("b1_conjunctions", "Conjunctions (obwohl, seitdem)", "حروف ربط پیچیده (obwohl, seitdem, damit)", "B1"),
    GrammarTopic("b1_futur", "Future Tense (Futur I)", "زمان آینده ساده", "B1"),
    GrammarTopic("b1_genitiv", "Genitive Case", "حالت اضافه ملکیت (Genitiv)", "B1"),

    // B2
    GrammarTopic("b2_zustandspassiv", "Stative Passive (Zustandspassiv)", "مجهول حالتی (مجهول وضعیت)", "B2"),
    GrammarTopic("b2_konjunktiv1", "Konjunktiv I (Indirect Speech)", "حالت التزامی نوع اول (نقل قول غیرمستقیم)", "B2"),
    GrammarTopic("b2_participle", "Participle Attributes", "صفت‌های فاعلی و مفعولی ساخته شده از فعل", "B2"),
    GrammarTopic("b2_nominal", "Nominalization", "اسم‌سازی از افعال و صفات (Nominalisierung)", "B2"),
    GrammarTopic("b2_double_conn", "Double Connectors (je... desto)", "حروف ربط دوتایی (je... desto, entwedet... oder)", "B2"),
    GrammarTopic("b2_inf_ohne_zu", "Infinitive without 'zu'", "مصدر بدون zu با افعال حسی و حرکتی", "B2")
)
