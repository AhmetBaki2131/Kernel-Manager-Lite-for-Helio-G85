# BSD Brawl — Dostluk Odası Rakip Brawler Özelliği: Teknik Değerlendirme

## Hedef

A05 Brawl Custom için birincil araştırma hedefi, BSD Brawl yerelleştirmesinde şu anahtarlarla tanımlanan özelliğin teknik olarak değerlendirilmesidir:

- `ShowOpponentsInFriendlyRoom_name`
- `ShowOpponentsInFriendlyRoom_descEnabled`

Kullanıcının istediği deneyim, rakiplerin seçtiği Brawler karakterlerinin Brawl Stars'ın kendi Dostluk Odası arayüzünde görünmesidir. Ayrı bir yardımcı panel, bu hedefin yerine geçmez.

## Şu ana kadar doğrulanmış bulgular

1. Kullanıcının APK'dan paylaştığı `localization.json` çıktısında özellik adı ve açıklaması bulunuyor. İngilizce açıklama, Dostluk Odasında rakiplerin seçtiği Brawler'ların görülebileceğini söylüyor.
2. Kullanıcının paylaştığı APK dosya listesinde `classes.dex`, `classes2.dex`, `classes3.dex` ve `lib/arm64-v8a/libBSD.so` bulunuyordu. Bu, APK'nın çalıştırılabilir bileşenleri olduğunu gösterir; özelliğin veri kaynağını veya uygulama yöntemini tek başına kanıtlamaz.
3. Kullanıcının paylaştığı DEX metin aramasında `ShowOpponentsInFriendlyRoom` eşleşmesi çıkmadı. Bu sonuç özelliğin kodda bulunmadığını kanıtlamaz.
4. Depodaki mevcut kaynak kodunda `ShowOpponentsInFriendlyRoom` veya Dostluk Odası rakip seçimi entegrasyonu bulunamadı.
5. Üçüncü taraf BSD tanıtım sayfaları da bu özelliği Dostluk Odasında rakip Brawler'larını gösteren bir özellik olarak tanımlıyor. Bu sayfalar teknik dokümantasyon veya kaynak kod değildir:
   - https://bsdbrawl.org/
   - https://brawlmod.net/bsd-brawl/

## Teknik sonuç

Yerelleştirme anahtarı yalnızca kullanıcıya gösterilen metni doğrular. Rakibin seçimini hangi yetkili veri kaynağından aldığı, verinin ne zaman kullanılabilir olduğu ve oyun arayüzüne nasıl çizildiği hakkında bilgi vermez.

Bağımsız bir Android yardımcı uygulaması, Brawl Stars'ın başka bir uygulama içindeki özel oyun durumunu standart Android API'leriyle okuyamaz. Ekran üstü pencere kullanmak da tek başına rakip seçimini sağlamaz ve oyunun kendi arayüzüne gerçek bir bileşen eklemekle aynı şey değildir.

Bu nedenle şu anda A05 Brawl Custom içinde istenen özelliği gerçekten çalışır biçimde uygulayabileceğimizi söylemek için yeterli, izinli teknik arayüz veya veri kaynağı kanıtı yoktur.

## Güvenli geliştirme sınırları

- BSD Brawl'ın kapalı kaynak çalıştırılabilir kodunu veya yerel kütüphanelerini kopyalama.
- Brawl Stars uygulamasını yamalama, değiştirme veya yeniden paketleme.
- Oyun sürecine kod enjekte etme ya da oyun belleğini okuma.
- Özel oyun trafiğini yakalama, çözme, değiştirme veya yeniden oynatma.
- Anti-cheat mekanizmalarını aşma.
- Yalnızca açıkça izin verilmiş ve belgelenmiş bir arayüz varsa onu değerlendirme.
- BSD Brawl geliştiricilerinden yazılı izin veya açık lisanslı kaynak sağlanırsa, lisans koşullarına göre bağımsız uygulamaya uyarlama olanağını yeniden değerlendirme.

## Sonraki teknik adımlar

1. BSD Brawl geliştiricilerinden bu özelliğin veri kaynağını ve yeniden uygulama için izin/lisans durumunu sor.
2. Resmî veya açıkça yetkilendirilmiş bir API/SDK bulunup bulunmadığını doğrula.
3. Böyle bir arayüz yoksa, doğrudan oyun içi entegrasyonun mevcut sınırlar içinde uygulanamayacağını açıkça belgele; sahte veri veya çalışıyormuş gibi görünen demo sunma.
4. Kullanıcının ana hedefini koru. Ayrı panel veya manuel seçim ekranı ancak kullanıcı açıkça isterse alternatif olarak ele alınmalı.

## Durum

**Araştırma:** Kısmen tamamlandı; yerelleştirme metni doğrulandı.
**Uygulama:** Başlamadı; izinli veri arayüzü henüz doğrulanmadı.
**Doğrudan oyun içi görünüm:** Şu an kanıtlanmış biçimde mümkün değil.
