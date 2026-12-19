# BSD Brawl `ShowOpponentsInFriendlyRoom` — APK incelemesi ve uygulanabilirlik

> Historical research only. This feature is explicitly out of scope for the
> current project; see [A05 Brawl Custom scope](A05-BRAWL-CUSTOM-SCOPE.md).

## İncelenen materyal ve sınırlar

- APK: `/storage/emulated/0/Download/Telegram/bsd_brawl_v70.888.apk`
- Paket: `bsd.suitcase.release`, sürüm `70.888` / versionCode `70888`, minSdk 28, targetSdk 36, yalnızca arm64-v8a yerel kodu.
- APK ZIP içeriği doğrudan okundu; `AndroidManifest.xml`, üç DEX dosyası, `lib/arm64-v8a/libBSD.so`, BSD varlıkları ve ilgili CSV/TOML listeleri incelendi. APK yeniden paketlenmedi; özel ağ verisi veya oyun belleği okunmadı.
- Ayrıca depoda sağlanan `A05_BSD_Research/assets/bsd/internal/localization.json`, `assets/bsd/README.txt`, `assets/csv_logic/characters.csv` ve `battle_feats.csv` okundu.
- Bu statik inceleme, çalışma anındaki davranışı gözlemlemez ve BSD'nin kapalı kaynak kodunu tersine mühendislikle çözmez. İlgili kaynak kodu, protokol kaydı veya uygulama ekran videosu sağlanmadığından canlı veri akışı hakkında kesin sonuç çıkarılamaz.

Kanıt seviyeleri bu raporda **Doğrulandı**, **Güçlü kanıt var**, **Olası**, **Bilinmiyor** ve **Mevcut kanıtlarla mümkün görünmüyor** olarak kullanılır. “Bilinmiyor”, özelliğin çalışmadığı anlamına gelmez.

## APK'da doğrudan gözlenenler

1. `assets/bsd/internal/localization.json` içinde `ShowOpponentsInFriendlyRoom_name` ve `ShowOpponentsInFriendlyRoom_descEnabled` anahtarları bulunuyor. İngilizce açıklama, Dostluk Odasında rakiplerin seçtiği Brawler'ları göstermekten söz ediyor. Bu yalnızca kullanıcıya sunulan iddiayı ve ayarı doğrular.
2. APK'da `assets/bsd/internal/config.json.crypt` adlı 158,857 baytlık opak/şifreli bir BSD yapılandırma dosyası, `lib/arm64-v8a/libBSD.so` yerel kütüphanesi ve üç DEX dosyası var. Şifreli dosyanın içeriği okunmadı; bu nedenle ayarın orada bulunduğu, nasıl saklandığı veya hangi bileşenin kullandığı kanıtlanmış değildir.
3. `assets/bsd/mods/mods.json`, `BSDCsvPatches` adlı veri/varlık yamasını ve isteğe bağlı başka mod paketlerini listeliyor. CSV yama manifesti karakterler ve görsel/oyun tanım tabloları gibi statik içerikleri sayıyor; rakip seçimlerini taşıyan bir canlı kaynak göstermiyor.
4. `assets/csv_logic/characters.csv` karakter tanımları (ör. `Name`, `InstanceID`, `ItemName`, saldırı/özel yetenek ve görünüm alanları) içeriyor. `battle_feats.csv` ise maç sonu özellik adlarıdır. Bu tablolar Brawler kimliğini oyun verilerine eşlemeye yarayabilir; belirli bir oda oyuncusunun seçimini içermez.
5. DEX sabit metinlerinde `ShowOpponentsInFriendlyRoom` anahtarı bulunmadı. `libBSD.so` metinleri arasında da bu özellik adına rastlanmadı. Bu negatif arama, kodun bulunmadığını göstermez: adlar gizlenmiş/şifrelenmiş, parçalanmış veya başka kod yolunda olabilir.
6. APK manifesti uygulama sınıfı olarak `com.supercell.titan.TitanApplication`, etkinlikler olarak `bsd.suitcase.MainActivity` ve `com.supercell.brawlstars.GameApp`, ayrıca `libBSD.so` kütüphanesini bildiriyor. Bu, APK'da oyun motoru istemcisi ve BSD'ye ait native bileşen bulunduğunu doğrular; `ShowOpponentsInFriendlyRoom` işlevinin bunlardan hangisinde olduğunu veya nasıl çalıştığını göstermez. Manifestte `com.supercell.brawlstars` için package visibility bildirimi ve INTERNET izni de var; bunlar tek başına oyun belleği, özel veri ya da oda seçimlerine erişim sağlamaz.
7. `assets/bsd/README.txt` yalnızca `credits.json` ve `doNotPatch.json` dosyalarını açıklar. Bu iki dosya özelliğin veri kaynağı ya da çalışma mantığı için kanıt değildir.

