/* Turkiye - 81 il ve ilce veri seti (demo) */
const TR_CITIES = {
  "Adana": ["Seyhan","Çukurova","Yüreğir","Sarıçam","Ceyhan","Kozan","İmamoğlu","Karaisalı","Pozantı","Saimbeyli","Tufanbeyli","Feke","Aladağ","Yumurtalık","Karataş"],
  "Adıyaman": ["Merkez","Besni","Çelikhan","Gerger","Gölbaşı","Kahta","Samsat","Sincik","Tut"],
  "Afyonkarahisar": ["Merkez","Başmakçı","Bayat","Bolvadin","Çay","Çobanlar","Dazkırı","Dinar","Emirdağ","Evciler","Hocalar","İhsaniye","İscehisar","Kızılören","Sandıklı","Sinanpaşa","Sultandağı","Şuhut"],
  "Ağrı": ["Merkez","Diyadin","Doğubayazıt","Eleşkirt","Hamur","Patnos","Taşlıçay","Tutak"],
  "Amasya": ["Merkez","Göynücek","Gümüşhacıköy","Hamamözü","Merzifon","Suluova","Taşova"],
  "Ankara": ["Çankaya","Keçiören","Yenimahalle","Mamak","Sincan","Etimesgut","Pursaklar","Gölbaşı","Polatlı","Çubuk","Altındağ","Elmadağ","Ayaş","Bala","Beypazarı","Haymana","Kahramankazan","Kalecik","Nallıhan","Şereflikoçhisar","Güdül","Çamlıdere","Evren","Akyurt"],
  "Antalya": ["Muratpaşa","Kepez","Konyaaltı","Alanya","Manavgat","Serik","Aksu","Döşemealtı","Elmalı","Finike","Gazipaşa","Gündoğmuş","İbradı","Kaş","Kemer","Kumluca","Demre","Akseki"],
  "Artvin": ["Merkez","Ardanuç","Arhavi","Borçka","Hopa","Kemalpaşa","Murgul","Şavşat","Yusufeli"],
  "Aydın": ["Efeler","Didim","Kuşadası","Nazilli","Söke","İncirliova","Germencik","Çine","Bozdoğan","Buharkent","Karacasu","Karpuzlu","Koçarlı","Köşk","Kuyucak","Sultanhisar","Yenipazar"],
  "Balıkesir": ["Altıeylül","Karesi","Bandırma","Edremit","Ayvalık","Burhaniye","Gönen","Manyas","Susurluk","Erdek","Bigadiç","Balya","Dursunbey","Havran","İvrindi","Kepsut","Marmara","Savaştepe","Sındırgı","Gömeç"],
  "Bilecik": ["Merkez","Bozüyük","Gölpazarı","İnhisar","Osmaneli","Pazaryeri","Söğüt","Yenipazar"],
  "Bingöl": ["Merkez","Adaklı","Genç","Karlıova","Kiğı","Solhan","Yayladere","Yedisu"],
  "Bitlis": ["Merkez","Adilcevaz","Ahlat","Güroymak","Hizan","Mutki","Tatvan"],
  "Bolu": ["Merkez","Dörtdivan","Gerede","Göynük","Kıbrıscık","Mengen","Mudurnu","Seben","Yeniçağa"],
  "Burdur": ["Merkez","Ağlasun","Altınyayla","Bucak","Çavdır","Çeltikçi","Gölhisar","Karamanlı","Kemer","Tefenni","Yeşilova"],
  "Bursa": ["Osmangazi","Nilüfer","Yıldırım","Gemlik","Gürsu","Kestel","Mudanya","İnegöl","İznik","Mustafakemalpaşa","Orhangazi","Yenişehir","Büyükorhan","Harmancık","Keles"],
  "Çanakkale": ["Merkez","Ayvacık","Bayramiç","Biga","Bozcaada","Çan","Eceabat","Ezine","Gelibolu","Gökçeada","Lapseki","Yenice"],
  "Çankırı": ["Merkez","Atkaracalar","Bayramören","Çerkeş","Eldivan","Ilgaz","Kızılırmak","Kurşunlu","Orta","Şabanözü","Yapraklı"],
  "Çorum": ["Merkez","Alaca","Bayat","Boğazkale","Dodurga","İskilip","Kargı","Laçin","Mecitözü","Oğuzlar","Ortaköy","Osmancık","Sungurlu","Uğurludağ"],
  "Denizli": ["Merkezefendi","Pamukkale","Acıpayam","Buldan","Çal","Çameli","Çardak","Çivril","Güney","Honaz","Kale","Sarayköy","Serinhisar","Tavas","Baklan","Bekilli","Beyağaç","Bozkurt","Babadağ"],
  "Diyarbakır": ["Bağlar","Kayapınar","Yenişehir","Sur","Bismil","Çermik","Çınar","Çüngüş","Dicle","Eğil","Ergani","Hani","Hazro","Kocaköy","Kulp","Lice","Silvan"],
  "Edirne": ["Merkez","Enez","Havsa","İpsala","Keşan","Lalapaşa","Meriç","Süloğlu","Uzunköprü"],
  "Elazığ": ["Merkez","Ağın","Alacakaya","Arıcak","Baskil","Karakoçan","Kovancılar","Maden","Palu","Sivrice"],
  "Erzincan": ["Merkez","Çayırlı","İliç","Kemah","Kemaliye","Otlukbeli","Refahiye","Tercan","Üzümlü"],
  "Erzurum": ["Yakutiye","Aziziye","Palandöken","Aşkale","Çat","Hınıs","Horasan","İspir","Karaçoban","Karayazı","Köprüköy","Narman","Oltu","Olur","Pasinler","Pazaryolu","Şenkaya","Tekman","Tortum","Uzundere"],
  "Eskişehir": ["Odunpazarı","Tepebaşı","Alpu","Beylikova","Çifteler","Günyüzü","Han","İnönü","Mahmudiye","Mihalgazi","Mihalıççık","Sarıcakaya","Seyitgazi","Sivrihisar"],
  "Gaziantep": ["Şahinbey","Şehitkamil","Oğuzeli","Araban","İslahiye","Karkamış","Nizip","Nurdağı","Yavuzeli"],
  "Giresun": ["Merkez","Alucra","Bulancak","Çamoluk","Çanakçı","Dereli","Doğankent","Espiye","Eynesil","Görele","Güce","Keşap","Piraziz","Şebinkarahisar","Tirebolu","Yağlıdere"],
  "Gümüşhane": ["Merkez","Kelkit","Kürtün","Şiran","Torul"],
  "Hakkari": ["Merkez","Çukurca","Şemdinli","Yüksekova","Derecik"],
  "Hatay": ["Antakya","Defne","Arsuz","Belen","Dörtyol","Erzin","Hassa","İskenderun","Kırıkhan","Kumlu","Reyhanlı","Samandağ","Yayladağı"],
  "Isparta": ["Merkez","Aksu","Atabey","Eğirdir","Gelendost","Gönen","Keçiborlu","Senirkent","Sütçüler","Şarkikaraağaç","Uluborlu","Yalvaç","Yenişarbademli"],
  "Mersin": ["Yenişehir","Mezitli","Toroslar","Akdeniz","Anamur","Aydıncık","Bozyazı","Çamlıyayla","Erdemli","Gülnar","Mut","Silifke","Tarsus"],
  "İstanbul": ["Adalar","Arnavutköy","Ataşehir","Avcılar","Bağcılar","Bahçelievler","Bakırköy","Başakşehir","Bayrampaşa","Beşiktaş","Beykoz","Beylikdüzü","Beyoğlu","Büyükçekmece","Çatalca","Çekmeköy","Esenler","Esenyurt","Eyüpsultan","Fatih","Gaziosmanpaşa","Güngören","Kadıköy","Kağıthane","Kartal","Küçükçekmece","Maltepe","Pendik","Sancaktepe","Sarıyer","Silivri","Sultanbeyli","Sultangazi","Şile","Şişli","Tuzla","Ümraniye","Üsküdar","Zeytinburnu"],
  "İzmir": ["Konak","Karşıyaka","Bornova","Buca","Bayraklı","Çeşme","Çiğli","Gaziemir","Güzelbahçe","Karabağlar","Narlıdere","Balçova","Aliağa","Bayındır","Bergama","Beydağ","Foça","Karaburun","Kemalpaşa","Kınık","Kiraz","Menderes","Menemen","Ödemiş","Seferihisar","Selçuk","Tire","Torbalı","Urla"],
  "Karabük": ["Merkez","Eflani","Eskipazar","Ovacık","Safranbolu","Yenice"],
  "Karaman": ["Merkez","Ayrancı","Başyayla","Ermenek","Kazımkarabekir","Sarıveliler"],
  "Kastamonu": ["Merkez","Abana","Ağlı","Araç","Azdavay","Bozkurt","Çatalzeytin","Cide","Daday","Devrekani","Doğanyurt","Hanönü","İhsangazi","İnebolu","Küre","Pınarbaşı","Seydiler","Şenpazar","Taşköprü","Tosya"],
  "Kayseri": ["Melikgazi","Kocasinan","Talas","Yahyalı","Develi","İncesu","Pınarbaşı","Sarız","Tomarza","Akkışla","Bünyan","Felahiye","Hacılar","Özvatan","Sarıoğlan","Yeşilhisar"],
  "Kırklareli": ["Merkez","Babaeski","Demirköy","Kofçaz","Lüleburgaz","Pehlivanköy","Pınarhisar","Vize"],
  "Kırşehir": ["Merkez","Akçakent","Boztepe","Çiçekdağı","Kaman","Mucur"],
  "Kocaeli": ["İzmit","Gebze","Gölcük","Kandıra","Karamürsel","Körfez","Başiskele","Çayırova","Darıca","Dilovası","Kartepe"],
  "Konya": ["Meram","Selçuklu","Karatay","Akören","Akşehir","Altınekin","Beyşehir","Bozkır","Cihanbeyli","Çumra","Derbent","Derebucak","Doğanhisar","Emirgazi","Ereğli","Güneysınır","Hadim","Halkapınar","Hüyük","Ilgın","Kadınhanı","Karapınar","Kulu","Sarayönü","Seydişehir","Taşkent","Tuzlukçu","Yalıhüyük","Yunak"],
  "Kütahya": ["Merkez","Altıntaş","Aslanapa","Çavdarhisar","Domaniç","Dumlupınar","Emet","Gediz","Hisarcık","Pazarlar","Simav","Şaphane","Tavşanlı"],
  "Malatya": ["Battalgazi","Yeşilyurt","Akçadağ","Arapgir","Arguvan","Darende","Doğanşehir","Doğanyol","Hekimhan","Kale","Kuluncak","Pütürge","Yazıhan"],
  "Manisa": ["Şehzadeler","Yunusemre","Akhisar","Alaşehir","Demirci","Gölmarmara","Gördes","Kırkağaç","Köprübaşı","Kula","Salihli","Sarıgöl","Saruhanlı","Selendi","Soma","Turgutlu","Ahmetli"],
  "Mardin": ["Artuklu","Kızıltepe","Midyat","Nusaybin","Ömerli","Savur","Yeşilli","Dargeçit","Derik","Mazıdağı"],
  "Muğla": ["Menteşe","Bodrum","Fethiye","Marmaris","Milas","Ula","Yatağan","Kavaklıdere","Köyceğiz","Datça","Seydikemer"],
  "Muş": ["Merkez","Bulanık","Malazgirt","Korkut","Varto","Hasköy"],
  "Nevşehir": ["Merkez","Acıgöl","Avanos","Derinkuyu","Gülşehir","Hacıbektaş","Kozaklı","Ürgüp"],
  "Niğde": ["Merkez","Bor","Çamardı","Çiftlik","Ulukışla","Altunhisar"],
  "Ordu": ["Altınordu","Ünye","Fatsa","Perşembe","Kumru","Akkuş","Aybastı","Çamaş","Çatalpınar","Çaybaşı","Gölköy","Gürgentepe","İkizce","Kabadüz","Korgan","Mesudiye","Kabataş"],
  "Rize": ["Merkez","Ardeşen","Çamlıhemşin","Çayeli","Derepazarı","Fındıklı","Güneysu","Hemşin","İkizdere","İyidere","Kalkandere","Pazar"],
  "Sakarya": ["Adapazarı","Serdivan","Erenler","Hendek","Kocaali","Pamukova","Taraklı","Ferizli","Karasu","Kaynarca","Sapanca","Söğütlü"],
  "Samsun": ["İlkadım","Atakum","Canik","Tekkeköy","Bafra","Çarşamba","Havza","Kavak","Ondokuzmayıs","Salıpazarı","Terme","Vezirköprü","Yakakent","Alaçam","Asarcık","Ayvacık","Ladik"],
  "Siirt": ["Merkez","Baykan","Eruh","Kurtalan","Pervari","Şirvan","Tillo"],
  "Sinop": ["Merkez","Ayancık","Boyabat","Dikmen","Durağan","Erfelek","Gerze","Saraydüzü","Türkeli"],
  "Sivas": ["Merkez","Akıncılar","Altınyayla","Divriği","Doğanşar","Gemerek","Gölova","Gürün","Hafik","İmranlı","Kangal","Koyulhisar","Suşehri","Şarkışla","Ulaş","Yıldızeli","Zara"],
  "Şanlıurfa": ["Haliliye","Eyyübiye","Karaköprü","Akçakale","Birecik","Bozova","Ceylanpınar","Halfeti","Harran","Hilvan","Siverek","Suruç","Viranşehir"],
  "Şırnak": ["Merkez","Beytüşşebap","Cizre","Güçlükonak","İdil","Silopi","Uludere"],
  "Tekirdağ": ["Süleymanpaşa","Çorlu","Çerkezköy","Kapaklı","Malkara","Marmaraereğlisi","Muratlı","Saray","Şarköy","Hayrabolu","Ergene"],
  "Tokat": ["Merkez","Erbaa","Niksar","Turhal","Zile","Almus","Artova","Başçiftlik","Pazar","Reşadiye","Sulusaray","Yeşilyurt"],
  "Trabzon": ["Ortahisar","Akçaabat","Araklı","Arsin","Beşikdüzü","Çarşıbaşı","Hayrat","Köprübaşı","Maçka","Of","Sürmene","Tonya","Vakfıkebir","Yomra","Düzköy","Dernekpazarı"],
  "Tunceli": ["Merkez","Çemişgezek","Hozat","Mazgirt","Nazimiye","Ovacık","Pertek","Pülümür"],
  "Uşak": ["Merkez","Banaz","Eşme","Karahallı","Sivaslı","Ulubey"],
  "Van": ["İpekyolu","Edremit","Erciş","Çaldıran","Çatak","Başkale","Gürpınar","Muradiye","Özalp","Saray","Gevaş","Bahçesaray"],
  "Yalova": ["Merkez","Altınova","Armutlu","Çınarcık","Çiftlikköy","Termal"],
  "Yozgat": ["Merkez","Akdağmadeni","Boğazlıyan","Çayıralan","Çekerek","Kadışehri","Saraykent","Sarıkaya","Sorgun","Şefaatli","Yerköy","Yenifakılı"],
  "Zonguldak": ["Merkez","Çaycuma","Devrek","Ereğli","Alaplı","Gökçebey","Kilimli","Kozlu"]
};

/**
 * Select elementine il listesini doldurur.
 */
function populateProvinceSelect(selectEl, placeholder) {
  selectEl.innerHTML = `<option value="">${placeholder}</option>` +
    Object.keys(TR_CITIES).map(il => `<option value="${il}">${il}</option>`).join('');
}

/**
 * Il secimine gore ilce select'ini gunceller; il yoksa pasif kalir.
 */
function syncDistrictSelect(districtSelect, provinceValue) {
  const districts = TR_CITIES[provinceValue];
  if (!districts) {
    districtSelect.innerHTML = '<option value="">Önce il seçin</option>';
    districtSelect.disabled = true;
    return;
  }
  districtSelect.innerHTML = '<option value="">Tüm İlçeler</option>' +
    districts.map(ilce => `<option value="${ilce}">${ilce}</option>`).join('');
  districtSelect.disabled = false;
}
