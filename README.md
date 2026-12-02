# Iris Veri Seti Üzerinde PCA ve AOP ile İzleme

Bu proje, makine öğrenmesinde sıkça kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA)** uygular. Uygulamanın çalışması **Aspect Oriented Programming (AOP)** ile izlenir: metod süreleri ölçülür, veri doğrulanır, işlem adımları loglanır, hatalar tek bir yerden yönetilir ve performans metrikleri toplanır.

> **Grup Üyeleri:** _Ad Soyad – Öğrenci No_ · _Ad Soyad – Öğrenci No_ · _Ad Soyad – Öğrenci No_
>
> **Video:** _YouTube bağlantısı_

---

## İçindekiler

- [Özellikler](#özellikler)
- [Kullanılan Teknolojiler](#kullanılan-teknolojiler)
- [Proje Yapısı](#proje-yapısı)
- [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
- [Iris Veri Seti](#iris-veri-seti)
- [PCA Uygulaması](#pca-uygulaması)
- [AOP Uygulaması](#aop-uygulaması)
- [Log Yönetimi](#log-yönetimi)
- [Sonuçlar](#sonuçlar)
- [Testler](#testler)

---

## Özellikler

| Alan | Yapılanlar |
|------|------------|
| Veri yükleme ve ön işleme | CSV okuma, bozuk satırları atlama, eksik değerleri ortalama ile doldurma, aykırı değer tespiti, z-skor standartlaştırma |
| Veri setinin kapsamı | Sınıf dağılımı, özellik istatistikleri (genel ve tür bazında), korelasyon matrisi, eksik ve tekrarlanan kayıtlar |
| PCA | Kovaryans matrisi, özdeğer ayrışımı, açıklanan varyans, izdüşüm, geri oluşturma hatası (MSE) |
| Görselleştirme | PC1–PC2 saçılım grafiği, scree grafiği, bileşen yüklemeleri, performans grafiği (PNG) |
| AOP – Zamanlama | `@Timed` ile süre, CPU süresi ve bellek tahsisi ölçümü |
| AOP – Doğrulama | `@ValidateData` ile ön koşul (argüman) ve son koşul (sonuç) kontrolleri |
| AOP – Loglama | `@LogStep` ile numaralı işlem adımları, servis metodları için giriş/çıkış izleri |
| AOP – Hata yönetimi | Tüm hataların bağlamıyla tek yerden loglanması, beklenmeyen hataların alan hatasına çevrilmesi |
| AOP – Performans | Metod bazında çağrı, hata, ortalama/min/maks süre, CPU ve bellek raporu (konsol, TXT, CSV, PNG) |
| Masaüstü arayüzü | Tüm sonuçları, grafikleri, performans metriklerini ve logları tek pencerede gösteren Swing arayüzü |

## Kullanılan Teknolojiler

| Kütüphane | Sürüm | Kullanım amacı |
|-----------|-------|----------------|
| Java (OpenJDK) | 26 | Programlama dili |
| Maven | 3.9+ | Derleme ve bağımlılık yönetimi |
| Spring Framework (`spring-context`) | 7.0 | IoC konteyneri ve Spring AOP |
| AspectJ Weaver | 1.9.25 | `@Aspect` anotasyonları ve pointcut ifadeleri |
| Apache Commons Math | 3.6.1 | Simetrik matrisin özdeğer ayrışımı |
| XChart | 3.8.8 | Grafiklerin çizilmesi (PNG ve arayüz) |
| FlatLaf | 3.6 | Masaüstü arayüzü için modern Swing teması |
| SLF4J + Logback | 2.0 / 1.5 | Loglama |
| JUnit 5 | 5.13 | Birim testleri |

## Proje Yapısı

```text
src/main/java/org/example
├── Main.java                     # Giriş noktası
├── config/AppConfig.java         # Spring ve AOP yapılandırması
├── annotation/                   # @Timed, @LogStep, @ValidateData
├── aspect/
│   ├── Pointcuts.java            # Ortak pointcut tanımları
│   ├── ExceptionHandlingAspect   # @Order(1) Hata yönetimi
│   ├── PerformanceAspect         # @Order(2) Zamanlama ve metrikler
│   ├── LoggingAspect             # @Order(3) İşlem adımı loglama
│   └── ValidationAspect          # @Order(4) Veri doğrulama
├── service/
│   ├── IrisDataLoader            # CSV okuma
│   ├── DatasetExplorer           # Veri setinin kapsamı / istatistikler
│   ├── DataPreprocessor          # Eksik değer, aykırı değer, standartlaştırma
│   ├── LinearAlgebraService      # Kovaryans, özdeğer, izdüşüm, geri oluşturma
│   ├── PcaService                # PCA algoritması
│   ├── ChartService              # Grafikler
│   └── ResultExporter            # CSV çıktıları
├── pipeline/
│   ├── IrisPcaPipeline           # Uçtan uca iş akışı
│   └── AnalysisOutcome           # İş akışının sonucu
├── ui/ResultsWindow              # Sonuçları gösteren masaüstü arayüzü
├── validation/DataValidator      # Doğrulama kuralları
├── metrics/                      # PerformanceMonitor, MethodMetrics
├── model/                        # IrisSample, IrisDataset, PcaResult ...
├── exception/                    # AppException hiyerarşisi
├── demo/ErrorScenarioRunner      # Hata senaryoları
└── support/                      # Yardımcı sınıflar
src/main/resources
├── data/iris.csv                 # Iris veri seti (UCI)
└── logback.xml                   # Log yapılandırması
```

## Kurulum ve Çalıştırma

**Gereksinimler:** JDK 26 ve Maven 3.9 veya üzeri.

```bash
git clone <repo-adresi>
cd nesne_odev_cld

# Testleri çalıştır
mvn test

# Uygulamayı çalıştır (varsayılan: data/iris.csv, 2 bileşen)
mvn compile exec:java

# Farklı bileşen sayısı ile çalıştır
mvn compile exec:java -Dexec.args="data/iris.csv 3"

# Hata senaryoları olmadan çalıştır
mvn compile exec:java -Dexec.args="data/iris.csv 2 --hata-senaryolari-yok"

# Arayüzü açmadan, yalnızca konsolda çalıştır
mvn compile exec:java -Dexec.args="data/iris.csv 2 --arayuz-yok"
```

IntelliJ IDEA ile çalıştırmak için `org.example.Main` sınıfını açıp **Run** butonuna basmak yeterlidir.

Çalışma sonunda:

- `output/` klasörüne grafikler (`*.png`), PCA sonuçları ve performans raporu (`*.csv`, `*.txt`),
- `logs/` klasörüne `application.log`, `errors.log` ve `performance.log`

yazılır ve tüm sonuçlar **masaüstü arayüzünde** açılır.

## Masaüstü Arayüzü

Analiz bittiğinde açılan pencere, dosyalara tek tek bakmaya gerek bırakmadan tüm çıktıları sekmeler halinde gösterir:

| Sekme | İçerik |
|-------|--------|
| **Veri Seti** | Özet kartları, sınıf dağılımı, tanımlayıcı istatistikler (tüm veri veya tür bazında), renkli korelasyon matrisi |
| **PCA Sonuçları** | Özdeğerler, açıklanan varyans, bileşen yüklemeleri, 150 örneğin izdüşüm tablosu |
| **Grafikler** | PC1–PC2 saçılım, scree ve yükleme grafikleri (yakınlaştırılabilir, sağ tık ile kaydedilebilir) |
| **AOP Performans** | Ölçülen çağrılar, doğrulama ve hata sayıları, metod bazında süre/CPU/bellek tablosu, hata dağılımı, süre grafiği |
| **Loglar** | `application.log`, `errors.log`, `performance.log` dosyaları; seviye (ERROR/WARN/INFO/DEBUG) ve metin filtresi, seviyeye göre renklendirme |

Alt çubuktaki butonlarla `output/` ve `logs/` klasörleri doğrudan açılabilir. Tablolar sütun başlığına tıklanarak sıralanır.

![Arayüz – PCA sonuçları](docs/arayuz_pca.png)

| AOP Performans | Loglar |
|:---:|:---:|
| ![Arayüz – performans](docs/arayuz_performans.png) | ![Arayüz – loglar](docs/arayuz_loglar.png) |

## Iris Veri Seti

Iris veri seti, R. A. Fisher tarafından 1936'da yayımlanmıştır. Üç farklı süsen (iris) türüne ait **150 çiçek** ölçümü içerir.

| Sütun | Açıklama | Birim |
|-------|----------|-------|
| `sepal_length` | Çanak yaprak uzunluğu | cm |
| `sepal_width` | Çanak yaprak genişliği | cm |
| `petal_length` | Taç yaprak uzunluğu | cm |
| `petal_width` | Taç yaprak genişliği | cm |
| `species` | Tür: *setosa*, *versicolor*, *virginica* (her biri 50 örnek) | – |

Program çalıştığında veri setinin özeti konsola yazdırılır:

```text
Örnek (satır) sayısı : 150
Özellik sayısı       : 4
Hedef değişken       : species (3 sınıf)  -> her sınıf 50 örnek (%33.3)
Eksik değer          : 0
Tekrarlanan satır    : 3

  Özellik             Min     Maks     Ort.   Medyan      Std
  sepal_length      4.300    7.900    5.843    5.800    0.828
  sepal_width       2.000    4.400    3.054    3.000    0.434
  petal_length      1.000    6.900    3.759    4.350    1.764
  petal_width       0.100    2.500    1.199    1.300    0.763
```

`petal_length` ile `petal_width` arasındaki korelasyon **0.96** gibi çok yüksek bir değerdir. Özelliklerin bu kadar ilişkili olması, verinin daha az boyutla ifade edilebileceğini gösterir. PCA tam olarak bunu yapar.

### Ön İşleme Adımları

1. **Bozuk satır kontrolü:** Sütun sayısı hatalı veya sayısal olmayan satırlar loglanarak atlanır.
2. **Eksik değerler:** `""`, `?`, `NA` değerleri `NaN` olarak okunur ve sütun ortalaması ile doldurulur.
3. **Aykırı değerler:** `|z| > 3` olan değerler raporlanır, veriden çıkarılmaz. Iris'te `sepal_width` sütununda 1 adet bulunur.
4. **Standartlaştırma:** `z = (x − μ) / σ`. Her özellik ortalaması 0, standart sapması 1 olacak şekilde ölçeklenir. Böylece varyansı büyük olan `petal_length` analize baskın gelmez.

## PCA Uygulaması

PCA, birbiriyle ilişkili değişkenleri, birbiriyle ilişkisiz ve varyansı en büyükten küçüğe sıralı yeni eksenlere (temel bileşenlere) dönüştürür.

| Adım | Formül | Kod |
|------|--------|-----|
| 1. Standartlaştırma | `Z = (X − μ) / σ` | `DataPreprocessor.preprocess` |
| 2. Kovaryans matrisi | `C = Zᵀ Z / (n − 1)` | `LinearAlgebraService.covariance` |
| 3. Özdeğer ayrışımı | `C v = λ v` | `LinearAlgebraService.eigenDecomposition` |
| 4. Açıklanan varyans | `λᵢ / Σ λ` | `PcaService.fit` |
| 5. İzdüşüm | `T = Z Wᵀ` | `LinearAlgebraService.project` |
| 6. Geri oluşturma hatası | `MSE = mean((Z − T W)²)` | `LinearAlgebraService.reconstruct` |

Özvektörlerin işareti matematiksel olarak keyfidir. Sonuçların her çalıştırmada aynı çıkması için her özvektörün en büyük mutlak bileşeni pozitif yapılır.

PCA sonucunun doğruluğu `DataValidator.validatePcaResult` ile her çalıştırmada kontrol edilir:

- Özdeğerler negatif değil ve büyükten küçüğe sıralı,
- Açıklanan varyans oranlarının toplamı 1,
- Bileşenler ortonormal (`W Wᵀ = I`),
- İzdüşüm satır sayısı örnek sayısına eşit.

## AOP Uygulaması

Zamanlama, loglama, doğrulama ve hata yönetimi birçok sınıfı ilgilendiren **kesişen ilgilerdir (cross-cutting concerns)**. Bu kodlar her metoda tek tek yazılsaydı iş mantığı ile karışır ve tekrar ederdi. AOP ile bu kodlar **aspect** sınıflarında toplanır, servis sınıfları yalnızca kendi işini yapar.

```java
@LogStep("PCA analizi uygulanıyor")   // -> LoggingAspect
@Timed                                // -> PerformanceAspect
@ValidateData                         // -> ValidationAspect
public PcaResult fit(PreprocessedData data, int nComponents) {
    // Yalnızca PCA hesaplaması: try/catch, log, süre ölçümü yok
}
```

### Temel Kavramlar

| Kavram | Bu projedeki karşılığı |
|--------|------------------------|
| **Aspect** | `PerformanceAspect`, `LoggingAspect`, `ValidationAspect`, `ExceptionHandlingAspect` |
| **Join point** | Bir Spring bean metodunun çalıştırılması |
| **Pointcut** | `@annotation(timed)`, `within(org.example.service..*)` |
| **Advice** | `@Around`, `@Before`, `@AfterReturning` |
| **Proxy** | `@EnableAspectJAutoProxy(proxyTargetClass = true)` ile her servis için CGLIB proxy |

### Aspect'ler ve Çalışma Sırası

`@Order` değeri küçük olan aspect dışta yer alır. Bir çağrı aşağıdaki katmanlardan geçer:

```text
Çağıran
  └─ ExceptionHandlingAspect  (1)  hataları yakalar, loglar, sayar, sarmalar
      └─ PerformanceAspect    (2)  süre, CPU, bellek ölçer
          └─ LoggingAspect    (3)  [ADIM n] BAŞLADI / TAMAMLANDI / BAŞARISIZ
              └─ ValidationAspect (4)  argümanları ve sonucu doğrular
                  └─ Gerçek metod (PcaService.fit ...)
```

| Aspect | Advice | Pointcut | Görev |
|--------|--------|----------|-------|
| `ExceptionHandlingAspect` | `@Around` | `Pointcuts.applicationLayer()` | Hatayı metod ve argümanlarla loglar, türüne göre sayar, beklenmeyen hataları `PcaComputationException`'a çevirir, aynı hatayı iki kez loglamaz |
| `PerformanceAspect` | `@Around` | `@annotation(timed)` | Duvar saati süresi, thread CPU süresi ve ayrılan belleği ölçer, eşiği aşan çağrıları `WARN` ile işaretler |
| `LoggingAspect` | `@Around`, `@Before`, `@AfterReturning` | `@annotation(logStep)`, `Pointcuts.publicServiceMethod()` | Numaralı adımları `INFO`, metod giriş/çıkışlarını `DEBUG` seviyesinde loglar, adım numarasını MDC'ye koyar |
| `ValidationAspect` | `@Around` | `@annotation(validateData)` | Metottan önce argümanları, sonra dönüş değerini doğrular. İhlal varsa metod hiç çalışmaz |

### Hata Senaryoları

`ErrorScenarioRunner`, mekanizmaların çalıştığını göstermek için bilerek hatalı çağrılar yapar:

| # | Senaryo | Yakalanan hata |
|---|---------|----------------|
| 1 | Var olmayan dosyanın yüklenmesi | `DataLoadException` |
| 2 | 4 özellikli veride 7 bileşen istenmesi | `DataValidationException` |
| 3 | Negatif ve sonsuz değer içeren veri | `DataValidationException` |
| 4 | Boyutu uyumsuz matris çarpımı | `ArrayIndexOutOfBoundsException` → `PcaComputationException` |

## Log Yönetimi

Loglama `logback.xml` ile yapılandırılır. Dosyalar günlük ve 5 MB boyut sınırıyla döndürülür, 7 gün saklanır.

| Hedef | Seviye | İçerik |
|-------|--------|--------|
| Konsol | INFO+ | İşlem adımları, sonuçlar, hatalar (stack trace olmadan) |
| `logs/application.log` | DEBUG+ | Tüm loglar, metod giriş/çıkış izleri, tam stack trace |
| `logs/errors.log` | WARN+ | Yalnızca uyarı ve hatalar |
| `logs/performance.log` | INFO | Her `@Timed` çağrısının süre, CPU ve bellek ölçümü |

Örnek konsol çıktısı:

```text
10:15:05.552 INFO  [adım-5] LoggingAspect - [ADIM 5] BAŞLADI    : PCA analizi uygulanıyor (PcaService.fit)
10:15:05.578 INFO  [adım-5] PcaService - 2 bileşen toplam varyansın %95.80 kadarını açıklıyor (geri oluşturma MSE = 0.0417)
10:15:05.580 INFO  [adım-5] LoggingAspect - [ADIM 5] TAMAMLANDI : PCA analizi uygulanıyor -> PcaResult[2 bileşen, açıklanan varyans=%95.80] (29.33 ms)
10:15:06.609 ERROR [main] ExceptionHandlingAspect - DOĞRULAMA HATASI | metod=PcaService.fit | 1 ihlal
10:15:06.609 ERROR [main] ExceptionHandlingAspect -     - bileşen sayısı 1 ile 4 arasında olmalı, verilen: 7
```

## Sonuçlar

| Bileşen | Özdeğer | Açıklanan varyans | Kümülatif |
|---------|---------|-------------------|-----------|
| PC1 | 2.9108 | %72.77 | %72.77 |
| PC2 | 0.9212 | %23.03 | %95.80 |
| PC3 | 0.1474 | %3.68 | %99.48 |
| PC4 | 0.0206 | %0.52 | %100.00 |

İlk iki bileşen toplam varyansın **%95.8**'ini açıklar. Yani 4 boyutlu veri, bilginin çok azı kaybedilerek 2 boyuta indirilebilir.

| Özellik | PC1 | PC2 |
|---------|-----|-----|
| sepal_length | 0.5224 | 0.3723 |
| sepal_width | −0.2634 | 0.9256 |
| petal_length | 0.5813 | 0.0211 |
| petal_width | 0.5656 | 0.0654 |

- **PC1** çiçeğin genel büyüklüğünü, özellikle taç yaprak (petal) ölçülerini temsil eder.
- **PC2** büyük ölçüde çanak yaprak genişliğini (`sepal_width`) temsil eder.

### Grafikler

| PC1 – PC2 Saçılım Grafiği | Scree Grafiği |
|:---:|:---:|
| ![PCA saçılım](output/pca_scatter.png) | ![Açıklanan varyans](output/pca_explained_variance.png) |
| **Bileşen Yüklemeleri** | **AOP Performans Ölçümleri** |
| ![Yüklemeler](output/pca_loadings.png) | ![Performans](output/performance_metrics.png) |

Saçılım grafiğinde *setosa* türü diğer iki türden tamamen ayrılır. *versicolor* ve *virginica* ise PC1 ekseninde kısmen örtüşür.

### Performans Raporu (örnek)

```text
Metod                                     Çağrı  Hata  Ort.(ms)  Maks(ms)  CPU(ms)  Bellek KB
IrisPcaPipeline.run                           1     0  1113.760  1113.760  656.250   31614.8
ChartService.createPcaCharts                  1     0   999.100   999.100  578.125   26861.7
PcaService.fit                                2     1    15.472    29.917    0.000    1563.2
LinearAlgebraService.eigenDecomposition       1     0    20.187    20.187    0.000    1130.3
...
Doğrulama kontrolü: 11, başarısız doğrulama: 2
Hata türlerine göre dağılım: {ArrayIndexOutOfBoundsException=1, DataLoadException=1, DataValidationException=2}
```

Süreler makineye göre değişir. En uzun süren adım grafiklerin çizilmesidir. PCA hesaplamasının kendisi birkaç milisaniye sürer.

## Testler

`src/test/java/org/example/IrisPcaAopTest.java` içinde 8 test bulunur:

- Servislerin AOP proxy'si olduğu,
- 150 örnek ve 3 sınıfın yüklendiği,
- Standartlaştırma sonrası ortalamanın 0 olduğu,
- PCA sonuçlarının bilinen Iris değerleriyle uyuştuğu (PC1 ≈ %73, PC2 ≈ %23, özdeğer toplamı = 4),
- Performans metriklerinin toplandığı,
- Geçersiz bileşen sayısının doğrulama aspect'i tarafından reddedildiği,
- Eksik dosyanın `DataLoadException` ürettiği,
- Beklenmeyen hataların `PcaComputationException`'a çevrildiği.

```bash
mvn test
```

## Kaynaklar

- Fisher, R. A. (1936). *The use of multiple measurements in taxonomic problems*. Annals of Eugenics, 7(2), 179–188.
- [UCI Machine Learning Repository – Iris](https://archive.ics.uci.edu/dataset/53/iris)
- [Spring Framework – Aspect Oriented Programming](https://docs.spring.io/spring-framework/reference/core/aop.html)
- [Apache Commons Math – EigenDecomposition](https://commons.apache.org/proper/commons-math/)
- [XChart](https://knowm.org/open-source/xchart/)