## Araştırma sorularının yanıtları

| Soru | Değerlendirme | Kanıt seviyesi |
|---|---|---|
| 1. Hangi bileşenlerle ilişkili? | Ayar BSD localization'ında; aynı APK `TitanApplication`, `bsd.suitcase.MainActivity`, `GameApp`, DEX kodu ve `libBSD.so` içeriyor. Bu uygulama bileşenleri var, fakat özelliğe hangi bileşenin sahip olduğu statik incelemede ayrıştırılamadı. | Varlıklar **Doğrulandı**; özellik kodunun yeri **Bilinmiyor** |
| 2. Ayar nerede tutuluyor? | `config.json.crypt` adlı şifreli yapılandırma dosyasının varlığı doğrulandı. Ayarın bu dosyada mı, uygulama içi tercihlerde mi, yoksa başka bir yerde mi saklandığı bilinmiyor. Dosyayı çözmek veya ayarın çalışma anındaki depolamasını izlemek için izinli kanıt yok. | **Bilinmiyor** |
| 3. Rakip seçimlerinin kaynağı ne? | APK içindeki görünür dosyalardan canlı seçim kaynağı tespit edilemedi. BSD'nin oyun istemcisinin oda durumunu kullanması makul bir olasılıktır; kanıtlanmış değildir. | **Bilinmiyor** |
| 4. İstemcide zaten görünür veriler mi? | Dostluk Odasında oyuncu seçiminin oyun istemcisine iletilmesi olasıdır; fakat rakip Brawler seçiminin tüm katılımcılara istemci tarafında verildiği veya normal arayüzde gösterildiği bu materyallerle doğrulanmadı. | **Olası** (kanıt düzeyi düşük) |
| 5. Resmî API/veri kaynağı var mı? | Supercell'in resmî Brawl Stars API portalı mevcut. Portalın genel amacı harici entegrasyonlar için oyun verisi sunmaktır; incelenen belgelerde canlı Dostluk Odası seçimlerini sağlayan bir arayüz bulunmadı. Profil ve maç geçmişi gibi veriler canlı oda durumuna eşdeğer değildir. | API'nin varlığı **Doğrulandı**; oda seçimleri için kullanılabilirliği **Mevcut kanıtlarla mümkün görünmüyor** |
| 6. BSD'ye özel sunucu/istemci mekanizması var mı? | BSD'ye ait yerel kütüphane ve şifreli ayar paketi var. Özel sunucu, ayrı protokol veya bu özelliğe ait belirli bir istemci kancası tespit edilmedi. Paket izinleri tek başına böyle bir mekanizma göstermez. | **Bilinmiyor** |
| 7. Brawler, yıldız gücü, gadget, ekipman ilişkisi nasıl? | Statik karakter/öğe tabloları kimlikleri ve özellik tanımlarını eşlemek için kullanılabilir. Rakip oyuncu başına seçilmiş yıldız gücü, gadget veya ekipmanın kaynağı ve eşleme zinciri incelenen varlıklarda yok. | Statik tanımlar **Doğrulandı**; rakip seçimine bağlanması **Bilinmiyor** |
| 8. Yalnızca Dostluk Odasında mı çalışıyor? | Yerelleştirme açıklaması ve anahtar adı Dostluk Odasını kapsam olarak söylüyor. Bunun oyunda zorunlu koşul olduğunu veya başka modlarda çalışmadığını uygulamalı olarak doğrulayan kanıt yok. | Açıklama **Doğrulandı**; gerçek kapsam **Olası** |
| 9. Güncellemelerde hangi durumlar dikkate alınıyor? | DEX'te seçim/oda durum yönetimine ait bir uygulama bulunamadı. Oyuncu seçimini değiştirme, seçim iptali, boş durum, bağlantı kesilmesi, oda kapanması, takım değişimi veya eski veriyi temizleme davranışı bilinmiyor. | **Bilinmiyor** |
| 10. Bağımsız olarak yapılabilir mi? | A05 Brawl Custom ayrı bir Android uygulaması; manifestinde oyun entegrasyonu veya izinli oda veri arayüzü yok. Resmî API canlı oda seçimlerini vermiyor. Oyunun kendi arayüzüne entegrasyon için oyun istemcisini değiştirme veya özel/gizli durum erişimi gerekir gibi görünüyor; mevcut güvenli sınırlar altında uygulanabilir veri yolu yok. | Mevcut materyalle **Mevcut kanıtlarla mümkün görünmüyor** |

## İzinli dış veri ve ürün sınırı

