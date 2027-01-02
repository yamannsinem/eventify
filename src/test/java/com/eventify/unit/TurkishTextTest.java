package com.eventify.unit;

import com.eventify.event.TurkishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("TurkishText birim testleri")
class TurkishTextTest {

    @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
    @CsvSource({
            "Kâğıt Ev, kagit ev",
            "Millî Parklar, milli parklar",
            "Mahkûm, mahkum",
            "ÇOCUK TİYATROSU, cocuk tiyatrosu",
            "IŞIK GÖSTERİSİ, isik gosterisi",
            "  Şarkılar  , sarkilar",
            "İstanbul, istanbul"
    })
    @DisplayName("Arama ve isim karşılaştırma anahtarı Türkçe harfleri, şapkalı harfleri ve büyük harfleri düz küçük harfe çevirir")
    @Tag("F-06")
    @Tag("F-09")
    void key_flattensTurkishLetters(String value, String expected) {
        assertEquals(expected, TurkishText.key(value));
    }

    @ParameterizedTest(name = "\"{0}\" ile \"{1}\" aynı isim mi: {2}")
    @CsvSource({
            "Kent Tiyatrosu, KENT TİYATROSU, true",
            "Kent Tiyatrosu, kent tiyatrosu, true",
            "Gri Kuşlar, GRİ KUŞLAR, true",
            "Gri Kuşlar, Gri Kuşlar Orkestrası, false",
            "Kent Tiyatrosu, , false"
    })
    @DisplayName("İki isim büyük küçük harf ve Türkçe karakter farkı gözetilmeden karşılaştırılır")
    @Tag("F-09")
    void sameName_ignoresCaseAndTurkishLetters(String first, String second, boolean same) {
        assertEquals(same, TurkishText.sameName(first, second));
    }
}