Supercell'in [Brawl Stars API portalı](https://developer.brawlstars.com/) resmî geliştirici hizmetini sunuyor. Bu incelemede portalda, açık Dokümanlarda veya sağlanan APK varlıklarında canlı Dostluk Odası seçimleri için resmî bir arayüz doğrulanmadı. Resmî maç geçmişinde daha önce oynanmış maçların oyuncu/Brawler bilgileri bulunabilmesi, devam eden bir odadaki seçimleri bildirmez. Bu nedenle API yanıtlarından güncel oda seçimi türetmeye çalışmak doğru veri kaynağı olmaz.

Rakip seçimi gerçekten oyunun istemcisine gönderiliyor olsa bile, bu bilginin istemciye verilmesi ve normal arayüzde gösterilmesi aynı şey değildir. BSD'nin seçimi açığa çıkarma yöntemi APK'daki mevcut metin ve statik dosyalardan belirlenemedi. Gizli ağ trafiği, paket çözme/değiştirme/tekrar oynatma, kimlik bilgisi çıkarma, oyun belleğini okuma, kod enjeksiyonu, istemciyi yamalama ve anti-cheat atlatma bu çalışmanın dışında tutuldu.

## A05 Brawl Custom entegrasyon kararı

Kullanıcının istediği çıktı Brawl Stars'ın kendi Dostluk Odası arayüzüdür. Mevcut A05 uygulaması ayrı bir Compose yardımcı uygulamasıdır ve oyunun UI katmanına bileşen ekleyemez. Overlay/panel veya sahte seçim demosu bu gereksinimi karşılamaz; bu nedenle bunlar eklenmedi. Bilgi bulunmadığında yanlış Brawler göstermemek için sahte veri kaynağı/model akışı da oluşturulmadı.

Gerçek, belgelenmiş ve açıkça yetkilendirilmiş bir veri arayüzü veya oyun geliştiricisinden yazılı izin ve entegrasyon SDK'sı sağlanırsa bağımsız uygulama şu parçalara ayrılabilir: `FriendlyRoomDataSource`, doğrulanmış seçim modeli (oyuncu kimliği ve Brawler/ekipman kimlikleri), oda durumu (loading/available/unavailable/stale), artımlı güncelleme ve boş/veri eskimesi durumlarını işleyen UI. Kaynak doğrulanana kadar bu mimari yalnızca olası taslaktır; uygulama olarak eklenmemiştir.

## Proje ve doğrulama notları

- Çalışılan GitHub ref'i `a05-brawl-custom`; GitHub Branch API bu dalı `d8d173a4a0bad9505315b2a7c543ba290ee1fba2` commit'inde gösterdi. Yerel ortamda `git` ve `.git` metadata'sı yoktu; bu yüzden indirilen branch arşivi üzerinde değişiklik yapılmıştır, commit/branch çalışma ağacı durumu yerelden doğrulanamamıştır.
- Projede `GamingDashboardScreen.kt`, `Screen.Gaming` rotası ve `NavGraph.kt` bağlantısı mevcut; ekran RAM, batarya, termal durum ve oturum zamanlayıcısını Android sistem servislerinden alıyor. Metin, başka uygulamanın FPS'sinin standart API'lerden okunamayacağını da belirtiyor.
- `app_name`, Android `applicationId`, Ayarlar sürüm başlığı, `metadata.json`, `settings.gradle.kts` kök adı ve README A05 Brawl Custom markasına güncellendi. Kotlin kaynak namespace'i (`com.example`) mevcut dosya paketleri ve `BuildConfig` importlarıyla uyum için korundu. `applicationId` değiştiğinden eski paket kimliğiyle kurulmuş sürüm uygulama içinden güncelleme almaz; Android bunu farklı uygulama olarak tanır.
- Android CI dosyası test, debug APK ve artifact adımlarını tanımlıyor. `compileSdk` API 36.1 iken workflow API 36.0 / Build Tools 36.0.0 kuruyordu; paket adları `platforms;android-36.1` ve `build-tools;36.1.0` olarak düzeltildi. AGP 9.1.1 için Gradle 9.3.1 ve JDK 17 uyumlu sürümlerdir. Workflow'un başarılı çalıştığına dair kanıt yok; yerel ortamda Gradle/Gradle Wrapper ve Android SDK bulunmadığından build/test çalıştırılmadı.
- Proje hedefi ile ana özellik uyumlu: sahte entegrasyon eklenmemeli ve doğrudan oyun içi entegrasyon mümkün değilse bu engel açık kalmalı. README, Gradle kök adı ve uygulama kimliği güncellendi.

## Sonuç

**BSD'nin kullanıcıya sunduğu özellik iddiası doğrulandı; veri kaynağı, depolama ve çalışma mekanizması mevcut APK kanıtlarıyla bilinmiyor. A05 Brawl Custom'dan oyunun kendi arayüzünde rakip seçimlerini göstermek için izinli ve doğrulanmış bir arayüz bulunmadı. Bu yüzden özellik dürüstçe çalışır biçimde entegre edilemez; şu aşamada uygulama kodu eklenmedi.**
