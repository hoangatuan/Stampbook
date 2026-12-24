package com.stampbook.shared.directory

/**
 * Compact pipe-delimited worldwide commercial airport table.
 * Format per line: IATA|name|city|ISO2|countryName|lat|lon
 * Generated from OurAirports (large + scheduled medium). Count=3264.
 */
internal object AirportCatalogData {
    val chunks: List<String> = listOf(
        """
AAA|Anaa Airport|Anaa|PF|French Polynesia|-17.3526|-145.5100
AAC|El Arish International Airport|El Arish|EG|Egypt|31.0553|33.8280
AAE|Annaba Rabah Bitat Airport|Annaba|DZ|Algeria|36.8268|7.8133
AAL|Aalborg Airport|Aalborg|DK|Denmark|57.0948|9.8499
AAN|Al Ain International Airport|Al Ain|AE|United Arab Emirates|24.2617|55.6092
AAP|Aji Pangeran Tumenggung Pranoto International Airport|Samarinda|ID|Indonesia|-0.3745|117.2501
AAR|Aarhus Airport|Aarhus|DK|Denmark|56.3033|10.6183
AAT|Altay Xuedu Airport|Altay|CN|China|47.7499|88.0858
AAX|Romeu Zema Airport|Araxá|BR|Brazil|-19.5632|-46.9604
AAY|Al Ghaydah International Airport|Al Ghaydah|YE|Yemen|16.1933|52.1742
ABA|Abakan International Airport|Abakan|RU|Russia|53.7400|91.3850
ABB|Asaba International Airport|Asaba|NG|Nigeria|6.2042|6.6653
ABD|Abadan Ayatollah Jami International Airport|Abadan|IR|Iran|30.3679|48.2301
ABE|Lehigh Valley International Airport|Allentown/Bethlehem|US|United States|40.6518|-75.4428
ABI|Abilene Regional Airport|Abilene|US|United States|32.4113|-99.6819
ABJ|Félix-Houphouët-Boigny International Airport|Abidjan|CI|Côte d'Ivoire|5.2614|-3.9263
ABK|Kebri Dahar Airport|Kebri Dahar|ET|Ethiopia|6.7326|44.2413
ABL|Ambler Airport|Ambler|US|United States|67.1055|-157.8553
ABQ|Albuquerque International Sunport|Albuquerque|US|United States|35.0400|-106.6089
ABR|Aberdeen Regional Airport|Aberdeen|US|United States|45.4491|-98.4218
ABS|Abu Simbel Airport|Abu Simbel|EG|Egypt|22.3759|31.6117
ABT|King Saud Bin Abdulaziz (Al Baha) Airport|Al-Baha|SA|Saudi Arabia|20.2985|41.6362
ABV|Nnamdi Azikiwe International Airport|Abuja|NG|Nigeria|9.0068|7.2632
ABX|Albury Airport|East Albury|AU|Australia|-36.0668|146.9591
ABY|Southwest Georgia Regional Airport|Albany|US|United States|31.5329|-84.1962
ABZ|Aberdeen International Airport|Aberdeen|GB|United Kingdom|57.2019|-2.1978
ACA|General Juan N. Álvarez International Airport|Acapulco|MX|Mexico|16.7571|-99.7531
ACC|Kotoka International Airport|Accra|GH|Ghana|5.6052|-0.1668
ACE|César Manrique-Lanzarote Airport|San Bartolomé|ES|Spain|28.9455|-13.6052
ACH|Sankt Gallen Altenrhein Airport|St. Gallen|CH|Switzerland|47.4850|9.5608
ACI|Alderney Airport|Saint Anne|GG|Guernsey|49.7061|-2.2147
ACK|Nantucket Memorial Airport|Nantucket|US|United States|41.2531|-70.0602
ACT|Waco Regional Airport|Waco|US|United States|31.6113|-97.2305
ACV|California Redwood Coast-Humboldt County Airport|Arcata/Eureka|US|United States|40.9781|-124.1090
ACX|Xingyi Wanfenglin Airport|Xingyi|CN|China|25.0834|104.9608
ACY|Atlantic City International Airport|Atlantic City|US|United States|39.4562|-74.5775
ADB|Adnan Menderes International Airport|Gaziemir|TR|Turkey|38.2924|27.1570
ADD|Addis Ababa Bole International Airport|Addis Ababa|ET|Ethiopia|8.9779|38.7993
ADE|Aden International Airport|Aden|YE|Yemen|12.8296|45.0300
ADF|Adıyaman Airport|Adıyaman|TR|Turkey|37.7314|38.4689
ADJ|Marka International (Amman Civil) Airport|Amman|JO|Jordan|31.9727|35.9916
ADK|Adak Airport|Adak|US|United States|51.8836|-176.6428
ADL|Adelaide International Airport|Adelaide|AU|Australia|-34.9475|138.5334
ADQ|Kodiak Airport|Kodiak|US|United States|57.7500|-152.4940
ADU|Ardabil Airport|Ardabil|IR|Iran|38.3257|48.4244
ADZ|Gustavo Rojas Pinilla International Airport|San Andrés|CO|Colombia|12.5836|-81.7112
AEB|Baise (Bose) Bama Airport|Baise (Tianyang)|CN|China|23.7206|106.9600
AEP|Aeroparque Jorge Newbery|Buenos Aires|AR|Argentina|-34.5594|-58.4155
AER|Sochi International Airport|Sochi|RU|Russia|43.4499|39.9566
AES|Ålesund Airport|Ålesund|NO|Norway|62.5604|6.1108
AEU|Abu Musa Island Airport|Abu Musa|IR|Iran|25.8757|55.0330
AEX|Alexandria International Airport|Alexandria|US|United States|31.3258|-92.5467
AEY|Akureyri International Airport|Akureyri|IS|Iceland|65.6566|-18.0720
AFA|Suboficial Ay Santiago Germano Airport|San Rafael|AR|Argentina|-34.5883|-68.4039
AFL|Piloto Osvaldo Marques Dias Airport|Alta Floresta|BR|Brazil|-9.8664|-56.1063
AFZ|Sabzevar National Airport|Sabzevar|IR|Iran|36.1681|57.5952
AGA|Al Massira Airport|Agadir (Temsia)|MA|Morocco|30.3225|-9.4120
AGH|Ängelholm-Helsingborg Airport|Ängelholm|SE|Sweden|56.2961|12.8471
AGP|Málaga-Costa del Sol Airport|Málaga|ES|Spain|36.6782|-4.5002
AGR|Agra Airport / Agra Air Force Station|Agra|IN|India|27.1580|77.9610
AGS|Augusta Regional At Bush Field|Augusta|US|United States|33.3699|-81.9645
AGT|Guaraní International Airport|Ciudad del Este|PY|Paraguay|-25.4555|-54.8436
AGU|Aguascalientes International Airport|Aguascalientes|MX|Mexico|21.6996|-102.3184
AGX|Agatti Airport|Agatti|IN|India|10.8237|72.1760
AHA|Maa Mahamaya Airport|Ambikapur|IN|India|22.9875|83.1961
AHB|Abha International Airport|Abha|SA|Saudi Arabia|18.2404|42.6566
AHE|Ahe Airport|Ahe Atoll|PF|French Polynesia|-14.4281|-146.2570
AHO|Alghero-Fertilia Airport|Alghero|IT|Italy|40.6321|8.2908
AHU|Cherif Al Idrissi Airport|Al Hoceima|MA|Morocco|35.1771|-3.8395
AIA|Alliance Municipal Airport|Alliance|US|United States|42.0525|-102.8040
AIN|Wainwright Airport|Wainwright|US|United States|70.6380|-159.9950
AJA|Ajaccio Napoléon Bonaparte airport|Ajaccio|FR|France|41.9236|8.8029
AJF|Al-Jawf International Airport|Al-Jawf|SA|Saudi Arabia|29.7833|40.1009
AJI|Ağrı Airport|Ağrı|TR|Turkey|39.6556|43.0257
AJL|Lengpui Airport|Aizawl (Lengpui)|IN|India|23.8406|92.6197
AJN|Ouani Airport|Ouani|KM|Comoros|-12.1310|44.4300
AJR|Arvidsjaur Airport|Arvidsjaur|SE|Sweden|65.5903|19.2819
AJU|Aracaju - Santa Maria Airport|Aracaju|BR|Brazil|-10.9839|-37.0729
AKF|Kufra Airport|Kufra|LY|Libya|24.1787|23.3140
AKJ|Asahikawa Airport|Higashikagura|JP|Japan|43.6708|142.4470
AKL|Auckland International Airport|Auckland|NZ|New Zealand|-37.0120|174.7863
AKN|King Salmon Airport|King Salmon|US|United States|58.6778|-156.6520
AKP|Anaktuvuk Pass Airport|Anaktuvuk Pass|US|United States|68.1336|-151.7430
AKR|Akure Airport|Akure|NG|Nigeria|7.2467|5.3010
AKU|Aksu Hongqipo Airport|Aksu (Onsu)|CN|China|41.2625|80.2917
AKX|Aktobe International Airport|Aktobe|KZ|Kazakhstan|50.2481|57.2041
AKY|Sittwe Airport|Sittwe|MM|Myanmar|20.1332|92.8707
ALA|Almaty International Airport|Almaty|KZ|Kazakhstan|43.3543|77.0428
ALB|Albany International Airport|Albany|US|United States|42.7483|-73.8017
ALC|Alicante-Elche Miguel Hernández Airport|Alicante|ES|Spain|38.2822|-0.5582
ALF|Alta Airport|Alta|NO|Norway|69.9761|23.3717
ALG|Houari Boumediene Airport|Algiers|DZ|Algeria|36.6939|3.2145
ALH|Albany Airport|Albany|AU|Australia|-34.9433|117.8089
ALO|Waterloo Regional Airport|Waterloo|US|United States|42.5571|-92.4003
ALP|Aleppo International Airport|Aleppo|SY|Syria|36.1813|37.2269
ALS|San Luis Valley Regional Airport/Bergman Field|Alamosa|US|United States|37.4349|-105.8670
ALW|Walla Walla Regional Airport|Walla Walla|US|United States|46.0949|-118.2880
AMA|Rick Husband Amarillo International Airport|Amarillo|US|United States|35.2179|-101.7064
AMD|Sardar Vallabh Patel International Airport|Ahmedabad|IN|India|23.0772|72.6347
AMH|Arba Minch Airport|Arba Minch|ET|Ethiopia|6.0394|37.5905
AMM|Queen Alia International Airport|Amman|JO|Jordan|31.7226|35.9932
AMQ|Pattimura International Airport|Ambon|ID|Indonesia|-3.7103|128.0890
AMS|Amsterdam Airport Schiphol|Amsterdam|NL|Netherlands|52.3086|4.7639
AMV|Amderma Airport|Amderma|RU|Russia|69.7637|61.5567
ANC|Ted Stevens Anchorage International Airport|Anchorage|US|United States|61.1790|-149.9926
ANF|Andrés Sabella Gálvez International Airport|Antofagasta|CL|Chile|-23.4453|-70.4452
ANI|Aniak Airport|Aniak|US|United States|61.5816|-159.5430
ANR|Antwerp International Airport (Deurne)|Antwerp|BE|Belgium|51.1907|4.4632
ANU|V. C. Bird International Airport|Osbourn|AG|Antigua and Barbuda|17.1367|-61.7927
ANV|Anvik Airport|Anvik|US|United States|62.6467|-160.1910
ANX|Andøya Airport, Andenes|Andenes|NO|Norway|69.2952|16.1394
AOE|Hasan Polatkan Airport|Eskişehir|TR|Turkey|39.8116|30.5193
AOG|Anshan Teng'ao Airport / Anshan Air Base|Anshan|CN|China|41.1053|122.8540
AOI|Marche Airport|Falconara Marittima (AN)|IT|Italy|43.6163|13.3623
AOJ|Aomori Airport|Aomori|JP|Japan|40.7338|140.6895
AOK|Karpathos Airport|Karpathos Island|GR|Greece|35.4214|27.1460
AOO|Altoona Blair County Airport|Altoona|US|United States|40.2964|-78.3200
AOR|Sultan Abdul Halim Airport|Alor Satar|MY|Malaysia|6.1897|100.3980
APF|Naples Municipal Airport|Naples|US|United States|26.1526|-81.7753
APL|Nampula Airport|Nampula|MZ|Mozambique|-15.1056|39.2818
APN|Alpena County Regional Airport|Alpena|US|United States|45.0781|-83.5603
APO|Antonio Roldán Betancur Airport|Carepa|CO|Colombia|7.8120|-76.7164
APW|Faleolo International Airport|Apia|WS|Samoa|-13.8300|-172.0080
AQA|Araraquara Airport|Araraquara|BR|Brazil|-21.8120|-48.1330
AQG|Anqing Tianzhushan Airport / Anqing North Air Base|Anqing|CN|China|30.5822|117.0500
AQI|Qaisumah–Hafar Al-Batin International Airport|Qaisumah|SA|Saudi Arabia|28.3357|46.1271
AQJ|King Hussein International Airport|Aqaba|JO|Jordan|29.6116|35.0181
AQP|Rodríguez Ballón International Airport|Arequipa|PE|Peru|-16.3408|-71.5695
ARC|Arctic Village Airport|Arctic Village|US|United States|68.1147|-145.5790
ARH|Talagi Airport|Archangelsk|RU|Russia|64.6003|40.7167
ARI|Chacalluta International Airport|Arica|CL|Chile|-18.3485|-70.3387
ARK|Arusha Airport|Arusha|TZ|Tanzania|-3.3678|36.6333
ARM|Armidale Airport|Armidale|AU|Australia|-30.5281|151.6170
ARN|Stockholm-Arlanda Airport|Stockholm|SE|Sweden|59.6485|17.9288
ART|Watertown International Airport|Watertown|US|United States|43.9919|-76.0217
ARU|Araçatuba Airport|Araçatuba|BR|Brazil|-21.1415|-50.4246
ARW|Arad International Airport|Arad|RO|Romania|46.1761|21.2643
ASB|Ashgabat International Airport|Ashgabat|TM|Turkmenistan|37.9868|58.3610
ASD|Andros Town Airport|Andros Town|BS|Bahamas|24.6979|-77.7956
ASE|Aspen-Pitkin County Airport (Sardy Field)|Aspen|US|United States|39.2232|-106.8690
ASF|Astrakhan Narimanovo Boris M. Kustodiev International Airport|Astrakhan|RU|Russia|46.2828|48.0105
ASI|RAF Ascension Island|Cat Hill|SH|Saint Helena, Ascension and Tristan da Cunha|-7.9702|-14.3927
ASJ|Amami Airport|Amami|JP|Japan|28.4306|129.7130
ASM|Asmara International Airport|Asmara|ER|Eritrea|15.2919|38.9107
ASO|Asosa Airport|Asosa|ET|Ethiopia|10.0185|34.5863
ASP|Alice Springs Airport|Alice Springs|AU|Australia|-23.8066|133.9034
ASR|Kayseri Erkilet International Airport|Kayseri|TR|Turkey|38.7704|35.4954
ASU|Silvio Pettirossi International Airport|Asunción|PY|Paraguay|-25.2402|-57.5192
ASV|Amboseli Airport|Ol Tukai|KE|Kenya|-2.6448|37.2529
ASW|Aswan International Airport|Aswan|EG|Egypt|23.9611|32.8204
ATC|Arthur's Town Airport|Arthur's Town|BS|Bahamas|24.6294|-75.6738
ATH|Athens Eleftherios Venizelos International Airport|Spata-Artemida|GR|Greece|37.9364|23.9445
ATK|Atqasuk Edward Burnell Sr Memorial Airport|Atqasuk|US|United States|70.4670|-157.4360
ATL|Hartsfield Jackson Atlanta International Airport|Atlanta|US|United States|33.6367|-84.4281
ATM|Altamira Interstate Airport|Altamira|BR|Brazil|-3.2531|-52.2539
ATQ|Sri Guru Ram Das Ji International Airport|Amritsar|IN|India|31.7096|74.7973
ATW|Appleton International Airport|Appleton|US|United States|44.2585|-88.5190
ATY|Watertown Regional Airport|Watertown|US|United States|44.9140|-97.1547
ATZ|Asyut International Airport|Asyut|EG|Egypt|27.0460|31.0128
AUA|Queen Beatrix International Airport|Oranjestad|AW|Aruba|12.5011|-70.0143
AUC|Santiago Perez Airport|Arauca|CO|Colombia|7.0689|-70.7369
AUG|Augusta State Airport|Augusta|US|United States|44.3206|-69.7973
AUH|Zayed International Airport|Abu Dhabi|AE|United Arab Emirates|24.4410|54.6492
AUQ|Hiva Oa-Atuona Airport|Hiva Oa Island|PF|French Polynesia|-9.7659|-139.0097
AUR|Aurillac airport|Aurillac|FR|France|44.8914|2.4219
AUS|Austin Bergstrom International Airport|Austin|US|United States|30.1975|-97.6620
AUX|Araguaína Airport|Araguaína|BR|Brazil|-7.2279|-48.2405
AVA|Anshun Huangguoshu Airport|Anshun (Xixiu)|CN|China|26.2606|105.8733
AVK|Arvaikheer Airport|Arvaikheer|MN|Mongolia|46.2503|102.8020
AVL|Asheville Regional Airport|Asheville|US|United States|35.4355|-82.5419
AVN|Avignon Caumont airport|Avignon|FR|France|43.9073|4.9018
AVP|Wilkes-Barre/Scranton International Airport|Wilkes-Barre/Scranton|US|United States|41.3371|-75.7242
AVR|Amravati  Airport|Amravati|IN|India|20.8146|77.7178
AVV|Melbourne Avalon International Airport|Geelong/Melbourne|AU|Australia|-38.0403|144.4672
AWA|Hawassa International Airport|Hawassa|ET|Ethiopia|7.1006|38.3965
AWK|Wake Island Airfield|Wake Island|UM|United States Minor Outlying Islands|19.2824|166.6366
AWZ|Qasem Soleimani International Airport|Ahvaz|IR|Iran|31.3364|48.7638
AXA|Clayton J. Lloyd International Airport|The Valley|AI|Anguilla|18.2048|-63.0538
AXD|Alexandroupoli Democritus Airport|Alexandroupolis|GR|Greece|40.8559|25.9563
AXF|Alxa Left Banner Bayanhot Airport|Bayanhot|CN|China|38.7483|105.5842
AXJ|Amakusa Airport|Amakusa|JP|Japan|32.4825|130.1590
AXM|El Eden Airport|Armenia|CO|Colombia|4.4528|-75.7664
AXP|Spring Point Airport|Spring Point|BS|Bahamas|22.4418|-73.9709
AXR|Arutua Airport|Arutua Airport|PF|French Polynesia|-15.2483|-146.6170
AXT|Akita Airport|Akita|JP|Japan|39.6156|140.2190
AXU|Axum Airport|Axum|ET|Ethiopia|14.1468|38.7728
AYJ|Maharshi Valmiki International Airport|Faizabad|IN|India|26.7477|82.1637
AYP|Air Force Colonel Alfredo Mendivil Duarte Airport|Ayacucho|PE|Peru|-13.1548|-74.2044
AYQ|Ayers Rock Connellan Airport|Yulara|AU|Australia|-25.1859|130.9770
AYT|Antalya International Airport|Antalya|TR|Turkey|36.8987|30.8005
AZA|Mesa Gateway Airport|Mesa|US|United States|33.3078|-111.6550
AZD|Shahid Sadooghi Airport|Yazd|IR|Iran|31.9049|54.2765
AZI|Al Bateen Executive Airport|Abu Dhabi|AE|United Arab Emirates|24.4271|54.4599
AZN|Andijan International Airport|Andijan|UZ|Uzbekistan|40.7277|72.2940
AZO|Kalamazoo/Battle Creek International Airport|Kalamazoo|US|United States|42.2321|-85.5496
AZR|Touat-Cheikh Sidi Mohamed Belkebir Airport|Adrar|DZ|Algeria|27.8376|-0.1864
AZS|Samaná El Catey International Airport|Samana|DO|Dominican Republic|19.2693|-69.7374
BAH|Bahrain International Airport|Manama|BH|Bahrain|26.2673|50.6376
BAL|Batman Airport|Batman|TR|Turkey|37.9290|41.1166
BAQ|Ernesto Cortissoz International Airport|Barranquilla|CO|Colombia|10.8896|-74.7808
BAR|Qionghai Bo'ao Airport|Qionghai (Basuo)|CN|China|19.1410|110.4528
BAV|Baotou Donghe International Airport|Baotou|CN|China|40.5600|109.9970
BAX|Barnaul Gherman Titov International Airport|Barnaul|RU|Russia|53.3613|83.5397
BAY|Maramureș International Airport|Tăuții-Măgherăuș|RO|Romania|47.6584|23.4644
BBA|Balmaceda Airport|Balmaceda|CL|Chile|-45.9160|-71.6895
BBI|Biju Patnaik International Airport|Bhubaneswar|IN|India|20.2510|85.8147
BBK|Kasane International Airport|Kasane|BW|Botswana|-17.8317|25.1662
BBM|Battambang Airport|Battambang|KH|Cambodia|13.0956|103.2240
BBN|Bario Airport|Bario|MY|Malaysia|3.7346|115.4785
BBO|Berbera Airport|Berbera|SO|Somalia|10.3850|44.9367
BBQ|Burton-Nibbs International Airport|Codrington|AG|Antigua and Barbuda|17.6212|-61.7983
BBU|Bucharest Băneasa Aurel Vlaicu International Airport|Bucharest|RO|Romania|44.5031|26.1029
BCA|Gustavo Rizo Airport|Baracoa|CU|Cuba|20.3653|-74.5062
BCD|Bacolod-Silay International Airport|Bacolod City|PH|Philippines|10.7762|123.0189
BCH|Baucau Airport|Baucau|TL|Timor-Leste|-8.4865|126.4000
BCI|Barcaldine Airport|Barcaldine|AU|Australia|-23.5663|145.3021
BCM|Bacău George Enescu International  Airport|Bacău|RO|Romania|46.5219|26.9103
BCN|Josep Tarradellas Barcelona-El Prat Airport|Barcelona|ES|Spain|41.2971|2.0785
BCO|Jinka Airport|Jinka|ET|Ethiopia|5.7497|36.5602
BCU|Sir Abubakar Tafawa Balewa Bauchi State International Airport|Bauchi|NG|Nigeria|10.4828|9.7440
BDA|L.F. Wade International Airport|Hamilton|BM|Bermuda|32.3638|-64.6782
BDB|Bundaberg Airport|Bundaberg|AU|Australia|-24.9050|152.3226
BDH|Bandar Lengeh International Airport|Bandar Lengeh|IR|Iran|26.5323|54.8248
BDJ|Syamsudin Noor International Airport|Banjarbaru|ID|Indonesia|-3.4401|114.7612
BDL|Bradley International Airport|Hartford|US|United States|41.9386|-72.6880
BDO|Husein Sastranegara International Airport|Bandung|ID|Indonesia|-6.9006|107.5760
BDQ|Vadodara International Airport|Vadodara|IN|India|22.3362|73.2263
BDS|Brindisi Airport|Brindisi|IT|Italy|40.6576|17.9470
BDT|Gbadolite Airport|Gbadolite|CD|Democratic Republic of the Congo|4.2527|20.9753
BDU|Bardufoss Airport|Målselv|NO|Norway|69.0558|18.5404
BEB|Benbecula Airport|Balivanich, Eilean Siar|GB|United Kingdom|57.4811|-7.3628
BED|Laurence G Hanscom Field|Bedford|US|United States|42.4700|-71.2890
BEF|Bluefields Airport|Bluefields|NI|Nicaragua|11.9910|-83.7741
BEG|Belgrade Nikola Tesla Airport|Belgrade|RS|Serbia|44.8184|20.3091
BEJ|Kalimarau Airport|Tanjung Redeb - Borneo Island|ID|Indonesia|2.1478|117.4307
BEK|Bareilly Air Force Station|Bareilly|IN|India|28.4221|79.4508
BEL|Val de Cans/Júlio Cezar Ribeiro International Airport|Belém|BR|Brazil|-1.3793|-48.4762
BEM|Beni Mellal Airport|Oulad Yaich|MA|Morocco|32.4019|-6.3159
BEN|Benina International Airport|Benina|LY|Libya|32.0968|20.2695
BER|Berlin Brandenburg Airport|Berlin|DE|Germany|52.3617|13.5023
BES|Brest Bretagne airport|Brest|FR|France|48.4479|-4.4185
BET|Bethel Airport|Bethel|US|United States|60.7798|-161.8380
BEU|Bedourie Airport|Bedourie|AU|Australia|-24.3461|139.4600
BEW|Beira International Airport|Beira|MZ|Mozambique|-19.7964|34.9076
BEY|Beirut Rafic Hariri International Airport|Beirut|LB|Lebanon|33.8198|35.4874
BFD|Bradford Regional Airport|Bradford|US|United States|41.8031|-78.6401
BFF|Western Neb. Rgnl/William B. Heilig Airport|Scottsbluff|US|United States|41.8740|-103.5960
BFI|King County International Airport - Boeing Field|Seattle|US|United States|47.5270|-122.2999
BFJ|Bijie Feixiong Airport|Bijie|CN|China|27.2671|105.4721
BFL|Meadows Field|Bakersfield|US|United States|35.4336|-119.0570
BFN|Bram Fischer International Airport|Bloemfontein|ZA|South Africa|-29.0927|26.3024
BFS|Belfast International Airport|Belfast|GB|United Kingdom|54.6575|-6.2158
BFV|Buri Ram Airport|Buriram|TH|Thailand|15.2295|103.2530
BFY|Bengbu Tenghu Airport|Bengbu|CN|China|33.1663|117.0583
BGA|Palonegro Airport|Bucaramanga|CO|Colombia|7.1265|-73.1848
BGC|Bragança Airport|Bragança|PT|Portugal|41.8578|-6.7071
BGF|Bangui M'Poko International Airport|Bangui|CF|Central African Republic|4.3985|18.5188
BGG|Bingöl Airport|Bingöl|TR|Turkey|38.8601|40.5945
BGI|Grantley Adams International Airport|Bridgetown|BB|Barbados|13.0747|-59.4910
BGM|Greater Binghamton/Edwin A Link field|Binghamton|US|United States|42.2087|-75.9798
BGO|Bergen Airport, Flesland|Bergen|NO|Norway|60.2934|5.2181
BGR|Bangor International Airport|Bangor|US|United States|44.8064|-68.8267
BGW|Baghdad International Airport / New Al Muthana Air Base|Baghdad|IQ|Iraq|33.2625|44.2346
BGY|Il Caravaggio International Airport|Orio al Serio (BG)|IT|Italy|45.6694|9.7089
BHB|Hancock County-Bar Harbor Airport|Bar Harbor|US|United States|44.4500|-68.3615
BHD|George Best Belfast City Airport|Belfast|GB|United Kingdom|54.6181|-5.8725
BHE|Woodbourne Airport|Blenheim|NZ|New Zealand|-41.5183|173.8700
BHH|Bisha Airport|Bisha|SA|Saudi Arabia|19.9844|42.6209
BHI|Comandante Espora Airport|Bahía Blanca|AR|Argentina|-38.7250|-62.1693
BHJ|Bhuj Airport|Bhuj|IN|India|23.2878|69.6702
BHK|Bukhara International Airport|Bukhara|UZ|Uzbekistan|39.7753|64.4823
BHM|Birmingham-Shuttlesworth International Airport|Birmingham|US|United States|33.5629|-86.7507
BHO|Raja Bhoj International Airport|Bhopal|IN|India|23.2875|77.3374
BHQ|Broken Hill Airport|Broken Hill|AU|Australia|-32.0014|141.4720
BHS|Bathurst Airport|Bathurst|AU|Australia|-33.4068|149.6512
BHU|Bhavnagar Airport|Bhavnagar|IN|India|21.7522|72.1852
BHV|Bahawalpur Airport|Bahawalpur|PK|Pakistan|29.3481|71.7180
BHX|Birmingham Airport|Birmingham, West Midlands|GB|United Kingdom|52.4539|-1.7480
BHY|Beihai Fucheng Airport|Beihai|CN|China|21.5387|109.2937
BIA|Bastia-Poretta International airport|Bastia|FR|France|42.5527|9.4837
BIH|Eastern Sierra Regional Airport|Bishop|US|United States|37.3731|-118.3640
BIK|Frans Kaisiepo Airport|Biak|ID|Indonesia|-1.1900|136.1080
BIL|Billings Logan International Airport|Billings|US|United States|45.8089|-108.5412
BIM|South Bimini Airport|South Bimini|BS|Bahamas|25.6999|-79.2647
BIO|Bilbao Airport|Bilbao|ES|Spain|43.3011|-2.9106
BIQ|Biarritz Pays Basque airport|Biarritz|FR|France|43.4684|-1.5232
BIR|Biratnagar Airport|Biratnagar|NP|Nepal|26.4815|87.2640
BIS|Bismarck Municipal Airport|Bismarck|US|United States|46.7727|-100.7469
BJA|Soummam–Abane Ramdane Airport|Béjaïa|DZ|Algeria|36.7125|5.0699
BJB|Bojnord Airport|Bojnord|IR|Iran|37.4930|57.3082
BJF|Båtsfjord Airport|Båtsfjord|NO|Norway|70.6003|29.6926
BJL|Banjul International Airport|Banjul (Yundum)|GM|Gambia|13.3380|-16.6522
BJM|Bujumbura Melchior Ndadaye International Airport|Bujumbura|BI|Burundi|-3.3240|29.3185
BJR|Bahir Dar Airport|Bahir Dar|ET|Ethiopia|11.6081|37.3216
BJV|Milas Bodrum International Airport|Bodrum|TR|Turkey|37.2493|27.6640
BJX|Guanajuato International Airport|Silao|MX|Mexico|20.9927|-101.4803
BJZ|Badajoz Airport|Badajoz|ES|Spain|38.8913|-6.8213
BKG|Branson Airport|Branson|US|United States|36.5321|-93.2005
BKI|Kota Kinabalu International Airport|Kota Kinabalu|MY|Malaysia|5.9327|116.0493
BKK|Suvarnabhumi Airport|Bangkok|TH|Thailand|13.6811|100.7470
BKN|Balkanabat International Airport|Balkanabat|TM|Turkmenistan|39.6811|54.2060
BKO|Modibo Keita International Airport|Bamako|ML|Mali|12.5335|-7.9499
BKQ|Blackall Airport|Blackall|AU|Australia|-24.4317|145.4297
BKS|Fatmawati Soekarno Airport|Bengkulu|ID|Indonesia|-3.8637|102.3390
BKW|Raleigh County Memorial Airport|Beaver|US|United States|37.7873|-81.1242
BLA|General José Antonio Anzoategui International Airport|Barcelona|VE|Venezuela|10.1111|-64.6922
BLB|Panamá Pacífico International Airport|Panamá City|PA|Panama|8.9148|-79.5996
BLD|Boulder City Municipal Airport|Boulder City|US|United States|35.9472|-114.8588
BLE|Dala Airport|Borlange|SE|Sweden|60.4220|15.5152
BLI|Bellingham International Airport|Bellingham|US|United States|48.7928|-122.5380
BLJ|Batna Mostefa Ben Boulaid Airport|Batna|DZ|Algeria|35.7521|6.3086
BLL|Billund Airport|Billund|DK|Denmark|55.7403|9.1570
BLQ|Bologna Guglielmo Marconi Airport|Bologna|IT|Italy|44.5354|11.2887
BLR|Kempegowda International Airport Bengaluru|Bengaluru|IN|India|13.1979|77.7063
BLV|Scott AFB/Midamerica Airport|Belleville|US|United States|38.5452|-89.8352
BLZ|Chileka International Airport|Blantyre|MW|Malawi|-15.6772|34.9723
BMA|Stockholm-Bromma Airport|Stockholm|SE|Sweden|59.3544|17.9417
BME|Broome International Airport|Broome|AU|Australia|-17.9492|122.2283
BMI|Central Illinois Regional Airport at Bloomington-Normal|Bloomington/Normal|US|United States|40.4771|-88.9159
BMU|Sultan Muhammad Salahuddin Airport|Bima|ID|Indonesia|-8.5372|118.6850
BMV|Buon Ma Thuot Airport|Buon Ma Thuot|VN|Vietnam|12.6683|108.1200
BMW|Bordj Badji Mokhtar Airport|Bordj Badji Mokhtar|DZ|Algeria|21.3778|0.9270
BNA|Nashville International Airport|Nashville|US|United States|36.1245|-86.6782
BND|Bandar Abbas International Airport|Bandar Abbas|IR|Iran|27.2183|56.3778
BNE|Brisbane International Airport|Brisbane|AU|Australia|-27.3842|153.1170
BNI|Benin Airport|Benin|NG|Nigeria|6.3170|5.5995
BNK|Ballina Byron Gateway Airport|Ballina|AU|Australia|-28.8332|153.5615
BNN|Brønnøysund Airport, Brønnøy|Brønnøy|NO|Norway|65.4611|12.2175
BNS|Barinas Airport|Barinas|VE|Venezuela|8.6150|-70.2142
BNX|Banja Luka International Airport|Mahovljani|BA|Bosnia and Herzegovina|44.9414|17.2975
BOB|Bora Bora Airport|Motu Mute|PF|French Polynesia|-16.4444|-151.7510
BOC|Bocas del Toro "Isla Colón" International Airport|Isla Colón|PA|Panama|9.3408|-82.2508
BOD|Bordeaux–Mérignac Airport|Bordeaux|FR|France|44.8287|-0.7154
BOG|El Dorado International Airport|Bogota|CO|Colombia|4.7016|-74.1469
BOH|Bournemouth Airport|Bournemouth|GB|United Kingdom|50.7805|-1.8396
BOI|Boise Air Terminal/Gowen Field|Boise|US|United States|43.5644|-116.2230
BOJ|Burgas Airport|Burgas|BG|Bulgaria|42.5699|27.5152
BOM|Chhatrapati Shivaji Maharaj International Airport|Mumbai|IN|India|19.0887|72.8679
BON|Flamingo International Airport|Kralendijk|BQ|Caribbean Netherlands|12.1310|-68.2685
BOO|Bodø Airport|Bodø|NO|Norway|67.2692|14.3653
BOR|Bokeo International Airport|Ton Phueng|LA|Laos|20.3240|100.1654
BOS|Boston Logan International Airport|Boston|US|United States|42.3620|-71.0079
BOY|Bobo Dioulasso Airport|Bobo Dioulasso|BF|Burkina Faso|11.1601|-4.3310
BPE|Qinhuangdao Beidaihe Airport|Qinhuangdao (Changli)|CN|China|39.6664|119.0614
BPL|Bole Alashankou Airport|Bole|CN|China|44.8955|82.3001
BPN|Sultan Aji Muhammad Sulaiman Sepinggan International Airport|Balikpapan|ID|Indonesia|-1.2683|116.8945
BPS|Porto Seguro International Airport|Porto Seguro|BR|Brazil|-16.4384|-39.0806
BPT|Jack Brooks Regional Airport|Beaumont/Port Arthur|US|United States|29.9508|-94.0207
BPX|Qamdo Bangda Airport|Bangda|CN|China|30.5536|97.1083
BPY|Besalampy Airport|Besalampy|MG|Madagascar|-16.7445|44.4825
BQK|Brunswick Golden Isles Airport|Brunswick|US|United States|31.2588|-81.4665
BQL|Boulia Airport|Boulia Airport|AU|Australia|-22.9133|139.9000
BQN|Rafael Hernández International Airport|Aguadilla|PR|Puerto Rico|18.4949|-67.1294
BQS|Ignatyevo Airport|Blagoveschensk|RU|Russia|50.4267|127.4155
BQT|Brest International Airport|Brest|BY|Belarus|52.1081|23.8968
BQU|J F Mitchell Airport|Bequia|VC|Saint Vincent and the Grenadines|12.9884|-61.2620
BRC|Teniente Luis Candelaria International Airport|San Carlos de Bariloche|AR|Argentina|-41.1512|-71.1575
BRD|Brainerd Lakes Regional Airport|Brainerd|US|United States|46.4029|-94.1297
BRE|Bremen Airport|Bremen|DE|Germany|53.0468|8.7893
BRI|Bari Karol Wojtyła International Airport|Bari|IT|Italy|41.1389|16.7606
BRK|Bourke Airport|Bourke Airport|AU|Australia|-30.0392|145.9520
BRL|Southeast Iowa Regional Airport|Burlington|US|United States|40.7832|-91.1255
BRM|Jacinto Lara International Airport|Barquisimeto|VE|Venezuela|10.0427|-69.3586
BRN|Bern Airport|Bern|CH|Switzerland|46.9127|7.4988
BRO|Brownsville South Padre Island International Airport|Brownsville|US|United States|25.9072|-97.4252
BRQ|Brno-Tuřany Airport|Brno|CZ|Czech Republic|49.1513|16.6940
BRR|Barra Airport|Eoligarry, Eilean Siar|GB|United Kingdom|57.0228|-7.4431
BRS|Bristol Airport|Bristol|GB|United Kingdom|51.3823|-2.7165
BRU|Brussels Airport|Brussels|BE|Belgium|50.9014|4.4844
BRW|Wiley Post Will Rogers Memorial Airport|Utqiaġvik|US|United States|71.2854|-156.7660
BRX|Maria Montez International Airport|Barahona|DO|Dominican Republic|18.2515|-71.1204
BSA|Bender Qassim International Airport|Bosaso|SO|Somalia|11.2752|49.1392
BSB|Presidente Juscelino Kubitschek International Airport|Brasília|BR|Brazil|-15.8692|-47.9208
BSC|José Celestino Mutis Airport|Bahía Solano|CO|Colombia|6.2029|-77.3947
BSD|Baoshan Yunrui Airport|Baoshan (Longyang)|CN|China|25.0533|99.1683
BSG|Bata International Airport|Bata|GQ|Equatorial Guinea|1.9055|9.8057
BSK|Biskra - Mohamed Khider Airport|Biskra|DZ|Algeria|34.7932|5.7389
BSL|EuroAirport Basel–Mulhouse–Freiburg|Bâle / Mulhouse|FR|France|47.6007|7.5211
BSO|Basco Airport|Basco|PH|Philippines|20.4513|121.9800
BSR|Basra International Airport|Basra|IQ|Iraq|30.5491|47.6621
BSZ|Manas International Airport|Bishkek|KG|Kyrgyzstan|43.0613|74.4776
BTC|Batticaloa International Airport|Batticaloa|LK|Sri Lanka|7.7051|81.6772
BTH|Hang Nadim International Airport|Batam|ID|Indonesia|1.1210|104.1190
BTI|Barter Island Long Range Radar Station Airport|Barter Island|US|United States|70.1340|-143.5820
BTJ|Sultan Iskandar Muda International Airport|Banda Aceh|ID|Indonesia|5.5251|95.4200
BTK|Bratsk Airport|Bratsk|RU|Russia|56.3696|101.7018
BTM|Bert Mooney Airport|Butte|US|United States|45.9548|-112.4970
BTR|Baton Rouge Metropolitan Airport|Baton Rouge|US|United States|30.5332|-91.1496
BTS|M. R. Štefánik Airport|Bratislava|SK|Slovakia|48.1702|17.2127
BTU|Bintulu Airport|Bintulu|MY|Malaysia|3.1239|113.0200
BTV|Patrick Leahy Burlington International Airport|Burlington|US|United States|44.4719|-73.1533
BUA|Buka Airport|Buka Island|PG|Papua New Guinea|-5.4223|154.6727
BUD|Budapest Liszt Ferenc International Airport|Budapest|HU|Hungary|47.4302|19.2624
BUF|Buffalo Niagara International Airport|Buffalo|US|United States|42.9405|-78.7322
BUN|Gerardo Tobar López Airport|Buenaventura|CO|Colombia|3.8196|-76.9898
BUQ|Joshua Mqabuko Nkomo International Airport|Bulawayo|ZW|Zimbabwe|-20.0163|28.6229
BUR|Hollywood Burbank/Bob Hope Airport|Burbank|US|United States|34.2028|-118.3581
BUS|Alexander Kartveli Batumi International Airport|Batumi|GE|Georgia|41.6094|41.6003
BUX|Bunia Airport|Bunia|CD|Democratic Republic of the Congo|1.5657|30.2207
BUZ|Bushehr Airport|Bushehr|IR|Iran|28.9448|50.8346
        """.trimIndent(),
        """
BVA|Beauvais-Tillé airport|Beauvais|FR|France|49.4544|2.1128
BVB|Atlas Brasil Cantanhede International Airport|Boa Vista|BR|Brazil|2.8462|-60.6906
BVC|Aristides Pereira International Airport|Rabil|CV|Cape Verde|16.1365|-22.8889
BVE|Brive Souillac airport|Brive|FR|France|45.0397|1.4856
BVG|Berlevåg Airport|Berlevåg|NO|Norway|70.8715|29.0341
BVH|Brigadeiro Camarão Airport|Vilhena|BR|Brazil|-12.6944|-60.0983
BVI|Birdsville Airport|Birdsville Airport|AU|Australia|-25.8975|139.3480
BVJ|Bovanenkovo Airport|Bovanenkovo|RU|Russia|70.3153|68.3336
BWA|Gautam Buddha International Airport|Siddharthanagar (Bhairahawa)|NP|Nepal|27.5046|83.4104
BWI|Baltimore/Washington International Thurgood Marshall Airport|Baltimore|US|United States|39.1754|-76.6683
BWK|Brač Airport|Gornji Humac|HR|Croatia|43.2845|16.6784
BWN|Brunei International Airport|Bandar Seri Begawan|BN|Brunei|4.9442|114.9280
BWO|Balakovo Airport|Balakovo|RU|Russia|51.8583|47.7456
BWT|Wynyard Airport|Burnie|AU|Australia|-40.9970|145.7260
BXH|Balkhash Airport|Balkhash|KZ|Kazakhstan|46.8942|75.0045
BXR|Bam Airport|Bam|IR|Iran|29.0842|58.4500
BXU|Bancasi Airport|Butuan|PH|Philippines|8.9515|125.4788
BXY|Baikonur Krayniy International Airport|Baikonur|KZ|Kazakhstan|45.6220|63.2108
BYK|Bouaké Airport|Bouaké|CI|Côte d'Ivoire|7.7388|-5.0737
BYM|Carlos Manuel de Cespedes Airport|Bayamo|CU|Cuba|20.3964|-76.6214
BYN|Bayankhongor Airport|Bayankhongor|MN|Mongolia|46.1633|100.7040
BZE|Philip S. W. Goldson International Airport|Belize City|BZ|Belize|17.5400|-88.3036
BZG|Ignacy Jan Paderewski Bydgoszcz Airport|Bydgoszcz|PL|Poland|53.0968|17.9777
BZI|Balıkesir Airport|Balıkesir|TR|Turkey|39.6193|27.9260
BZL|Barisal Airport|Barisal|BD|Bangladesh|22.8010|90.3012
BZN|Bozeman Yellowstone International Airport|Bozeman|US|United States|45.7789|-111.1537
BZO|Bolzano Airport|Bolzano (BZ)|IT|Italy|46.4592|11.3261
BZR|Béziers Vias airport|Béziers|FR|France|43.3235|3.3539
BZV|Maya-Maya International Airport|Brazzaville|CG|Republic of the Congo|-4.2517|15.2530
BZX|Bazhong Enyang Airport|Bazhong|CN|China|31.7384|106.6449
CAB|Cabinda Airport|Cabinda|AO|Angola|-5.5984|12.1881
CAC|Coronel Adalberto Mendes da Silva Airport|Cascavel|BR|Brazil|-25.0003|-53.5012
CAE|Columbia Metropolitan Airport|Columbia|US|United States|33.9382|-81.1230
CAG|Cagliari Elmas Airport|Cagliari|IT|Italy|39.2515|9.0543
CAH|Cà Mau Airport|Ca Mau City|VN|Vietnam|9.1777|105.1778
CAI|Cairo International Airport|Cairo|EG|Egypt|30.1115|31.3967
CAJ|Canaima Airport|Canaima|VE|Venezuela|6.2320|-62.8548
CAK|Akron Canton Regional Airport|Akron|US|United States|40.9161|-81.4422
CAL|Campbeltown Airport|Campbeltown|GB|United Kingdom|55.4372|-5.6864
CAN|Guangzhou Baiyun International Airport|Guangzhou|CN|China|23.3924|113.2990
CAP|Cap Haitien International Airport|Cap Haitien|HT|Haiti|19.7255|-72.2007
CAT|Cascais Airport|Cascais|PT|Portugal|38.7250|-9.3552
CAW|Bartolomeu Lisandro Airport|Campos dos Goytacazes|BR|Brazil|-21.6983|-41.3017
CAY|Cayenne – Félix Eboué Airport|Matoury|GF|French Guiana|4.8200|-52.3613
CAZ|Cobar Airport|Cobar Airport|AU|Australia|-31.5383|145.7940
CBB|Jorge Wilsterman International Airport|Cochabamba|BO|Bolivia|-17.4211|-66.1771
CBH|Béchar Boudghene Ben Ali Lotfi Airport|Béchar|DZ|Algeria|31.6457|-2.2699
CBO|Cotabato (Awang) Airport|Datu Odin Sinsuat|PH|Philippines|7.1648|124.2099
CBQ|Margaret Ekpo International Airport|Calabar|NG|Nigeria|4.9760|8.3472
CBR|Canberra Airport|Canberra|AU|Australia|-35.3069|149.1950
CBT|Catumbela Airport|Catumbela|AO|Angola|-12.4792|13.4869
CCC|Jardines Del Rey Airport|Cayo Coco|CU|Cuba|22.4610|-78.3284
CCE|Capital International Airport|New Cairo|EG|Egypt|30.0647|31.8400
CCF|Carcassonne Salvaza Airport|Carcassonne|FR|France|43.2160|2.3063
CCJ|Calicut International Airport|Calicut|IN|India|11.1360|75.9552
CCK|Cocos (Keeling) Islands Airport|West Island|CC|Cocos (Keeling) Islands|-12.1922|96.8341
CCP|Carriel Sur International Airport|Concepcion|CL|Chile|-36.7724|-73.0628
CCR|Buchanan Field|Concord|US|United States|37.9897|-122.0570
CCS|Maiquetía Simón Bolívar International Airport|Maiquetía|VE|Venezuela|10.6022|-66.9912
CCU|Netaji Subhash Chandra Bose International Airport|Kolkata|IN|India|22.6540|88.4476
CCZ|Chub Cay Airport|Chub Cay|BS|Bahamas|25.4171|-77.8809
CDB|Cold Bay Airport|Cold Bay|US|United States|55.2079|-162.7250
CDC|Cedar City Regional Airport|Cedar City|US|United States|37.7010|-113.0990
CDE|Chengde Puning Airport|Chengde|CN|China|41.1225|118.0739
CDG|Charles de Gaulle International Airport|Paris|FR|France|49.0090|2.5541
CDP|Kadapa Airport|Kadapa|IN|India|14.5132|78.7692
CDR|Chadron Municipal Airport|Chadron|US|United States|42.8376|-103.0950
CDT|Castellón-Costa Azahar Airport|Castellón de la Plana|ES|Spain|40.2139|0.0733
CDV|Merle K (Mudhole) Smith Airport|Cordova|US|United States|60.4918|-145.4780
CEB|Mactan Cebu International Airport|Cebu City/Lapu-Lapu City|PH|Philippines|10.3093|123.9797
CEC|Jack Mc Namara Field Airport|Crescent City|US|United States|41.7789|-124.2364
CED|Ceduna Airport|Ceduna Airport|AU|Australia|-32.1306|133.7100
CEE|Cherepovets Airport|Cherepovets|RU|Russia|59.2736|38.0158
CEI|Mae Fah Luang - Chiang Rai International Airport|Chiang Rai|TH|Thailand|19.9523|99.8829
CEK|Kurchatov Chelyabinsk International Airport|Chelyabinsk|RU|Russia|55.3031|61.5049
CEN|Ciudad Obregón International Airport|Ciudad Obregón|MX|Mexico|27.3926|-109.8330
CEZ|Cortez Municipal Airport|Cortez|US|United States|37.3030|-108.6280
CFE|Clermont-Ferrand Auvergne airport|Clermont-Ferrand|FR|France|45.7867|3.1692
CFG|Jaime Gonzalez Airport|Cienfuegos|CU|Cuba|22.1500|-80.4142
CFK|Chlef Aboubakr Belkaid International Airport|Chlef|DZ|Algeria|36.2166|1.3411
CFN|Donegal Airport|Donegal|IE|Ireland|55.0442|-8.3410
CFR|Caen Carpiquet airport|Caen|FR|France|49.1768|-0.4549
CFS|Coffs Harbour Airport|Coffs Harbour|AU|Australia|-30.3206|153.1160
CFU|Corfu Ioannis Kapodistrias International Airport|Kerkyra (Corfu)|GR|Greece|39.6014|19.9122
CGB|Várzea Grande–Marechal Rondon International Airport|Cuiabá|BR|Brazil|-15.6529|-56.1167
CGD|Changde Taohuayuan Airport|Changde (Dingcheng)|CN|China|28.9189|111.6400
CGH|Congonhas–Deputado Freitas Nobre Airport|São Paulo|BR|Brazil|-23.6277|-46.6546
CGI|Cape Girardeau Regional Airport|Cape Girardeau|US|United States|37.2253|-89.5708
CGK|Soekarno-Hatta International Airport|Jakarta|ID|Indonesia|-6.1256|106.6560
CGM|Camiguin Airport|Mambajao|PH|Philippines|9.2539|124.7091
CGN|Cologne Bonn Airport|Köln (Cologne)|DE|Germany|50.8659|7.1427
CGO|Zhengzhou Xinzheng International Airport|Zhengzhou|CN|China|34.5265|113.8492
CGP|Shah Amanat International Airport|Chattogram (Chittagong)|BD|Bangladesh|22.2496|91.8133
CGQ|Changchun Longjia International Airport|Changchun|CN|China|43.9962|125.6850
CGR|Campo Grande Airport|Campo Grande|BR|Brazil|-20.4700|-54.6740
CGY|Laguindingan International Airport|Laguindingan|PH|Philippines|8.6122|124.4565
CHA|Chattanooga Metropolitan Airport (Lovell Field)|Chattanooga|US|United States|35.0353|-85.2038
CHC|Christchurch International Airport|Christchurch|NZ|New Zealand|-43.4890|172.5321
CHG|Chaoyang Airport|Shuangta, Chaoyang|CN|China|41.5381|120.4350
CHH|Chachapoyas Airport|Chachapoyas|PE|Peru|-6.2019|-77.8562
CHM|FAP Lieutenant Jaime Andres de Montreuil Morales Airport|Chimbote|PE|Peru|-9.1496|-78.5238
CHO|Charlottesville Albemarle Airport|Charlottesville|US|United States|38.1386|-78.4529
CHQ|Chania International Airport|Souda|GR|Greece|35.5312|24.1507
CHS|Charleston International Airport|Charleston|US|United States|32.8962|-80.0382
CHT|Inia William Tuuta Memorial Airport|Te One|NZ|New Zealand|-43.8119|-176.4651
CHX|Changuinola Captain Manuel Niño International Airport|Changuinola|PA|Panama|9.4590|-82.5151
CIA|Ciampino–G. B. Pastine International Airport|Rome|IT|Italy|41.7988|12.5953
CID|The Eastern Iowa Airport|Cedar Rapids|US|United States|41.8847|-91.7108
CIF|Chifeng Yulong Airport|Chifeng|CN|China|42.1597|118.8410
CIJ|Capitán Aníbal Arab Airport|Cobija|BO|Bolivia|-11.0391|-68.7828
CIT|Shymkent International Airport|Shymkent|KZ|Kazakhstan|42.3650|69.4756
CIU|Chippewa County International Airport|Kincheloe|US|United States|46.2420|-84.4621
CIW|Canouan Airport|Canouan|VC|Saint Vincent and the Grenadines|12.6990|-61.3424
CIX|Capitán FAP José A. Quiñones González International Airport|Chiclayo|PE|Peru|-6.7892|-79.8283
CIY|Comiso Airport|Comiso|IT|Italy|36.9958|14.6089
CJA|Mayor General FAP Armando Revoredo Iglesias Airport|Cajamarca|PE|Peru|-7.1392|-78.4894
CJB|Coimbatore International Airport|Coimbatore|IN|India|11.0300|77.0434
CJC|El Loa Airport|Calama|CL|Chile|-22.4982|-68.9036
CJJ|Cheongju International Airport|Cheongju|KR|South Korea|36.7156|127.5003
CJL|Chitral Airport|Chitral|PK|Pakistan|35.8862|71.7999
CJM|Chumphon Airport|Chumphon|TH|Thailand|10.7112|99.3617
CJS|Abraham González International Airport|Ciudad Juárez|MX|Mexico|31.6367|-106.4285
CJU|Jeju International Airport|Jeju City|KR|South Korea|33.5121|126.4925
CKB|North Central West Virginia Airport|Bridgeport|US|United States|39.2966|-80.2281
CKG|Chongqing Jiangbei International Airport|Chongqing|CN|China|29.7123|106.6519
CKH|Chokurdakh Airport|Chokurdah|RU|Russia|70.6231|147.9020
CKS|Carajás Airport|Parauapebas|BR|Brazil|-6.1178|-50.0034
CKY|Ahmed Sékou Touré International Airport|Conakry|GN|Guinea|9.5769|-13.6120
CKZ|Çanakkale Airport|Çanakkale|TR|Turkey|40.1377|26.4268
CLD|McClellan-Palomar Airport|Carlsbad|US|United States|33.1283|-117.2800
CLE|Cleveland Hopkins International Airport|Cleveland|US|United States|41.4117|-81.8498
CLJ|Avram Iancu Cluj International Airport|Cluj-Napoca|RO|Romania|46.7860|23.6857
CLL|Easterwood Field|College Station|US|United States|30.5886|-96.3638
CLO|Alfonso Bonilla Aragon International Airport|Cali|CO|Colombia|3.5427|-76.3819
CLQ|Licenciado Miguel de la Madrid International Airport|Colima|MX|Mexico|19.2770|-103.5770
CLT|Charlotte Douglas International Airport|Charlotte|US|United States|35.2140|-80.9431
CLY|Calvi Sainte Catherine Airport|Calvi|FR|France|42.5304|8.7930
CMA|Cunnamulla Airport|Cunnamulla Airport|AU|Australia|-28.0300|145.6220
CMB|Bandaranaike International Colombo Airport|Colombo|LK|Sri Lanka|7.1808|79.8841
CME|Ciudad del Carmen International Airport|Ciudad del Carmen|MX|Mexico|18.6515|-91.7994
CMF|Chambéry Aix les Bains airport|Chambéry|FR|France|45.6381|5.8802
CMG|Corumbá International Airport|Corumbá|BR|Brazil|-19.0119|-57.6728
CMH|John Glenn Columbus International Airport|Columbus|US|United States|39.9980|-82.8919
CMI|University of Illinois Willard Airport|Savoy|US|United States|40.0398|-88.2762
CMN|Mohammed V International Airport|Casablanca|MA|Morocco|33.3675|-7.5900
CMU|Chimbu Airport|Kundiawa|PG|Papua New Guinea|-6.0243|144.9710
CMW|Ignacio Agramonte International Airport|Camaguey|CU|Cuba|21.4199|-77.8480
CMX|Houghton County Memorial Airport|Hancock|US|United States|47.1684|-88.4891
CNB|Coonamble Airport|Coonamble Airport|AU|Australia|-30.9809|148.3778
CND|Mihail Kogălniceanu International Airport|Constanța|RO|Romania|44.3622|28.4883
CNF|Tancredo Neves International Airport|Belo Horizonte|BR|Brazil|-19.6357|-43.9669
CNJ|Cloncurry Airport|Cloncurry|AU|Australia|-20.6686|140.5040
CNM|Cavern City Air Terminal|Carlsbad|US|United States|32.3375|-104.2630
CNN|Kannur International Airport|Kannur|IN|India|11.9163|75.5450
CNP|Neerlerit Inaat Airport|Neerlerit Inaat|GL|Greenland|70.7431|-22.6505
CNQ|Corrientes Airport|Corrientes|AR|Argentina|-27.4455|-58.7619
CNS|Cairns International Airport|Cairns|AU|Australia|-16.8789|145.7495
CNX|Chiang Mai International Airport|Chiang Mai|TH|Thailand|18.7668|98.9626
CNY|Canyonlands Regional Airport|Moab|US|United States|38.7550|-109.7550
COD|Yellowstone Regional Airport|Cody|US|United States|44.5202|-109.0240
COK|Cochin International Airport|Kochi|IN|India|10.1510|76.4008
COO|Cotonou Cadjehoun International Airport|Cotonou|BJ|Benin|6.3572|2.3843
COQ|Choibalsan Airport|Choibalsan Airport|MN|Mongolia|48.1354|114.6472
COR|Ingeniero Aeronáutico Ambrosio L.V. Taravella International Airport|Cordoba|AR|Argentina|-31.3123|-64.2083
COS|Colorado Springs Airport|Colorado Springs|US|United States|38.8058|-104.7010
COU|Columbia Regional Airport|Columbia|US|United States|38.8181|-92.2196
COV|Çukurova International Airport|Tarsus|TR|Turkey|36.8915|35.0712
CPC|Aviador C. Campos Airport|Chapelco/San Martin de los Andes|AR|Argentina|-40.0754|-71.1373
CPD|Coober Pedy Airport|Coober Pedy|AU|Australia|-29.0383|134.7222
CPE|Ingeniero Alberto Acuña Ongay International Airport|Campeche|MX|Mexico|19.8160|-90.5001
CPH|Copenhagen Kastrup Airport|Copenhagen|DK|Denmark|55.6179|12.6560
CPO|Desierto de Atacama Airport|Copiapo|CL|Chile|-27.2612|-70.7792
CPR|Casper-Natrona County International Airport|Casper|US|United States|42.9074|-106.4616
CPT|Cape Town International Airport|Cape Town|ZA|South Africa|-33.9740|18.6043
CPV|Presidente João Suassuna Airport|Campina Grande|BR|Brazil|-7.2697|-35.8961
CPX|Benjamin Rivera Noriega Airport|Culebra|PR|Puerto Rico|18.3130|-65.3039
CQW|Chongqing Xiannüshan Airport|Wulong|CN|China|29.4657|107.6937
CRA|Craiova International Airport|Craiova|RO|Romania|44.3181|23.8886
CRD|General Enrique Mosconi International Airport|Comodoro Rivadavia|AR|Argentina|-45.7869|-67.4634
CRI|Colonel Hill Airport|Colonel Hill|BS|Bahamas|22.7456|-74.1824
CRK|Clark International Airport / Clark Air Base|Mabalacat|PH|Philippines|15.1860|120.5600
CRL|Brussels South Charleroi Airport|Charleroi|BE|Belgium|50.4620|4.4596
CRM|Catarman National Airport|Catarman|PH|Philippines|12.5016|124.6353
CRP|Corpus Christi International Airport|Corpus Christi|US|United States|27.7704|-97.5012
CRV|Crotone Sant'Anna Pythagoras Airport|Isola di Capo Rizzuto (KR)|IT|Italy|38.9972|17.0802
CRW|Yeager Airport|Charleston|US|United States|38.3731|-81.5932
CRZ|Türkmenabat International Airport|Türkmenabat|TM|Turkmenistan|38.9307|63.5640
CSG|Columbus Airport|Columbus|US|United States|32.5164|-84.9396
CSK|Cap Skirring Airport|Cap Skirring|SN|Senegal|12.3953|-16.7480
CSW|Cabo San Lucas International Airport|Cabo San Lucas|MX|Mexico|22.9491|-109.9395
CSX|Changsha Huanghua International Airport|Changsha (Changsha)|CN|China|28.1892|113.2200
CSY|Cheboksary Airport|Cheboksary|RU|Russia|56.0903|47.3473
CTA|Catania-Fontanarossa Airport|Catania|IT|Italy|37.4668|15.0664
CTC|Coronel Felipe Varela International Airport|Catamarca|AR|Argentina|-28.5931|-65.7512
CTD|Alonso Valderrama Airport|Chitré|PA|Panama|7.9878|-80.4098
CTG|Rafael Nuñez International Airport|Cartagena|CO|Colombia|10.4424|-75.5130
CTL|Charleville Airport|Charleville|AU|Australia|-26.4133|146.2620
CTM|Chetumal International Airport|Chetumal|MX|Mexico|18.5050|-88.3280
CTN|Cooktown Airport|Cooktown Airport|AU|Australia|-15.4436|145.1832
CTS|New Chitose Airport|Sapporo|JP|Japan|42.7748|141.6904
CTU|Chengdu Shuangliu International Airport|Chengdu|CN|China|30.5583|103.9460
CUC|Camilo Daza International Airport|Cúcuta|CO|Colombia|7.9276|-72.5115
CUE|Mariscal Lamar Airport|Cuenca|EC|Ecuador|-2.8895|-78.9844
CUF|Cuneo International Airport|Levaldigi (CN)|IT|Italy|44.5475|7.6230
CUK|Caye Caulker Airport|Caye Caulker|BZ|Belize|17.7350|-88.0329
CUL|Bachigualato Federal International Airport|Culiacán|MX|Mexico|24.7650|-107.4752
CUM|Antonio José de Sucre Airport|Cumaná|VE|Venezuela|10.4503|-64.1305
CUN|Cancún International Airport|Cancún|MX|Mexico|21.0408|-86.8735
CUP|General Francisco Bermúdez Airport|Carúpano|VE|Venezuela|10.6600|-63.2617
CUQ|Coen Airport|Coen|AU|Australia|-13.7611|143.1133
CUR|Hato International Airport|Willemstad|CW|Curaçao|12.1889|-68.9598
CUU|General Roberto Fierro Villalobos International Airport|Chihuahua|MX|Mexico|28.7026|-105.9638
CUZ|Alejandro Velasco Astete International Airport|Cusco|PE|Peru|-13.5357|-71.9388
CVG|Cincinnati Northern Kentucky International Airport|Cincinnati / Covington|US|United States|39.0488|-84.6678
CVM|General Pedro Jose Mendez International Airport|Ciudad Victoria|MX|Mexico|23.7033|-98.9565
CVN|Clovis Municipal Airport|Clovis|US|United States|34.4266|-103.0788
CVQ|Carnarvon Airport|Carnarvon|AU|Australia|-24.8843|113.6664
CWA|Central Wisconsin Airport|Mosinee|US|United States|44.7774|-89.6702
CWB|Curitiba-Afonso Pena International Airport|Curitiba|BR|Brazil|-25.5285|-49.1758
CWJ|Cangyuan Washan Airport|Lincang (Cangyuan)|CN|China|23.2763|99.3732
CWL|Cardiff International Airport|Cardiff|GB|United Kingdom|51.3967|-3.3433
CXB|Cox's Bazar Airport|Cox's Bazar|BD|Bangladesh|21.4575|91.9633
CXI|Cassidy International Airport|Kiritimati|KI|Kiribati|1.9863|-157.3500
CXJ|Hugo Cantergiani Regional Airport|Caxias do Sul|BR|Brazil|-29.1972|-51.1876
CXP|Tunggul Wulung Airport|Cilacap|ID|Indonesia|-7.6451|109.0340
CXR|Cam Ranh International Airport / Cam Ranh Air Base|Nha Trang/nha Trang aiurportCam Ranh|VN|Vietnam|11.9982|109.2190
CYA|Antoine-Simon International Airport|Les Cayes|HT|Haiti|18.2711|-73.7883
CYB|Charles Kirkconnell International Airport|West End|KY|Cayman Islands|19.6870|-79.8828
CYC|Caye Chapel Airport|Caye Chapel|BZ|Belize|17.6838|-88.0450
CYI|Chiayi Airport|Shuishang|TW|Taiwan|23.4626|120.3905
CYO|Vilo Acuña International Airport|Cayo Largo del Sur|CU|Cuba|21.6165|-81.5460
CYP|Calbayog Airport|Calbayog City|PH|Philippines|12.0726|124.5451
CYS|Cheyenne Regional Jerry Olson Field|Cheyenne|US|United States|41.1557|-104.8120
CYX|Cherskiy Airport|Cherskiy|RU|Russia|68.7406|161.3380
CYZ|Cauayan Airport|Cauayan City|PH|Philippines|16.9299|121.7530
CZE|José Leonardo Chirinos Airport|Coro|VE|Venezuela|11.4149|-69.6809
CZH|Corozal Airport|Corozal|BZ|Belize|18.3822|-88.4119
CZL|Mohamed Boudiaf International Airport|Constantine|DZ|Algeria|36.2760|6.6204
CZM|Cozumel International Airport|Cozumel|MX|Mexico|20.5149|-86.9285
CZS|Cruzeiro do Sul Airport|Cruzeiro Do Sul|BR|Brazil|-7.5999|-72.7695
CZU|Las Brujas Airport|Corozal|CO|Colombia|9.3327|-75.2856
CZX|Changzhou Benniu International Airport|Changzhou|CN|China|31.9205|119.7755
DAB|Daytona Beach International Airport|Daytona Beach|US|United States|29.1825|-81.0595
DAC|Hazrat Shahjalal International Airport|Dhaka|BD|Bangladesh|23.8433|90.3978
DAD|Da Nang International Airport|Da Nang|VN|Vietnam|16.0439|108.1990
DAL|Dallas Love Field|Dallas|US|United States|32.8448|-96.8477
DAM|Damascus International Airport|Damascus|SY|Syria|33.4115|36.5156
DAR|Julius Nyerere International Airport|Dar es Salaam|TZ|Tanzania|-6.8735|39.2073
DAT|Datong Yungang International Airport|Datong|CN|China|40.0614|113.4805
DAU|Daru Airport|Daru|PG|Papua New Guinea|-9.0868|143.2080
DAV|Enrique Malek International Airport|David|PA|Panama|8.3890|-82.4364
DAY|James M. Cox Dayton International Airport|Dayton|US|United States|39.9024|-84.2194
DBB|El Alamein International Airport|El Alamein|EG|Egypt|30.9243|28.4616
DBC|Baicheng Chang'an Airport|Baicheng|CN|China|45.5053|123.0197
DBO|Dubbo City Regional Airport|Dubbo|AU|Australia|-32.2167|148.5750
DBQ|Dubuque Regional Airport|Dubuque|US|United States|42.4020|-90.7095
DBR|Darbhanga Airport|Darbhanga|IN|India|26.1928|85.9169
DBV|Dubrovnik Ruđer Bošković Airport|Dubrovnik|HR|Croatia|42.5622|18.2655
DCA|Ronald Reagan Washington National Airport|Washington|US|United States|38.8521|-77.0377
DCF|Canefield Airport|Canefield|DM|Dominica|15.3367|-61.3921
DCM|Castres Mazamet Airport|Castres|FR|France|43.5563|2.2892
DCY|Daocheng Yading Airport|Garzê (Daocheng)|CN|China|29.3163|100.0603
DDC|Dodge City Regional Airport|Dodge City|US|United States|37.7634|-99.9656
DDG|Dandong Langtou International Airport|Dandong (Zhenxing)|CN|China|40.0255|124.2867
DDR|Shigatse Tingri Airport|Xigazê (Dingri)|CN|China|28.6046|86.7980
DEA|Dera Ghazi Khan Airport|Dera Ghazi Khan|PK|Pakistan|29.9610|70.4859
DEB|Debrecen International Airport|Debrecen|HU|Hungary|47.4895|21.6163
DEC|Decatur Airport|Decatur|US|United States|39.8346|-88.8657
DED|Dehradun Jolly Grant Airport|Dehradun (Jauligrant)|IN|India|30.1892|78.1767
DEF|Dezful Airport|Dezful|IR|Iran|32.4344|48.3976
DEL|Indira Gandhi International Airport|Delhi|IN|India|28.5556|77.0952
DEN|Denver International Airport|Denver|US|United States|39.8600|-104.6738
DFW|Dallas Fort Worth International Airport|Dallas|US|United States|32.8968|-97.0380
DGA|Dangriga Airport|Dangriga|BZ|Belize|16.9825|-88.2310
DGO|General Guadalupe Victoria International Airport|Durango|MX|Mexico|24.1255|-104.5279
DGT|Sibulan Airport|Dumaguete City|PH|Philippines|9.3342|123.3019
DHA|King Abdulaziz Air Base|Dhahran|SA|Saudi Arabia|26.2654|50.1520
DHM|Kangra Airport|Kangra|IN|India|32.1649|76.2630
DHN|Dothan Regional Airport|Dothan|US|United States|31.3213|-85.4496
DHX|Dhoho International Airport|Kediri|ID|Indonesia|-7.7495|111.9468
DIB|Dibrugarh Airport|Dibrugarh|IN|India|27.4839|95.0169
DIE|Arrachart Airport|Antisiranana|MG|Madagascar|-12.3494|49.2917
DIG|Diqing Shangri-La Airport|Diqing (Shangri-La)|CN|China|27.7936|99.6772
DIK|Dickinson Theodore Roosevelt Regional Airport|Dickinson|US|United States|46.7975|-102.8019
DIL|Presidente Nicolau Lobato International Airport|Dili|TL|Timor-Leste|-8.5466|125.5245
DIN|Dien Bien Phu Airport|Dien Bien Phu|VN|Vietnam|21.3975|103.0080
DIR|Aba Tenna Dejazmach Yilma International Airport|Dire Dawa|ET|Ethiopia|9.6235|41.8550
DIY|Diyarbakır Airport|Diyarbakır|TR|Turkey|37.8939|40.2010
DJE|Djerba Zarzis International Airport|Mellita|TN|Tunisia|33.8755|10.7771
DJG|Tiska Djanet Airport|Djanet|DZ|Algeria|24.2854|9.4637
DJJ|Dortheys Hiyo Eluay International Airport|Sentani|ID|Indonesia|-2.5796|140.5199
DJT|President Donald J. Trump International Airport|West Palm Beach|US|United States|26.6832|-80.0956
DKA|Umaru Musa Yar'adua Airport|Katsina|NG|Nigeria|13.0078|7.6604
DKR|Léopold Sédar Senghor International Airport|Dakar|SN|Senegal|14.7423|-17.4792
DLA|Douala International Airport|Douala|CM|Cameroon|4.0061|9.7195
DLC|Dalian Zhoushuizi International Airport|Dalian (Ganjingzi)|CN|China|38.9657|121.5385
DLE|Dole Tavaux Airport|Dole|FR|France|47.0390|5.4276
DLG|Dillingham Airport|Dillingham|US|United States|59.0447|-158.5050
DLH|Duluth International Airport|Duluth|US|United States|46.8419|-92.1987
DLI|Lien Khuong Airport|Da Lat|VN|Vietnam|11.7506|108.3670
DLM|Dalaman International Airport|Dalaman|TR|Turkey|36.7131|28.7925
DLU|Dali Fengyi Airport|Dali (Xiaguan)|CN|China|25.6494|100.3190
DLZ|Dalanzadgad Airport|Dalanzadgad|MN|Mongolia|43.6086|104.3677
DMB|Taraz International Airport|Taraz|KZ|Kazakhstan|42.8536|71.3036
DME|Domodedovo International Airport|Moscow|RU|Russia|55.4088|37.9063
DMK|Don Mueang International Airport|Bangkok|TH|Thailand|13.9126|100.6070
DMM|King Fahd International Airport|Ad Dammam|SA|Saudi Arabia|26.4691|49.7982
DMU|Dimapur Airport|Dimapur|IN|India|25.8839|93.7711
DNA|Kadena Air Base|Okinawa|JP|Japan|26.3517|127.7694
DND|Dundee Airport|Dundee|GB|United Kingdom|56.4525|-3.0258
DNH|Dunhuang Mogao International Airport|Dunhuang|CN|China|40.1620|94.8128
DNZ|Çardak Airport|Denizli|TR|Turkey|37.7856|29.7013
DOD|Dodoma Airport|Dodoma|TZ|Tanzania|-6.1706|35.7560
DOG|Dongola Airport|Dongola|SD|Sudan|19.1537|30.4301
DOH|Hamad International Airport|Doha|QA|Qatar|25.2731|51.6081
DOL|Deauville Normandie airport|Deauville|FR|France|49.3652|0.1545
DOM|Douglas-Charles Airport|Marigot|DM|Dominica|15.5467|-61.3011
DOV|Dover Civil Air Terminal/Dover Air Force Base|Dover|US|United States|39.1295|-75.4660
DOY|Dongying Shengli Airport|Dongying (Kenli)|CN|China|37.5014|118.7899
DPL|Dipolog Airport|Dipolog|PH|Philippines|8.6020|123.3419
DPO|Devonport Airport|Devonport|AU|Australia|-41.1697|146.4300
DPS|Denpasar I Gusti Ngurah Rai International Airport|Denpasar|ID|Indonesia|-8.7484|115.1671
DQM|Duqm International Airport|Duqm|OM|Oman|19.5019|57.6342
DRG|Deering Airport|Deering|US|United States|66.0689|-162.7669
DRO|Durango La Plata County Airport|Durango|US|United States|37.1515|-107.7540
DRP|Bicol International Airport|Legazpi|PH|Philippines|13.1119|123.6768
DRS|Dresden Airport|Dresden|DE|Germany|51.1341|13.7678
DRW|Darwin International Airport / RAAF Darwin|Darwin|AU|Australia|-12.4150|130.8818
DSI|Destin Executive Airport|Destin|US|United States|30.4001|-86.4715
DSM|Des Moines International Airport|Des Moines|US|United States|41.5340|-93.6567
DSN|Ordos Ejin Horo International Airport|Ordos|CN|China|39.4935|109.8599
DSO|Sondok Airport|Sŏndŏng-ni|KP|North Korea|39.7452|127.4740
DSS|Blaise Diagne International Airport|Dakar|SN|Senegal|14.6709|-17.0728
DSY|Dara Sakor International Airport|Ta Noun|KH|Cambodia|10.9142|103.2267
DTM|Dortmund Airport|Dortmund|DE|Germany|51.5183|7.6122
DTU|Wudalianchi Dedu Airport|Heihe|CN|China|48.4410|126.1284
DTW|Detroit Metropolitan Wayne County Airport|Detroit|US|United States|42.2138|-83.3538
DUB|Dublin Airport|Dublin|IE|Ireland|53.4287|-6.2621
DUD|Dunedin International Airport|Dunedin|NZ|New Zealand|-45.9290|170.1978
DUE|Dundo Airport|Chitato|AO|Angola|-7.4009|20.8185
DUJ|DuBois Regional Airport|Dubois|US|United States|41.1783|-78.8987
DUM|Pinang Kampai Airport|Dumai|ID|Indonesia|1.6090|101.4335
DUR|King Shaka International Airport|Durban|ZA|South Africa|-29.6134|31.1179
DUS|Düsseldorf Airport|Düsseldorf|DE|Germany|51.2895|6.7668
DUT|Tom Madsen (Dutch Harbor) Airport|Unalaska|US|United States|53.8988|-166.5450
DVL|Devils Lake Regional Airport|Devils Lake|US|United States|48.1155|-98.9088
DVO|Francisco Bangoy International Airport|Davao|PH|Philippines|7.1255|125.6460
DWC|Al Maktoum International Airport|Dubai(Jebel Ali)|AE|United Arab Emirates|24.8962|55.1624
DWD|Dawadmi Domestic Airport|Dawadmi|SA|Saudi Arabia|24.4499|44.1212
DXB|Dubai International Airport|Dubai|AE|United Arab Emirates|25.2498|55.3710
DXN|Noida International Airport|Gautam Buddha Nagar|IN|India|28.1799|77.6118
DYG|Zhangjiajie Hehua International Airport|Zhangjiajie (Yongding)|CN|China|29.1047|110.4428
DYR|Ugolny Yuri Ryktheu Airport|Anadyr|RU|Russia|64.7349|177.7410
DYU|Dushanbe International Airport|Dushanbe|TJ|Tajikistan|38.5437|68.8230
DZA|Dzaoudzi Pamandzi International Airport|Dzaoudzi|YT|Mayotte|-12.8093|45.2818
DZH|Dazhou Jinya Airport|Dazhou (Dachuan)|CN|China|31.0488|107.4356
DZN|Zhezkazgan National Airport|Zhezkazgan|KZ|Kazakhstan|47.7090|67.7381
EAM|Najran Domestic Airport|Najran|SA|Saudi Arabia|17.6114|44.4192
EAR|Kearney Regional Airport|Kearney|US|United States|40.7270|-99.0068
EAS|San Sebastián Airport|Hondarribia|ES|Spain|43.3565|-1.7906
EAT|Pangborn Memorial Airport|Wenatchee|US|United States|47.3989|-120.2070
EAU|Chippewa Valley Regional Airport|Eau Claire|US|United States|44.8658|-91.4843
EAX|Eduard Alexander Gummels Airport|Kwatta|SR|Suriname|5.8638|-55.1895
EBA|Marina di Campo Airport|Campo nell'Elba (LI)|IT|Italy|42.7609|10.2398
EBB|Entebbe International Airport|Entebbe|UG|Uganda|0.0424|32.4435
EBD|El-Obeid Airport|El-Obeid|SD|Sudan|13.1532|30.2327
EBJ|Esbjerg Airport|Esbjerg|DK|Denmark|55.5259|8.5534
EBL|Erbil International Airport|Arbil|IQ|Iraq|36.2360|43.9466
ECN|Ercan International Airport|Tymbou (Kirklar)|CY|Cyprus|35.1531|33.5074
ECP|Northwest Florida Beaches International Airport|Panama City Beach|US|United States|30.3571|-85.7954
EDI|Edinburgh Airport|Ingliston, Edinburgh|GB|United Kingdom|55.9501|-3.3723
EDL|Eldoret International Airport|Eldoret|KE|Kenya|0.4045|35.2389
EDO|Balıkesir Koca Seyit Airport|Edremit|TR|Turkey|39.5525|27.0102
EFL|Kefalonia International Airport "Anna Pollatou"|Kefallinia Island|GR|Greece|38.1201|20.5005
EGC|Bergerac Dordogne-Périgord airport|Bergerac|FR|France|44.8253|0.5186
EGE|Eagle County Regional Airport|Eagle|US|United States|39.6426|-106.9180
EGS|Egilsstaðir Airport|Egilsstaðir|IS|Iceland|65.2833|-14.4014
EGX|Egegik Airport|Egegik|US|United States|58.1844|-157.3749
EHU|Ezhou Huahu International Airport|Ezhou|CN|China|30.3412|115.0393
EIE|Yeniseysk Airport|Yeniseysk|RU|Russia|58.4742|92.1125
EIN|Eindhoven Airport|Eindhoven|NL|Netherlands|51.4501|5.3745
EIS|Terrance B. Lettsome International Airport|Beef Island|VG|British Virgin Islands|18.4455|-64.5417
EJA|Yariguíes Airport|Barrancabermeja|CO|Colombia|7.0243|-73.8068
EJH|Al Wajh Domestic Airport|Al Wajh|SA|Saudi Arabia|26.1986|36.4764
EKO|Elko Regional Airport|Elko|US|United States|40.8249|-115.7920
ELC|Elcho Island Airport|Elcho Island|AU|Australia|-12.0194|135.5710
ELD|South Arkansas Regional Airport at Goodwin Field|El Dorado|US|United States|33.2210|-92.8133
ELF|El Fasher Airport|El Fasher|SD|Sudan|13.6149|25.3246
ELG|El Golea Airport|El Menia|DZ|Algeria|30.5807|2.8616
ELH|North Eleuthera Airport|North Eleuthera|BS|Bahamas|25.4758|-76.6808
ELM|Elmira Corning Regional Airport|Elmira/Corning|US|United States|42.1599|-76.8916
ELP|El Paso International Airport|El Paso|US|United States|31.8099|-106.3756
ELQ|Prince Naif bin Abdulaziz International Airport|Qassim|SA|Saudi Arabia|26.3028|43.7744
ELS|King Phalo Airport|East London|ZA|South Africa|-33.0356|27.8259
ELU|Guemar Airport - مطار قمار بالوادي|Guemar|DZ|Algeria|33.5114|6.7768
EMA|East Midlands Airport|Nottingham, Leicestershire|GB|United Kingdom|52.8311|-1.3281
EMD|Emerald Airport|Emerald|AU|Australia|-23.5675|148.1790
EMK|Emmonak Airport|Emmonak|US|United States|62.7861|-164.4910
ENA|Kenai Municipal Airport|Kenai|US|United States|60.5709|-151.2452
ENF|Enontekio Airport|Enontekio|FI|Finland|68.3626|23.4243
        """.trimIndent(),
        """
ENH|Enshi Xujiaping Airport|Enshi (Enshi)|CN|China|30.3203|109.4850
ENO|Teniente Ramon A. Ayub Gonzalez International Airport|Encarnación|PY|Paraguay|-27.2275|-55.8376
ENU|Akanu Ibiam International Airport|Enegu|NG|Nigeria|6.4737|7.5605
ENY|Yan'an Nanniwan Airport|Yan'an (Baota)|CN|China|36.4794|109.4641
EOH|Enrique Olaya Herrera Airport|Medellín|CO|Colombia|6.2197|-75.5906
EOI|Eday Airport|Eday|GB|United Kingdom|59.1906|-2.7722
EPR|Esperance Airport|Esperance|AU|Australia|-33.6844|121.8230
EPU|Pärnu Airport|Pärnu|EE|Estonia|58.4190|24.4728
EQS|Esquel Brigadier Antonio Parodi International Airport|Esquel|AR|Argentina|-42.9080|-71.1395
ERC|Erzincan Airport|Erzincan|TR|Turkey|39.7102|39.5270
ERF|Erfurt-Weimar Airport|Erfurt|DE|Germany|50.9783|10.9607
ERH|Moulay Ali Cherif Airport|Errachidia|MA|Morocco|31.9475|-4.3983
ERI|Erie International Tom Ridge Field|Erie|US|United States|42.0831|-80.1739
ERL|Erenhot Saiwusu International Airport|Erenhot|CN|China|43.4241|112.0911
ERS|Eros Airport|Windhoek|NA|Namibia|-22.6049|17.0790
ERZ|Erzurum International Airport|Erzurum|TR|Turkey|39.9565|41.1702
ESB|Esenboğa International Airport|Ankara|TR|Turkey|40.1281|32.9951
ESC|Delta County Airport|Escanaba|US|United States|45.7232|-87.0886
ESD|Orcas Island Airport|Eastsound|US|United States|48.7082|-122.9100
ESL|Elista Airport|Elista|RU|Russia|46.3739|44.3309
ESM|Carlos Concha Torres International Airport|Tachina|EC|Ecuador|0.9785|-79.6266
ESR|Ricardo García Posada Airport|El Salvador|CL|Chile|-26.3111|-69.7652
ESU|Essaouira-Mogador Airport|Essaouira|MA|Morocco|31.3975|-9.6817
ETM|Ramon International Airport|Eilat|IL|Israel|29.7270|35.0141
ETR|Santa Rosa - Artillery Colonel Victor Larrea International Airport|Santa Rosa|EC|Ecuador|-3.4420|-79.9970
ETZ|Metz-Nancy-Lorraine Airport|Goin|FR|France|48.9821|6.2513
EUG|Eugene Airport|Eugene|US|United States|44.1246|-123.2120
EUN|Laayoune Hassan I International Airport|El Aaiún|EH|Western Sahara (disputed territory)|27.1425|-13.2249
EUX|F. D. Roosevelt Airport|Oranjestad|BQ|Caribbean Netherlands|17.4965|-62.9794
EVE|Harstad/Narvik Airport|Evenes|NO|Norway|68.4913|16.6781
EVN|Zvartnots International Airport|Yerevan|AM|Armenia|40.1489|44.3979
EVV|Evansville Regional Airport|Evansville|US|United States|38.0370|-87.5324
EWB|New Bedford Regional Airport|New Bedford|US|United States|41.6761|-70.9569
EWN|Coastal Carolina Regional Airport|New Bern|US|United States|35.0730|-77.0429
EWR|Newark Liberty International Airport|Newark|US|United States|40.6894|-74.1705
EXT|Exeter International Airport|Exeter, Devon|GB|United Kingdom|50.7343|-3.4140
EYK|Beloyarskiy Airport|Beloyarskiy Airport|RU|Russia|63.6869|66.6986
EYP|El Alcaravan - Yopal Airport|Yopal|CO|Colombia|5.3191|-72.3840
EYW|Key West International Airport|Key West|US|United States|24.5561|-81.7596
EZE|Ezeiza International Airport - Ministro Pistarini|Buenos Aires (Ezeiza)|AR|Argentina|-34.8222|-58.5358
EZS|Elazığ Airport|Elazığ|TR|Turkey|38.5980|39.2835
FAE|Vágar Airport|Vágar|FO|Faroe Islands|62.0633|-7.2758
FAI|Fairbanks International Airport|Fairbanks|US|United States|64.8151|-147.8560
FAO|Faro - Gago Coutinho International Airport|Faro|PT|Portugal|37.0159|-7.9709
FAR|Hector International Airport|Fargo|US|United States|46.9207|-96.8158
FAT|Fresno Yosemite International Airport|Fresno|US|United States|36.7758|-119.7180
FAV|Fakarava Airport|Fakarava Airport|PF|French Polynesia|-16.0547|-145.6579
FAY|Fayetteville Regional Airport - Grannis Field|Fayetteville|US|United States|34.9912|-78.8803
FBM|Lubumbashi International Airport|Lubumbashi|CD|Democratic Republic of the Congo|-11.5915|27.5308
FCA|Glacier Park International Airport|Kalispell|US|United States|48.3105|-114.2560
FCN|Sea-Airport Cuxhaven/Nordholz / Nordholz Naval Airbase|Wurster Nordseeküste|DE|Germany|53.7677|8.6592
FCO|Rome–Fiumicino Leonardo da Vinci International Airport|Rome|IT|Italy|41.8045|12.2520
FDF|Martinique Aimé Césaire International Airport|Fort-de-France|MQ|Martinique|14.5910|-61.0032
FDH|Bodensee Airport Friedrichshafen|Friedrichshafen|DE|Germany|47.6713|9.5115
FDU|Bandundu Airport|Bandundu|CD|Democratic Republic of the Congo|-3.3113|17.3817
FEG|Fergana International Airport|Fergana|UZ|Uzbekistan|40.3588|71.7450
FEN|Fernando de Noronha Airport|Fernando de Noronha|BR|Brazil|-3.8545|-32.4230
FEZ|Fes Saïss International Airport|Saïss|MA|Morocco|33.9273|-4.9780
FGU|Fangatau Airport|Fangatau|PF|French Polynesia|-15.8200|-140.8881
FIH|Ndjili International Airport|Kinshasa|CD|Democratic Republic of the Congo|-4.3857|15.4446
FIZ|Fitzroy Crossing Airport|Fitzroy Crossing Airport|AU|Australia|-18.1836|125.5598
FJR|Fujairah International Airport|Fujairah|AE|United Arab Emirates|25.1084|56.3281
FKB|Karlsruhe Baden-Baden Airport|Rheinmünster|DE|Germany|48.7794|8.0805
FKI|Bangoka International Airport|Kisangani|CD|Democratic Republic of the Congo|0.4816|25.3380
FKQ|Fakfak Airport|Fakfak|ID|Indonesia|-2.9205|132.2670
FKS|Fukushima Airport|Sukagawa|JP|Japan|37.2274|140.4310
FLA|Gustavo Artunduaga Paredes Airport|Florencia|CO|Colombia|1.5892|-75.5644
FLG|Flagstaff Pulliam Airport|Flagstaff|US|United States|35.1398|-111.6698
FLL|Fort Lauderdale Hollywood International Airport|Fort Lauderdale|US|United States|26.0726|-80.1527
FLN|Hercílio Luz International Airport|Florianópolis|BR|Brazil|-27.6703|-48.5525
FLO|Florence Regional Airport|Florence|US|United States|34.1854|-79.7239
FLR|Florence Airport, Peretola|Firenze (FI)|IT|Italy|43.8086|11.2028
FLW|Flores Airport|Santa Cruz das Flores|PT|Portugal|39.4553|-31.1314
FLZ|Dr. Ferdinand Lumban Tobing Airport|Sibolga (Pinangsori)|ID|Indonesia|1.5571|98.8871
FMA|Formosa National Airport|Formosa|AR|Argentina|-26.2127|-58.2281
FMI|Kalemie Airport|Kalemie|CD|Democratic Republic of the Congo|-5.8756|29.2500
FMM|Memmingen Allgau Airport|Memmingen|DE|Germany|47.9881|10.2382
FMO|Münster Osnabrück Airport|Greven|DE|Germany|52.1338|7.6885
FNA|Lungi International Airport|Freetown (Lungi-Town)|SL|Sierra Leone|8.6164|-13.1955
FNC|Cristiano Ronaldo International Airport|Funchal|PT|Portugal|32.6978|-16.7746
FNI|Nîmes-Arles-Camargue Airport|Nîmes/Garons|FR|France|43.7574|4.4164
FNJ|Pyongyang Sunan International Airport|Pyongyang|KP|North Korea|39.2241|125.6700
FNT|Bishop International Airport|Flint|US|United States|42.9693|-83.7434
FOC|Fuzhou Changle International Airport|Fuzhou (Changle)|CN|China|25.9293|119.6725
FOD|Fort Dodge Regional Airport|Fort Dodge|US|United States|42.5526|-94.1912
FOG|Foggia Gino Lisa Airport|Foggia (FG)|IT|Italy|41.4336|15.5346
FON|La Fortuna Arenal Airport|La Fortuna|CR|Costa Rica|10.4693|-84.5791
FOR|Pinto Martins International Airport|Fortaleza|BR|Brazil|-3.7762|-38.5332
FPO|Grand Bahama International Airport|Freeport|BS|Bahamas|26.5580|-78.6956
FRA|Frankfurt Main Airport|Frankfurt|DE|Germany|50.0267|8.5584
FRD|Friday Harbor Airport|Friday Harbor|US|United States|48.5237|-123.0246
FRL|Forlì-Luigi Ridolfi International Airport|Forlì (FC)|IT|Italy|44.1948|12.0701
FRO|Florø Airport|Florø|NO|Norway|61.5836|5.0247
FRS|Mundo Maya International Airport|San Benito|GT|Guatemala|16.9137|-89.8661
FRW|Phillip Gaonwe Matante International Airport|Francistown|BW|Botswana|-21.1592|27.4688
FSC|Figari Sud-Corse Airport|Figari|FR|France|41.5018|9.0971
FSD|Sioux Falls Regional Airport|Sioux Falls|US|United States|43.5855|-96.7412
FSM|Fort Smith Regional Airport|Fort Smith|US|United States|35.3366|-94.3674
FSP|Saint-Pierre Pointe-Blanche Airport|Saint-Pierre|PM|Saint Pierre and Miquelon|46.7627|-56.1750
FSZ|Mount Fuji Shizuoka Airport|Makinohara / Shimada|JP|Japan|34.7950|138.1910
FTE|El Calafate - Commander Armando Tola International Airport|El Calafate|AR|Argentina|-50.2803|-72.0534
FTU|Tôlanaro Airport|Tôlanaro|MG|Madagascar|-25.0381|46.9561
FTW|Fort Worth Meacham International Airport|Fort Worth|US|United States|32.8199|-97.3608
FUE|Fuerteventura Airport|El Matorral|ES|Spain|28.4527|-13.8638
FUG|Fuyang Xiguan Airport|Yingzhou, Fuyang|CN|China|32.8822|115.7344
FUJ|Fukue Airport|Goto|JP|Japan|32.6663|128.8330
FUK|Fukuoka Airport|Fukuoka|JP|Japan|33.5859|130.4510
FUN|Funafuti International Airport|Funafuti|TV|Tuvalu|-8.5239|179.1970
FUO|Foshan Shadi Airport|Foshan (Nanhai)|CN|China|23.0825|113.0708
FWA|Fort Wayne International Airport|Fort Wayne|US|United States|40.9789|-85.1945
FYJ|Fuyuan Dongji Airport|Fuyuan|CN|China|48.1972|134.3630
FYN|Fuyun Koktokay Airport|Fuyun|CN|China|46.8042|89.5120
FYU|Fort Yukon Airport|Fort Yukon|US|United States|66.5717|-145.2500
GAJ|Yamagata Airport|Higashine|JP|Japan|38.4119|140.3710
GAL|Edward G. Pitka Sr Airport|Galena|US|United States|64.7362|-156.9370
GAM|Gambell Airport|Gambell|US|United States|63.7677|-171.7333
GAN|Gan International Airport|Gan|MV|Maldives|-0.6930|73.1526
GAQ|Gao International Airport|Gao|ML|Mali|16.2485|-0.0054
GAU|Lokpriya Gopinath Bordoloi International Airport|Guwahati|IN|India|26.1067|91.5852
GAY|Gaya Airport|Gaya|IN|India|24.7443|84.9512
GBB|Gabala International Airport|Gabala|AZ|Azerbaijan|40.8086|47.7254
GBE|Sir Seretse Khama International Airport|Gaborone|BW|Botswana|-24.5552|25.9182
GBJ|Marie-Galante Airport|Grand-Bourg|GP|Guadeloupe|15.8689|-61.2701
GCC|Northeast Wyoming Regional Airport|Gillette|US|United States|44.3489|-105.5390
GCH|Gachsaran Airport|Gachsaran|IR|Iran|30.3339|50.8338
GCI|Guernsey Airport|Saint Peter Port|GG|Guernsey|49.4350|-2.6020
GCK|Garden City Regional Airport|Garden City|US|United States|37.9275|-100.7240
GCM|Owen Roberts International Airport|George Town|KY|Cayman Islands|19.2928|-81.3577
GCN|Grand Canyon National Park Airport|Grand Canyon - Tusayan|US|United States|35.9524|-112.1470
GDB|Gondia Airport|Gondia|IN|India|21.5268|80.2903
GDE|Gode Airport|Gode|ET|Ethiopia|5.9351|43.5786
GDL|Guadalajara International Airport|Guadalajara|MX|Mexico|20.5233|-103.3101
GDN|Gdańsk Lech Wałęsa Airport|Gdańsk|PL|Poland|54.3776|18.4662
GDQ|Gondar Airport|Azezo|ET|Ethiopia|12.5199|37.4340
GDT|JAGS McCartney International Airport|Cockburn Town|TC|Turks and Caicos Islands|21.4445|-71.1423
GDV|Dawson Community Airport|Glendive|US|United States|47.1377|-104.8069
GDX|Sokol Airport|Magadan|RU|Russia|59.9110|150.7200
GDZ|Gelendzhik Airport|Gelendzhik|RU|Russia|44.5821|38.0125
GEA|Nouméa Magenta Airport|Nouméa|NC|New Caledonia|-22.2577|166.4728
GEG|Spokane International Airport|Spokane|US|United States|47.6199|-117.5340
GEL|Santo Ângelo Airport|Santo Ângelo|BR|Brazil|-28.2825|-54.1696
GEM|President Obiang Nguema International Airport|Mengomeyén|GQ|Equatorial Guinea|1.6764|11.0249
GEO|Cheddi Jagan International Airport|Georgetown|GY|Guyana|6.4985|-58.2541
GER|Rafael Cabrera Airport|Nueva Gerona|CU|Cuba|21.8347|-82.7838
GES|General Santos International Airport|General Santos|PH|Philippines|6.0572|125.0962
GET|Geraldton Airport|Moonyoonooka|AU|Australia|-28.7961|114.7070
GEV|Gällivare Airport|Gällivare|SE|Sweden|67.1324|20.8146
GFF|Griffith Airport|Griffith|AU|Australia|-34.2508|146.0670
GFK|Grand Forks International Airport|Grand Forks|US|United States|47.9493|-97.1761
GGG|East Texas Regional Airport|Longview|US|United States|32.3840|-94.7115
GGT|Exuma International Airport|Moss Town|BS|Bahamas|23.5626|-75.8780
GGW|Glasgow Valley County Airport Wokal Field|Glasgow|US|United States|48.2125|-106.6150
GHA|Noumérat - Moufdi Zakaria Airport|El Atteuf|DZ|Algeria|32.3841|3.7941
GHB|Governor's Harbour Airport|Governor's Harbour|BS|Bahamas|25.2847|-76.3310
GHV|Brașov-Ghimbav International Airport|Brașov (Ghimbav)|RO|Romania|45.7056|25.5229
GIB|Gibraltar Airport|Gibraltar|GI|Gibraltar|36.1517|-5.3498
GID|Gitega Airport|Gitega|BI|Burundi|-3.4172|29.9113
GIG|Rio de Janeiro Galeão – Tom Jobim International Airport|Rio De Janeiro|BR|Brazil|-22.8100|-43.2506
GIL|Gilgit Airport|Gilgit|PK|Pakistan|35.9188|74.3336
GIS|Gisborne Airport|Gisborne|NZ|New Zealand|-38.6633|177.9780
GIZ|Jizan Regional Airport / King Abdullah bin Abdulaziz Airport|Jizan|SA|Saudi Arabia|16.9011|42.5858
GJA|La Laguna Airport|Guanaja|HN|Honduras|16.4454|-85.9066
GJL|Jijel Ferhat Abbas Airport|Tahir|DZ|Algeria|36.7941|5.8737
GJT|Grand Junction Regional Airport|Grand Junction|US|United States|39.1267|-108.5294
GKA|Goroka Airport|Goronka|PG|Papua New Guinea|-6.0817|145.3920
GKN|Gulkana Airport|Gulkana|US|United States|62.1559|-145.4547
GLA|Glasgow Airport|Glasgow|GB|United Kingdom|55.8719|-4.4331
GLF|Golfito Airport|Golfito|CR|Costa Rica|8.6540|-83.1822
GLH|Mid Delta Regional Airport|Greenville|US|United States|33.4829|-90.9856
GLT|Gladstone Airport|Gladstone|AU|Australia|-23.8698|151.2254
GMA|Gemena Airport|Gemena|CD|Democratic Republic of the Congo|3.2354|19.7713
GMB|Gambela Airport|Gambela|ET|Ethiopia|8.1288|34.5631
GME|Gomel Airport|Gomel|BY|Belarus|52.5270|31.0167
GMO|Gombe Lawanti International Airport|Gombe|NG|Nigeria|10.2989|10.9000
GMP|Seoul Gimpo International Airport|Seoul|KR|South Korea|37.5583|126.7910
GMQ|Golog Maqên Airport|Golog (Maqên)|CN|China|34.4181|100.3011
GMR|Totegegie Airport|Totegegie Airport|PF|French Polynesia|-23.0799|-134.8900
GNB|Grenoble Alpes Isère Airport|Grenoble|FR|France|45.3629|5.3294
GND|Maurice Bishop International Airport|Saint George's|GD|Grenada|12.0040|-61.7853
GNJ|Ganja International Airport|Ganja|AZ|Azerbaijan|40.7387|46.3204
GNS|Binaka Airport|Gunungsitoli|ID|Indonesia|1.1663|97.7052
GNV|Gainesville Regional Airport|Gainesville|US|United States|29.6901|-82.2718
GNY|Şanlıurfa GAP Airport|Şanlıurfa|TR|Turkey|37.4457|38.8956
GOA|Genoa Cristoforo Colombo Airport|Genova (GE)|IT|Italy|44.4120|8.8407
GOH|Nuuk International Airport|Nuuk|GL|Greenland|64.1911|-51.6791
GOI|Goa Dabolim International Airport|Vasco da Gama|IN|India|15.3801|73.8333
GOJ|Nizhny Novgorod / Strigino International Airport|Nizhny Novgorod|RU|Russia|56.2274|43.7852
GOM|Goma International Airport|Goma|CD|Democratic Republic of the Congo|-1.6668|29.2380
GOP|Gorakhpur Airport|Gorakhpur|IN|India|26.7397|83.4497
GOQ|Golmud Airport|Golmud|CN|China|36.4006|94.7861
GOT|Göteborg Landvetter Airport|Göteborg|SE|Sweden|57.6628|12.2798
GOU|Garoua International Airport|Garoua|CM|Cameroon|9.3348|13.3721
GOV|Gove Airport|Nhulunbuy|AU|Australia|-12.2694|136.8180
GOX|Manohar International Airport|Mopa|IN|India|15.7443|73.8606
GPA|Patras Araxos Agamemnon Airport|Patras|GR|Greece|38.1511|21.4256
GPI|Guapi Airport|Guapi|CO|Colombia|2.5701|-77.8980
GPS|Seymour Galapagos Ecological Airport|Isla Baltra|EC|Ecuador|-0.4538|-90.2659
GPT|Gulfport Biloxi International Airport|Gulfport|US|United States|30.4056|-89.0698
GRB|Austin Straubel International Airport|Green Bay|US|United States|44.4835|-88.1308
GRI|Central Nebraska Regional Airport|Grand Island|US|United States|40.9675|-98.3096
GRJ|George Airport|George|ZA|South Africa|-34.0056|22.3789
GRK|Killeen Regional Airport / Robert Gray Army Airfield|Fort Cavazos|US|United States|31.0672|-97.8289
GRO|Girona-Costa Brava Airport|Girona|ES|Spain|41.9046|2.7618
GRQ|Groningen Airport Eelde|Groningen|NL|Netherlands|53.1191|6.5777
GRR|Gerald R. Ford International Airport|Grand Rapids|US|United States|42.8808|-85.5228
GRU|São Paulo/Guarulhos–Governor André Franco Montoro International Airport|São Paulo|BR|Brazil|-23.4313|-46.4700
GRV|Akhmat Kadyrov Grozny International Airport|Grozny|RU|Russia|43.3881|45.6998
GRW|Graciosa Airport|Santa Cruz da Graciosa|PT|Portugal|39.0922|-28.0298
GRX|F.G.L. Airport Granada-Jaén Airport|Granada|ES|Spain|37.1887|-3.7774
GRY|Grímsey Airport|Grímsey/Sandvík|IS|Iceland|66.5458|-18.0173
GRZ|Graz Airport|Feldkirchen bei Graz|AT|Austria|46.9911|15.4396
GSM|Qeshm International Airport|Qeshm(Dayrestan)|IR|Iran|26.7546|55.9024
GSO|Piedmont Triad International Airport|Greensboro|US|United States|36.0994|-79.9373
GSP|Greenville-Spartanburg International Airport|Greenville/Greer/Spartanburg|US|United States|34.8957|-82.2189
GST|Gustavus Airport|Gustavus|US|United States|58.4253|-135.7070
GSV|Gagarin International Airport|Saratov|RU|Russia|51.7128|46.1711
GTE|Groote Eylandt Airport|Groote Eylandt|AU|Australia|-13.9724|136.4586
GTF|Great Falls International Airport|Great Falls|US|United States|47.4820|-111.3710
GTR|Golden Triangle Regional Airport|Columbus/W Point/Starkville|US|United States|33.4503|-88.5914
GUA|La Aurora International Airport|Guatemala City|GT|Guatemala|14.5829|-90.5275
GUC|Gunnison Crested Butte Regional Airport|Gunnison|US|United States|38.5347|-106.9346
GUM|Antonio B. Won Pat International Airport|Hagåtña|GU|Guam|13.4850|144.7973
GUP|Gallup Municipal Airport|Gallup|US|United States|35.5117|-108.7882
GUR|Gurney Airport|Gurney|PG|Papua New Guinea|-10.3115|150.3340
GUW|Atyrau International Airport|Atyrau|KZ|Kazakhstan|47.1213|51.8203
GVA|Geneva International Airport|Geneva|CH|Switzerland|46.2381|6.1090
GVR|Coronel Altino Machado Airport|Governador Valadares|BR|Brazil|-18.8959|-41.9829
GWD|New Gwadar International Airport|Gurandani|PK|Pakistan|25.2967|62.4988
GWL|Gwalior Airport|Gwalior|IN|India|26.2933|78.2278
GWT|Westerland Sylt Airport|Sylt|DE|Germany|54.9132|8.3405
GXF|Seiyun Hadhramaut International Airport|Seiyun|YE|Yemen|15.9659|48.7881
GXG|Negage Airport|Negage|AO|Angola|-7.7545|15.2877
GXH|Gannan Xiahe Airport|Gannan (Xiahe)|CN|China|34.8190|102.6223
GYA|Guayaramerín Airport|Guayaramerín|BO|Bolivia|-10.8886|-65.3810
GYD|Heydar Aliyev International Airport|Baku|AZ|Azerbaijan|40.4728|50.0509
GYE|José Joaquín de Olmedo International Airport|Guayaquil|EC|Ecuador|-2.1574|-79.8836
GYM|General José María Yáñez International Airport|Guaymas|MX|Mexico|27.9690|-110.9250
GYN|Santa Genoveva International Airport|Goiânia|BR|Brazil|-16.6320|-49.2207
GYS|Guangyuan Panlong Airport|Guangyuan (Lizhou)|CN|China|32.3903|105.6946
GYU|Guyuan Liupanshan Airport|Guyuan (Yuanzhou)|CN|China|36.0789|106.2169
GYY|Gary/Chicago International Airport|Gary|US|United States|41.6171|-87.4132
GZP|Gazipaşa-Alanya Airport|Gazipaşa|TR|Turkey|36.2988|32.2970
GZT|Gaziantep Oğuzeli International Airport|Gaziantep|TR|Turkey|36.9472|37.4787
HAC|Hachijojima Airport|Hachijojima|JP|Japan|33.1148|139.7856
HAD|Halmstad Airport|Halmstad|SE|Sweden|56.6911|12.8202
HAH|Prince Said Ibrahim International Airport|Moroni|KM|Comoros|-11.5337|43.2719
HAJ|Hannover Airport|Hannover|DE|Germany|52.4611|9.6851
HAK|Haikou Meilan International Airport|Haikou (Meilan)|CN|China|19.9349|110.4590
HAM|Hamburg Helmut Schmidt Airport|Hamburg|DE|Germany|53.6304|9.9882
HAN|Noi Bai International Airport|Hanoi|VN|Vietnam|21.2212|105.8070
HAQ|Hanimaadhoo International Airport|Haa Dhaalu Atoll|MV|Maldives|6.7432|73.1671
HAS|Hail International Airport|Hail|SA|Saudi Arabia|27.4379|41.6863
HAU|Haugesund Airport, Karmøy|Karmøy|NO|Norway|59.3453|5.2084
HAV|José Martí International Airport|Havana|CU|Cuba|22.9892|-82.4091
HBA|Hobart International Airport|Hobart (Cambridge)|AU|Australia|-42.8370|147.5130
HBE|Alexandria International Airport|Alexandria|EG|Egypt|30.9325|29.6964
HBX|Hubballi Airport|Hubballi|IN|India|15.3611|75.0821
HCJ|Hechi Jinchengjiang Airport|Hechi (Jinchengjiang)|CN|China|24.8043|107.7108
HCR|Holy Cross Airport|Holy Cross|US|United States|62.1883|-159.7750
HCZ|Chenzhou Beihu Airport|Chenzhou|CN|China|25.7534|112.8454
HDF|Heringsdorf Airport|Zirchow|DE|Germany|53.8787|14.1523
HDG|Handan Airport|Handan|CN|China|36.5248|114.4241
HDM|Hamadan Airport|Hamadan|IR|Iran|34.8664|48.5607
HDN|Yampa Valley Airport|Hayden|US|United States|40.4812|-107.2180
HDS|Eastgate Airport / Air Force Base Hoedspruit|Hoedspruit|ZA|South Africa|-24.3619|31.0529
HDY|Hat Yai International Airport|Hat Yai|TH|Thailand|6.9332|100.3930
HEA|Herat - Khwaja Abdullah Ansari International Airport|Guzara|AF|Afghanistan|34.2100|62.2283
HEH|Heho Airport|Heho|MM|Myanmar|20.7471|96.7920
HEK|Heihe Aihui Airport|Heihe|CN|China|50.1716|127.3089
HEL|Helsinki Vantaa Airport|Helsinki|FI|Finland|60.3184|24.9633
HER|Heraklion International Nikos Kazantzakis Airport|Heraklion|GR|Greece|35.3397|25.1803
HET|Hohhot Shengle International Airport|Hohhot|CN|China|40.4797|111.5731
HFA|Uri Michaeli Haifa International Airport|Haifa|IL|Israel|32.8102|35.0437
HFE|Hefei Xinqiao International Airport|Hefei|CN|China|31.9878|116.9769
HFN|Hornafjörður Airport|Höfn|IS|Iceland|64.2956|-15.2272
HFT|Hammerfest Airport|Hammerfest|NO|Norway|70.6797|23.6686
HGA|Egal International Airport|Hargeisa|SO|Somalia|9.5141|44.0835
HGH|Hangzhou Xiaoshan International Airport|Hangzhou|CN|China|30.2361|120.4289
HGI|Itanagar Donyi Polo Hollongi Airport|Hollongi|IN|India|26.9668|93.6388
HGN|Mae Hong Son Airport|Mae Hong Son|TH|Thailand|19.3013|97.9758
HGO|Korhogo Airport|Korhogo|CI|Côte d'Ivoire|9.3872|-5.5567
HGR|Hagerstown Regional Richard A Henson Field|Hagerstown|US|United States|39.7088|-77.7280
HGU|Mount Hagen Kagamuga Airport|Mount Hagen|PG|Papua New Guinea|-5.8282|144.2994
HHH|Hilton Head Airport|Hilton Head Island|US|United States|32.2244|-80.6975
HHN|Frankfurt-Hahn Airport|Frankfurt am Main (Lautzenhausen)|DE|Germany|49.9464|7.2617
HHQ|Hua Hin Airport|Hua Hin|TH|Thailand|12.6362|99.9515
HHR|Jack Northrop Field Hawthorne Municipal Airport|Hawthorne|US|United States|33.9228|-118.3350
HIA|Huai'an Lianshui Airport|Huai'an|CN|China|33.7927|119.1267
HIB|Range Regional Airport|Hibbing|US|United States|47.3848|-92.8369
HID|Horn Island Airport|Horn|AU|Australia|-10.5856|142.2928
HII|Lake Havasu City Airport|Lake Havasu City|US|United States|34.5705|-114.3577
HIJ|Hiroshima Airport|Hiroshima|JP|Japan|34.4361|132.9190
HIN|Sacheon Airport / Sacheon Air Base|Sacheon|KR|South Korea|35.0886|128.0717
HIR|Honiara International Airport|Honiara|SB|Solomon Islands|-9.4280|160.0550
HJJ|Huaihua Zhijiang Airport|Huaihua|CN|China|27.4431|109.7047
HJR|Khajuraho Airport|Khajuraho|IN|India|24.8172|79.9186
HKD|Hakodate Airport|Hakodate|JP|Japan|41.7700|140.8220
HKG|Hong Kong International Airport|Hong Kong|HK|Hong Kong|22.3118|113.9149
HKK|Hokitika Airfield|Hokitika Airfield|NZ|New Zealand|-42.7136|170.9850
HKN|Hoskins Airport|Kimbe|PG|Papua New Guinea|-5.4638|150.4073
HKT|Phuket International Airport|Phuket|TH|Thailand|8.1133|98.3174
HLA|Lanseria International Airport|Johannesburg|ZA|South Africa|-25.9390|27.9266
HLD|Hulunbuir Hailar Airport|Hailar|CN|China|49.2086|119.8223
HLE|Saint Helena International Airport|Jamestown|SH|Saint Helena, Ascension and Tristan da Cunha|-15.9589|-5.6461
HLN|Helena Regional Airport|Helena|US|United States|46.6068|-111.9830
HLP|Halim Perdanakusuma International Airport|Jakarta|ID|Indonesia|-6.2670|106.8903
HLZ|Hamilton International Airport|Hamilton|NZ|New Zealand|-37.8670|175.3320
HMA|Khanty Mansiysk Airport|Khanty-Mansiysk|RU|Russia|61.0285|69.0861
HMB|Suhaj International Airport|Suhaj|EG|Egypt|26.3425|31.7430
HME|Hassi Messaoud-Oued Irara Krim Belkacem Airport|Hassi Messaoud|DZ|Algeria|31.6730|6.1404
HMI|Hami Airport|Hami|CN|China|42.8414|93.6692
HMO|General Ignacio L. Pesqueira International Airport|Hermosillo|MX|Mexico|29.0928|-111.0530
HNA|Iwate Hanamaki Airport|Hanamaki|JP|Japan|39.4286|141.1350
HND|Tokyo Haneda International Airport|Tokyo|JP|Japan|35.5497|139.7870
HNL|Daniel K. Inouye International Airport|Honolulu|US|United States|21.3184|-157.9257
HNM|Hana Airport|Hana|US|United States|20.7956|-156.0140
HNS|Haines Airport|Haines|US|United States|59.2439|-135.5239
HNY|Hengyang Nanyue Airport|Hengyang|CN|China|26.7221|112.6180
HOB|Lea County Regional Airport|Hobbs|US|United States|32.6875|-103.2170
HOF|Al-Ahsa International Airport|Hofuf|SA|Saudi Arabia|25.2853|49.4852
HOG|Frank Pais International Airport|Holguin|CU|Cuba|20.7851|-76.3155
HOI|Hao Airport|Otepa|PF|French Polynesia|-18.0748|-140.9460
HOM|Homer Airport|Homer|US|United States|59.6445|-151.4792
HOR|Horta Airport|Horta|PT|Portugal|38.5199|-28.7159
HOT|Memorial Field Airport|Hot Springs|US|United States|34.4788|-93.0963
HOU|William P. Hobby Airport|Houston|US|United States|29.6453|-95.2768
HOV|Ørsta-Volda Airport, Hovden|Ørsta|NO|Norway|62.1800|6.0741
HPA|Lifuka Island Airport|Lifuka|TO|Tonga|-19.7770|-174.3410
HPG|Shennongjia Hongping Airport|Shennongjia (Hongping)|CN|China|31.6260|110.3400
HPH|Cat Bi International Airport|Haiphong (Hai An)|VN|Vietnam|20.8174|106.7243
HPN|Westchester County Airport|White Plains|US|United States|41.0670|-73.7076
HQL|Tashikuergan Hongqilafu Airport|Tashikuergan|CN|China|37.6613|75.2889
HRB|Harbin Taiping International Airport|Harbin|CN|China|45.6234|126.2500
HRE|Robert Gabriel Mugabe International Airport|Harare|ZW|Zimbabwe|-17.9318|31.0928
HRG|Hurghada International Airport|Hurghada|EG|Egypt|27.1768|33.7967
HRI|Mattala Rajapaksa International Airport|Mattala|LK|Sri Lanka|6.2839|81.1242
HRL|Valley International Airport|Harlingen|US|United States|26.2285|-97.6544
HRO|Boone County Airport|Harrison|US|United States|36.2615|-93.1547
HSA|Hazrat Sultan International Airport|Turkıstan|KZ|Kazakhstan|43.3111|68.5504
HSC|Shaoguan Danxia Airport|Shaoguan|CN|China|24.9786|113.4210
HSG|Kyushu Saga International Airport|Saga|JP|Japan|33.1497|130.3020
HSL|Huslia Airport|Huslia|US|United States|65.6979|-156.3510
HSN|Zhoushan Putuoshan International Airport|Zhoushan|CN|China|29.9339|122.3623
HSR|Rajkot International Airport|Rajkot|IN|India|22.3788|71.0394
HSS|Maharaja Agrasen International Airport|Hisar|IN|India|29.1861|75.7414
HSV|Huntsville International Airport|Huntsville|US|United States|34.6362|-86.7744
HTA|Chita-Kadala International Airport|Chita|RU|Russia|52.0262|113.3051
HTG|Khatanga Airport|Khatanga|RU|Russia|71.9781|102.4910
HTI|Hamilton Island Airport|Hamilton Island|AU|Australia|-20.3581|148.9520
HTN|Hotan Airport|Hotan|CN|China|37.0385|79.8649
HTS|Tri-State Airport / Milton J. Ferguson Field|Huntington|US|United States|38.3667|-82.5580
HTT|Huatugou Airport|Mengnai|CN|China|38.2016|90.8378
HTY|Hatay Airport|Antakya|TR|Turkey|36.3608|36.2856
HUH|Huahine-Fare Airport|Fare|PF|French Polynesia|-16.6871|-151.0216
HUI|Phu Bai International Airport|Huế|VN|Vietnam|16.4006|107.7041
HUN|Hualien Chiashan Airport|Hualien City|TW|Taiwan|24.0232|121.6180
HUO|Holingol Huolinhe Airport|Holingol|CN|China|45.4872|119.4072
HUU|Alferez Fap David Figueroa Fernandini Airport|Huánuco|PE|Peru|-9.8788|-76.2048
HUX|Bahías de Huatulco International Airport|Huatulco|MX|Mexico|15.7754|-96.2605
HUY|Humberside Airport|Grimsby, Lincolnshire|GB|United Kingdom|53.5762|-0.3495
HUZ|Huizhou Pingtan Airport|Huizhou (Pingtan)|CN|China|23.0500|114.6000
HVB|Hervey Bay Airport|Hervey Bay|AU|Australia|-25.3201|152.8807
HVD|Khovd Airport|Khovd|MN|Mongolia|47.9541|91.6282
HVG|Honningsvåg Airport, Valan|Honningsvåg|NO|Norway|71.0097|25.9836
HVN|Tweed New Haven Airport|New Haven|US|United States|41.2629|-72.8877
HVR|Havre City County Airport|Havre|US|United States|48.5414|-109.7629
HWR|Halwara International Airport|Halwara|IN|India|30.7485|75.6298
HXD|Haixi Delingha Airport|Delingha|CN|China|37.1253|97.2687
HYA|Cape Cod Gateway Airport|Hyannis|US|United States|41.6693|-70.2804
HYD|Rajiv Gandhi International Airport|Hyderabad|IN|India|17.2313|78.4299
HYN|Taizhou Luqiao Airport|Taizhou (Luqiao)|CN|China|28.5622|121.4290
HYS|Hays Regional Airport|Hays|US|United States|38.8445|-99.2731
HZA|Heze Mudan Airport|Heze (Dingtao)|CN|China|35.2130|115.7367
HZG|Hanzhong Chenggu Airport|Hanzhong (Chenggu)|CN|China|33.1335|107.2038
HZH|Liping Airport|Liping|CN|China|26.3222|109.1499
IAA|Igarka Airport|Igarka|RU|Russia|67.4372|86.6219
IAD|Washington Dulles International Airport|Washington|US|United States|38.9445|-77.4558
IAG|Niagara Falls International Airport|Niagara Falls|US|United States|43.1073|-78.9462
IAH|George Bush Intercontinental Airport|Houston|US|United States|29.9844|-95.3414
IAM|Zarzaitine - In Aménas Airport|In Aménas|DZ|Algeria|28.0515|9.6429
IAN|Bob Baker Memorial Airport|Kiana|US|United States|66.9761|-160.4390
IAR|Golden Ring Yaroslavl International Airport|Tunoshna|RU|Russia|57.5607|40.1574
IAS|Iaşi International Airport|Iaşi|RO|Romania|47.1796|27.6214
IBA|Ibadan Airport|Ibadan|NG|Nigeria|7.3625|3.9783
IBE|Perales Airport|Ibagué|CO|Colombia|4.4216|-75.1333
IBR|Ibaraki Airport|Omitama|JP|Japan|36.1815|140.4144
IBZ|Ibiza Airport|Ibiza (Eivissa)|ES|Spain|38.8729|1.3731
ICN|Incheon International Airport|Seoul|KR|South Korea|37.4691|126.4510
ICT|Wichita Dwight D. Eisenhower National Airport|Wichita|US|United States|37.6503|-97.4286
IDA|Idaho Falls Regional Airport|Idaho Falls|US|United States|43.5146|-112.0710
IDR|Devi Ahilya Bai Holkar International Airport|Indore|IN|India|22.7214|75.8005
IEG|Zielona Góra-Babimost Airport|Nowe Kramsko|PL|Poland|52.1385|15.7986
IFJ|Ísafjörður Airport|Ísafjörður|IS|Iceland|66.0581|-23.1353
IFN|Isfahan Shahid Beheshti International Airport|Isfahan|IR|Iran|32.7551|51.8839
IGA|Inagua Airport|Matthew Town|BS|Bahamas|20.9750|-73.6669
IGD|Iğdır Airport|Iğdır|TR|Turkey|39.9766|43.8766
IGR|Cataratas Del Iguazú International Airport|Puerto Iguazu|AR|Argentina|-25.7373|-54.4734
IGT|Magas Airport|Sunzha|RU|Russia|43.3233|45.0126
IGU|Cataratas International Airport|Foz do Iguaçu|BR|Brazil|-25.5942|-54.4894
IJK|Izhevsk Airport|Izhevsk|RU|Russia|56.8345|53.4622
        """.trimIndent(),
        """
IKA|Imam Khomeini International Airport|Tehran|IR|Iran|35.4161|51.1522
IKG|Karakol International Airport|Karakol|KG|Kyrgyzstan|42.5081|78.4078
IKI|Iki Airport|Iki|JP|Japan|33.7490|129.7850
IKS|Tiksi Airport|Tiksi|RU|Russia|71.6977|128.9030
IKT|Irkutsk International Airport|Irkutsk|RU|Russia|52.2667|104.3956
IKU|Issyk-Kul International Airport|Tamchy|KG|Kyrgyzstan|42.5856|76.7012
ILD|Lleida-Alguaire Airport|Lleida|ES|Spain|41.7282|0.5350
ILG|Wilmington Airport|Wilmington|US|United States|39.6787|-75.6065
ILI|Iliamna Airport|Iliamna|US|United States|59.7544|-154.9110
ILM|Wilmington International Airport|Wilmington|US|United States|34.2723|-77.9051
ILO|Iloilo International Airport|Cabatuan|PH|Philippines|10.8330|122.4934
ILP|Île des Pins Airport|Île des Pins|NC|New Caledonia|-22.5889|167.4560
ILQ|General Jorge Fernandez Maldon Airport|Ilo|PE|Peru|-17.6950|-71.3440
ILR|General Tunde Idiagbon International Airport|Ilorin/Ogbomosho|NG|Nigeria|8.4402|4.4939
ILS|Ilopango International Airport|San Salvador|SV|El Salvador|13.6995|-89.1199
ILY|Islay Airport|Isle of Islay, Argyll and Bute|GB|United Kingdom|55.6827|-6.2575
IMF|Bir Tikendrajit International Airport|Imphal|IN|India|24.7600|93.8967
IMP|Prefeito Renato Moreira Airport|Imperatriz|BR|Brazil|-5.5313|-47.4600
IMT|Ford Airport|Kingsford|US|United States|45.8191|-88.1146
INC|Yinchuan Hedong International Airport|Yinchuan|CN|China|38.3228|106.3932
IND|Indianapolis International Airport|Indianapolis|US|United States|39.7173|-86.2944
INH|Inhambane Airport|Inhambane|MZ|Mozambique|-23.8764|35.4085
INI|Niš Constantine the Great Airport|Niš|RS|Serbia|43.3365|21.8562
INL|Falls International Airport|International Falls|US|United States|48.5662|-93.4031
INN|Innsbruck Airport|Innsbruck|AT|Austria|47.2603|11.3439
INU|Nauru International Airport|Yaren|NR|Nauru|-0.5479|166.9195
INV|Inverness Airport|Inverness, Highland|GB|United Kingdom|57.5425|-4.0475
INZ|In Salah Airport|In Salah|DZ|Algeria|27.2510|2.5120
IOA|Ioannina King Pyrrhus National Airport|Ioannina|GR|Greece|39.6964|20.8225
IOM|Isle of Man Airport|Castletown, Rushen|IM|Isle of Man|54.0831|-4.6239
IOS|Bahia - Jorge Amado Airport|Ilhéus|BR|Brazil|-14.8159|-39.0335
IPC|Mataveri International Airport|Isla De Pascua|CL|Chile|-27.1654|-109.4210
IPH|Sultan Azlan Shah Airport|Ipoh|MY|Malaysia|4.5673|101.0916
IPI|San Luis Airport|Ipiales|CO|Colombia|0.8619|-77.6718
IPL|Imperial County Airport|Imperial|US|United States|32.8354|-115.5740
IPN|Usiminas Airport|Ipatinga|BR|Brazil|-19.4707|-42.4876
IPT|Williamsport Regional Airport|Williamsport|US|United States|41.2421|-76.9224
IQM|Qiemo Yudu Airport|Qiemo|CN|China|38.2345|85.4655
IQN|Qingyang Xifeng Airport|Qingyang (Xifeng)|CN|China|35.8026|107.5989
IQQ|Diego Aracena International Airport|Iquique|CL|Chile|-20.5363|-70.1814
IQT|Coronel FAP Francisco Secada Vignetta International Airport|Iquitos|PE|Peru|-3.7847|-73.3088
IRG|Lockhart River Airport|Lockhart River|AU|Australia|-12.7869|143.3050
IRJ|Capitan V A Almonacid Airport|La Rioja|AR|Argentina|-29.3816|-66.7958
IRK|Kirksville Regional Airport|Kirksville|US|United States|40.0935|-92.5449
IRP|Matari Airport|Isiro|CD|Democratic Republic of the Congo|2.8276|27.5883
ISA|Mount Isa Airport|Mount Isa|AU|Australia|-20.6664|139.4885
ISB|Islamabad International Airport|Attock|PK|Pakistan|33.5490|72.8257
ISE|Süleyman Demirel International Airport|Isparta|TR|Turkey|37.8554|30.3684
ISG|New Ishigaki Airport|Ishigaki|JP|Japan|24.3964|124.2450
ISK|Nashik International Airport|Nashik|IN|India|20.1191|73.9129
ISL|İstanbul Atatürk Airport|Istanbul(Bakırköy)|TR|Turkey|40.9719|28.8237
ISP|Long Island MacArthur Airport|Islip|US|United States|40.7963|-73.1017
IST|İstanbul Airport|Istanbul|TR|Turkey|41.2749|28.7321
ISU|Jalal Talabani International Airport|Sulaymaniyah|IQ|Iraq|35.5605|45.3151
ITB|Itaituba Airport|Itaituba|BR|Brazil|-4.2421|-56.0007
ITH|Ithaca Tompkins Regional Airport|Ithaca|US|United States|42.4910|-76.4584
ITM|Osaka Itami International Airport|Osaka|JP|Japan|34.7809|135.4408
ITO|Hilo International Airport|Hilo|US|United States|19.7214|-155.0454
IUE|Niue International Airport|Alofi|NU|Niue|-19.0801|-169.9235
IVC|Invercargill Airport|Invercargill|NZ|New Zealand|-46.4124|168.3130
IVL|Ivalo Airport|Ivalo|FI|Finland|68.6073|27.4053
IWA|Ivanovo South Airport|Ivanovo|RU|Russia|56.9394|40.9408
IWJ|Iwami Airport|Masuda|JP|Japan|34.6764|131.7900
IWK|Iwakuni Kintaikyo Airport|Iwakuni|JP|Japan|34.1463|132.2472
IXA|Agartala - Maharaja Bir Bikram Airport|Agartala|IN|India|23.8870|91.2404
IXB|Bagdogra Airport|Siliguri|IN|India|26.6812|88.3286
IXC|Shaheed Bhagat Singh International Airport|Chandigarh|IN|India|30.6735|76.7885
IXD|Prayagraj Airport|Allahabad|IN|India|25.4401|81.7339
IXE|Mangaluru International Airport|Mangaluru|IN|India|12.9547|74.8868
IXG|Belagavi Airport|Belgaum|IN|India|15.8593|74.6183
IXI|Lilabari North Lakhimpur Airport|Lilabari|IN|India|27.2957|94.0973
IXJ|Jammu Airport|Jammu|IN|India|32.6888|74.8382
IXK|Keshod Airport|Keshod|IN|India|21.3171|70.2704
IXL|Leh Kushok Bakula Rimpochee Airport|Leh|IN|India|34.1359|77.5465
IXM|Madurai Airport|Madurai|IN|India|9.8345|78.0934
IXP|Pathankot Airport|Pathankot|IN|India|32.2336|75.6344
IXR|Birsa Munda Airport|Ranchi|IN|India|23.3143|85.3217
IXS|Silchar Airport|Silchar|IN|India|24.9129|92.9787
IXU|Aurangabad Airport|Aurangabad|IN|India|19.8629|75.3963
IXY|Kandla Airport|Kandla|IN|India|23.1127|70.1003
IXZ|Veer Savarkar International Airport / INS Utkrosh|Port Blair|IN|India|11.6402|92.7290
IZA|Presidente Itamar Franco Airport|Juiz de Fora|BR|Brazil|-21.5131|-43.1731
IZO|Izumo Enmusubi Airport|Izumo|JP|Japan|35.4136|132.8900
IZT|General Antonio Cárdenas Rodríguez National Airport / Ixtepec Air Base|Ixtepec|MX|Mexico|16.4460|-95.0937
JAC|Jackson Hole Airport|Jackson|US|United States|43.6073|-110.7380
JAE|Shumba Airport|Jaén|PE|Peru|-5.5925|-78.7740
JAF|Jaffna International Airport|Jaffna|LK|Sri Lanka|9.7923|80.0701
JAI|Jaipur International Airport|Jaipur|IN|India|26.8242|75.8122
JAN|Jackson-Medgar Wiley Evers International Airport|Jackson|US|United States|32.3112|-90.0759
JAU|Francisco Carle Airport|Jauja|PE|Peru|-11.7831|-75.4734
JAV|Ilulissat Airport|Ilulissat|GL|Greenland|69.2456|-51.0522
JAX|Jacksonville International Airport|Jacksonville|US|United States|30.4925|-81.6878
JBQ|La Isabela International Airport|La Isabela|DO|Dominican Republic|18.5725|-69.9856
JBR|Jonesboro Municipal Airport|Jonesboro|US|United States|35.8317|-90.6464
JCL|České Budějovice South Bohemian Airport|České Budějovice|CZ|Czech Republic|48.9482|14.4283
JDF|Francisco de Assis Airport|Juiz de Fora|BR|Brazil|-21.7915|-43.3861
JDH|Jodhpur Airport|Jodhpur|IN|India|26.2511|73.0489
JDZ|Jingdezhen Luojia Airport|Jingdezhen|CN|China|29.3386|117.1760
JED|King Abdulaziz International Airport|Jeddah|SA|Saudi Arabia|21.6802|39.1574
JEE|Jérémie Airport|Carrefour Sanon|HT|Haiti|18.6631|-74.1703
JEG|Aasiaat Airport|Aasiaat|GL|Greenland|68.7218|-52.7847
JER|Jersey Airport|St. Peter|JE|Jersey|49.2079|-2.1955
JFK|John F. Kennedy International Airport|New York|US|United States|40.6394|-73.7793
JGA|Jamnagar Airport|Jamnagar|IN|India|22.4655|70.0126
JGD|Daxing'anling Elunchun Airport|Jiagedaqi|CN|China|50.3714|124.1175
JGN|Jiayuguan International Airport|Jiayuguan|CN|China|39.8591|98.3393
JGS|Jinggangshan Airport|Ji'an|CN|China|26.8569|114.7370
JHB|Senai International Airport|Johor Bahru|MY|Malaysia|1.6413|103.6700
JHG|Xishuangbanna Gasa International Airport|Jinghong (Gasa)|CN|China|21.9746|100.7622
JHM|Kapalua Airport|Lahaina|US|United States|20.9629|-156.6730
JHS|Sisimiut Airport|Sisimiut|GL|Greenland|66.9513|-53.7293
JIB|Djibouti-Ambouli Airport|Djibouti City|DJ|Djibouti|11.5473|43.1595
JIC|Jinchang Jinchuan Airport|Jinchang|CN|China|38.5422|102.3483
JIJ|Gerad Wilwal International Airport|Jijiga|ET|Ethiopia|9.3319|42.9118
JIM|Jimma Airport|Jimma|ET|Ethiopia|7.6661|36.8166
JIQ|Qianjiang Wulingshan Airport|Qianjiang|CN|China|29.5133|108.8311
JJD|Comandante Ariston Pessoa Airport|Cruz|BR|Brazil|-2.9064|-40.3573
JJN|Quanzhou Jinjiang International Airport|Quanzhou|CN|China|24.7959|118.5886
JJU|Qaqortoq Airport|Qaqortoq|GL|Greenland|60.7638|-46.0650
JKG|Jönköping Airport|Jönköping|SE|Sweden|57.7576|14.0687
JKH|Chios Island National Airport|Chios Island|GR|Greece|38.3432|26.1406
JKR|Janakpur Airport|Janakpur|NP|Nepal|26.7088|85.9224
JLN|Joplin Regional Airport|Joplin|US|United States|37.1518|-94.4983
JLR|Jabalpur Airport|Jabalpur|IN|India|23.1778|80.0520
JMJ|Lancang Jingmai Airport|Pu'er (Lancang)|CN|China|22.4177|99.7840
JMK|Mykonos Island National Airport|Mykonos|GR|Greece|37.4351|25.3481
JMS|Jamestown Regional Airport|Jamestown|US|United States|46.9297|-98.6782
JMU|Jiamusi Songjiang International Airport|Jiamusi|CN|China|46.8428|130.4643
JNB|O.R. Tambo International Airport|Johannesburg|ZA|South Africa|-26.1401|28.2468
JNG|Jining Da'an Airport|Jining|CN|China|35.6474|116.7433
JNH|Jiaxing Nanhu Airport|Xiuzhou, Hangzhou|CN|China|30.6981|120.6631
JNU|Juneau International Airport|Juneau|US|United States|58.3549|-134.5744
JNZ|Jinzhou Bay Airport|Jinzhou (Linghai)|CN|China|40.9360|121.2771
JOE|Joensuu Airport|Joensuu|FI|Finland|62.6588|29.6194
JOG|Adisutjipto International Airport|Yogyakarta|ID|Indonesia|-7.7882|110.4320
JOI|Lauro Carneiro de Loyola Airport|Joinville|BR|Brazil|-26.2245|-48.7974
JOL|Jolo Airport|Jolo|PH|Philippines|6.0537|121.0110
JOS|Yakubu Gowon Airport|Jos|NG|Nigeria|9.6398|8.8691
JPA|Presidente Castro Pinto International Airport|João Pessoa|BR|Brazil|-7.1487|-34.9506
JRH|Jorhat Airport|Jorhat|IN|India|26.7305|94.1754
JRO|Kilimanjaro International Airport|Arusha|TZ|Tanzania|-3.4270|37.0735
JSA|Jaisalmer Airport|Jaisalmer Airport|IN|India|26.8887|70.8650
JSH|Sitia Airport|Crete Island|GR|Greece|35.2161|26.1013
JSI|Skiathos Island National Airport|Skiathos|GR|Greece|39.1771|23.5037
JSJ|Jiansanjiang Shidi Airport|Jiansanjiang|CN|China|47.1082|132.6579
JSR|Jessore Airport|Jashore (Jessore)|BD|Bangladesh|23.1838|89.1608
JST|John Murtha Johnstown Cambria County Airport|Johnstown|US|United States|40.3161|-78.8339
JTC|Bauru/Arealva–Moussa Nakhal Tobias State Airport|Bauru|BR|Brazil|-22.1608|-49.0703
JTR|Santorini International Airport|Santorini Island|GR|Greece|36.4000|25.4786
JUB|Juba International Airport|Juba|SS|South Sudan|4.8720|31.6011
JUJ|Gobernador Horacio Guzman International Airport|San Salvador de Jujuy|AR|Argentina|-24.3928|-65.0978
JUL|Inca Manco Capac International Airport|Juliaca|PE|Peru|-15.4677|-70.1565
JUZ|Quzhou Airport|Quzhou (Kezheng)|CN|China|28.9661|118.8988
JXA|Jixi Xingkaihu Airport|Jixi|CN|China|45.2930|131.1930
JYV|Jyväskylä Airport|Jyväskylän Maalaiskunta|FI|Finland|62.3995|25.6783
JZH|Jiuzhai Huanglong Airport|Ngawa (Songpan)|CN|China|32.8533|103.6822
KAB|Kariba Airport|Kariba|ZW|Zimbabwe|-16.5198|28.8850
KAC|Qamishli International Airport|Qamishli|SY|Syria|37.0206|41.1914
KAD|Kaduna International Airport|Kaduna|NG|Nigeria|10.6960|7.3201
KAI|Kaieteur Airport|Kaieteur Falls|GY|Guyana|5.1773|-59.4890
KAJ|Kajaani Airport|Kajaani|FI|Finland|64.2855|27.6924
KAN|Mallam Aminu Kano International Airport|Kano|NG|Nigeria|12.0456|8.5236
KAO|Kuusamo Airport|Kuusamo|FI|Finland|65.9876|29.2394
KAT|Kaitaia Airport|Awanui|NZ|New Zealand|-35.0698|173.2871
KAW|Kawthoung Airport|Kawthoung|MM|Myanmar|10.0493|98.5380
KBL|Kabul International Airport|Kabul|AF|Afghanistan|34.5659|69.2123
KBP|Boryspil International Airport|Boryspil|UA|Ukraine|50.3450|30.8947
KBR|Sultan Ismail Petra Airport|Kota Baharu|MY|Malaysia|6.1669|102.2930
KBV|Krabi International Airport|Krabi|TH|Thailand|8.0956|98.9890
KCH|Kuching International Airport|Kuching|MY|Malaysia|1.4874|110.3529
KCM|Kahramanmaraş Airport|Kahramanmaraş|TR|Turkey|37.5388|36.9535
KCT|Koggala Airport|Galle|LK|Sri Lanka|5.9937|80.3203
KCY|Krasnoyarsk Cheremshanka Airport|Krasnoyarsk|RU|Russia|56.1776|92.5459
KCZ|Kochi Ryoma Airport|Nankoku|JP|Japan|33.5452|133.6702
KDH|Ahmad Shah Baba International Airport|Kandahar|AF|Afghanistan|31.5058|65.8480
KDL|Kärdla Airport|Kärdla|EE|Estonia|58.9908|22.8307
KDM|Kaadedhdhoo Airport|Huvadhu Atoll|MV|Maldives|0.4881|72.9969
KDO|Kadhdhoo Airport|Kadhdhoo|MV|Maldives|1.8592|73.5219
KDU|Skardu International Airport|Skardu|PK|Pakistan|35.3387|75.5386
KEF|Keflavik International Airport|Reykjavík|IS|Iceland|63.9850|-22.6056
KEJ|Alexei Leonov Kemerovo International Airport|Kemerovo|RU|Russia|55.2701|86.1072
KEM|Kemi-Tornio Airport|Kemi / Tornio|FI|Finland|65.7787|24.5821
KEP|Nepalgunj Airport|Nepalgunj|NP|Nepal|28.1036|81.6670
KER|Ayatollah Hashemi Rafsanjani International Airport|Kerman|IR|Iran|30.2713|56.9497
KET|Kengtung Airport|Kengtung|MM|Myanmar|21.3016|99.6360
KFS|Kastamonu Airport|Kastamonu|TR|Turkey|41.3142|33.7958
KGA|Kananga Airport|Kananga|CD|Democratic Republic of the Congo|-5.9001|22.4692
KGC|Kingscote Airport|Kingscote Airport|AU|Australia|-35.7139|137.5210
KGD|Khrabrovo Airport|Kaliningrad|RU|Russia|54.8916|20.5986
KGF|Sary-Arka Airport|Karaganda|KZ|Kazakhstan|49.6708|73.3344
KGI|Kalgoorlie Boulder Airport|Broadwood|AU|Australia|-30.7915|121.4646
KGL|Kigali International Airport|Kigali|RW|Rwanda|-1.9686|30.1395
KGP|Kogalym International Airport|Kogalym|RU|Russia|62.1904|74.5338
KGS|Kos International Airport "Ippokratis"|Kos Island|GR|Greece|36.7945|27.0911
KGT|Kangding Airport|Garzê (Kangding)|CN|China|30.1425|101.7387
KHD|Khoram Abad Airport|Khoram Abad Airport|IR|Iran|33.4354|48.2829
KHG|Kashgar Laining International Airport|Kashgar|CN|China|39.5423|76.0202
KHH|Kaohsiung International Airport|Kaohsiung (Xiaogang)|TW|Taiwan|22.5771|120.3500
KHI|Jinnah International Airport|Karachi|PK|Pakistan|24.9065|67.1608
KHK|Khark Airport|Khark|IR|Iran|29.2605|50.3222
KHN|Nanchang Changbei International Airport|Nanchang|CN|China|28.8648|115.9027
KHS|Khasab Airport|Khasab|OM|Oman|26.1710|56.2406
KHT|Khost International Airport|Khost|AF|Afghanistan|33.2846|69.8073
KHV|Khabarovsk Novy Airport|Khabarovsk|RU|Russia|48.5283|135.1886
KHX|Savannah Airstrip|Kihihi|UG|Uganda|-0.7165|29.6997
KIH|Kish International Airport|Kish Island|IR|Iran|26.5254|53.9805
KIJ|Niigata Airport|Niigata|JP|Japan|37.9542|139.1122
KIK|Kirkuk International Airport|Kirkuk|IQ|Iraq|35.4695|44.3489
KIM|Kimberley Airport|Kimberley|ZA|South Africa|-28.8054|24.7649
KIN|Norman Manley International Airport|Kingston|JM|Jamaica|17.9357|-76.7875
KIR|Kerry Airport|Farranfore|IE|Ireland|52.1809|-9.5238
KIS|Kisumu International Airport|Kisumu|KE|Kenya|-0.0861|34.7289
KIX|Kansai International Airport|Osaka|JP|Japan|34.4273|135.2440
KJA|Krasnoyarsk International Airport|Krasnoyarsk|RU|Russia|56.1757|92.4858
KJB|Kurnool Airport|Orvakal|IN|India|15.7163|78.1692
KJH|Kaili Huangping Airport|Kaili  (Huangping)|CN|China|26.9720|107.9880
KJI|Burqin Kanas Airport|Burqin|CN|China|48.2223|86.9959
KJT|Kertajati International Airport|Kertajati|ID|Indonesia|-6.6474|108.1656
KKC|Khon Kaen Airport|Khon Kaen|TH|Thailand|16.4666|102.7840
KKE|Kerikeri Airport|Kerikeri|NZ|New Zealand|-35.2591|173.9133
KKJ|Kitakyushu Airport|Kitakyushu|JP|Japan|33.8459|131.0350
KKN|Kirkenes Airport, Høybuktmoen|Kirkenes|NO|Norway|69.7258|29.8913
KKR|Kaukura Airport|Raitahiti|PF|French Polynesia|-15.6633|-146.8850
KKS|Kashan Airport|Kashan|IR|Iran|33.8953|51.5770
KKW|Kikwit Airport|Kikwit|CD|Democratic Republic of the Congo|-5.0358|18.7856
KKX|Kikai Airport|Kikai|JP|Japan|28.3213|129.9280
KLH|Kolhapur Airport|Kolhapur|IN|India|16.6647|74.2894
KLO|Kalibo International Airport|Kalibo|PH|Philippines|11.6794|122.3760
KLR|Kalmar Airport|Kalmar|SE|Sweden|56.6855|16.2876
KLU|Klagenfurt Airport|Klagenfurt am Wörthersee|AT|Austria|46.6425|14.3377
KLV|Karlovy Vary Airport|Karlovy Vary|CZ|Czech Republic|50.2030|12.9150
KLW|Klawock Airport|Klawock|US|United States|55.5792|-133.0760
KLX|Kalamata Airport|Kalamata|GR|Greece|37.0683|22.0255
KMA|Kerema Airport|Kerema|PG|Papua New Guinea|-7.9636|145.7710
KMC|King Khaled Military City Airport|King Khaled Military City|SA|Saudi Arabia|27.9009|45.5282
KME|Kamembe Airport|Kamembe|RW|Rwanda|-2.4622|28.9079
KMG|Kunming Changshui International Airport|Kunming|CN|China|25.1103|102.9367
KMI|Miyazaki Airport|Miyazaki|JP|Japan|31.8772|131.4490
KMJ|Kumamoto Airport|Kumamoto|JP|Japan|32.8373|130.8550
KMQ|Komatsu Airport / JASDF Komatsu Air Base|Kanazawa|JP|Japan|36.3934|136.4069
KMS|Prempeh I International Airport|Kumasi|GH|Ghana|6.7146|-1.5908
KMW|Kostroma Sokerkino Airport|Kostroma|RU|Russia|57.7969|41.0194
KND|Kindu Airport|Kindu|CD|Democratic Republic of the Congo|-2.9192|25.9154
KNG|Utarom Airport|Kaimana|ID|Indonesia|-3.6446|133.6951
KNH|Kinmen Airport|Shang-I|TW|Taiwan|24.4279|118.3590
KNO|Kualanamu International Airport|Beringin|ID|Indonesia|3.6378|98.8706
KNQ|Koné Airport|Koné|NC|New Caledonia|-21.0536|164.8388
KNS|King Island Airport|King Island Airport|AU|Australia|-39.8775|143.8780
KNU|Kanpur Airport|Kanpur|IN|India|26.4043|80.4101
KNX|East Kimberley Regional (Kununurra) Airport|Kununurra|AU|Australia|-15.7781|128.7080
KOA|Ellison Onizuka Kona International Airport at Keāhole|Kailua-Kona|US|United States|19.7388|-156.0456
KOE|El Tari Airport|Kupang|ID|Indonesia|-10.1716|123.6710
KOI|Kirkwall Airport|Kirkwall, Orkney Islands|GB|United Kingdom|58.9579|-2.9051
KOJ|Kagoshima Airport|Kagoshima|JP|Japan|31.8034|130.7190
KOK|Kokkola-Pietarsaari Airport|Kokkola / Kruunupyy|FI|Finland|63.7212|23.1431
KOP|Nakhon Phanom Airport|Nakhon Phanom|TH|Thailand|17.3838|104.6430
KOS|Sihanouk International Airport|Preah Sihanouk|KH|Cambodia|10.5706|103.6321
KOV|Kokshetau International Airport|Kokshetau|KZ|Kazakhstan|53.3291|69.5946
KPO|Pohang Airport (G-815/K-3)|Pohang|KR|South Korea|35.9880|129.4204
KPW|Keperveem Airport|Keperveem|RU|Russia|67.8450|166.1400
KQH|Kishangarh Airport Ajmer|Ajmer (Kishangarh)|IN|India|26.5910|74.8130
KQT|Bokhtar International Airport|Bokhtar|TJ|Tajikistan|37.8663|68.8645
KRF|Kramfors-Sollefteå Höga Kusten Airport|Nyland|SE|Sweden|63.0486|17.7689
KRK|Kraków John Paul II International Airport|Balice|PL|Poland|50.0777|19.7848
KRL|Korla Licheng Airport|Korla|CN|China|41.6150|86.1408
KRN|Kiruna Airport|Kiruna|SE|Sweden|67.8220|20.3368
KRO|Kurgan Airport|Kurgan|RU|Russia|55.4753|65.4156
KRP|Midtjyllands Airport / Air Base Karup|Karup|DK|Denmark|56.2971|9.1043
KRR|Krasnodar Pashkovsky International Airport|Krasnodar|RU|Russia|45.0345|39.1742
KRS|Kristiansand Airport|Kristiansand(Kjevik)|NO|Norway|58.2042|8.0854
KRT|Khartoum International Airport|Khartoum|SD|Sudan|15.5895|32.5532
KRW|Turkmenbaşy International Airport|Turkmenbaşy|TM|Turkmenistan|40.0628|53.0051
KSA|Kosrae International Airport|Okat|FM|Micronesia|5.3570|162.9580
KSC|Košice International Airport|Košice|SK|Slovakia|48.6631|21.2411
KSD|Karlstad Airport|Karlstad|SE|Sweden|59.4447|13.3374
KSF|Kassel Airport|Calden|DE|Germany|51.4184|9.3916
KSH|Shahid Ashrafi Esfahani Airport|Kermanshah|IR|Iran|34.3459|47.1581
KSL|Kassala Airport|Kassala|SD|Sudan|15.3875|36.3288
KSN|Kostanay International Airport|Kostanay|KZ|Kazakhstan|53.2069|63.5503
KSQ|Karshi Airport|Karshi|UZ|Uzbekistan|38.8022|65.7731
KSU|Kristiansund Airport, Kvernberget|Kvernberget|NO|Norway|63.1118|7.8245
KSY|Kars Airport|Kars|TR|Turkey|40.5622|43.1150
KSZ|Kotlas Airport|Kotlas|RU|Russia|61.2358|46.6975
KTA|Karratha Airport|Karratha|AU|Australia|-20.7122|116.7730
KTD|Kitadaito Airport|Kitadaitōjima|JP|Japan|25.9447|131.3270
KTG|Rahadi Osman Airport|Ketapang|ID|Indonesia|-1.8172|109.9635
KTI|Techo International Airport|Phnom Penh (Boeng Khyang)|KH|Cambodia|11.3600|104.9213
KTM|Tribhuvan International Airport|Kathmandu|NP|Nepal|27.6966|85.3591
KTN|Ketchikan International Airport|Ketchikan|US|United States|55.3556|-131.7140
KTP|Tinson Pen Airport|Tinson Pen|JM|Jamaica|17.9886|-76.8238
KTT|Kittilä International Airport|Kittilä|FI|Finland|67.7010|24.8468
KTW|Katowice Wojciech Korfanty International Airport|Katowice|PL|Poland|50.4760|19.0807
KUA|Kuantan Airport|Kuantan|MY|Malaysia|3.7754|103.2090
KUF|Kurumoch International Airport|Samara|RU|Russia|53.5049|50.1643
KUH|Kushiro Airport|Kushiro|JP|Japan|43.0410|144.1930
KUL|Kuala Lumpur International Airport|Kuala Lumpur|MY|Malaysia|2.7456|101.7100
KUM|Yakushima Airport|Yakushima|JP|Japan|30.3856|130.6590
KUN|Kaunas International Airport|Kaunas|LT|Lithuania|54.9640|24.0858
KUO|Kuopio Airport|Kuopio / Siilinjärvi|FI|Finland|63.0071|27.7978
KUS|Kulusuk Airport|Kulusuk|GL|Greenland|65.5736|-37.1236
KUT|David the Builder Kutaisi International Airport|Kopitnari|GE|Georgia|42.1774|42.4854
KUU|Kullu Manali Airport|Bhuntar|IN|India|31.8767|77.1544
KUV|Gunsan Airport / Gunsan Air Base|Gunsan|KR|South Korea|35.9038|126.6160
KVA|Kavala Alexander the Great International Airport|Kavala|GR|Greece|40.9133|24.6192
KVG|Kavieng Airport|Kavieng|PG|Papua New Guinea|-2.5794|150.8080
KVO|Morava Airport|Kraljevo|RS|Serbia|43.8175|20.5867
KVX|Pobedilovo Airport|Kirov|RU|Russia|58.5039|49.3478
KWA|Bucholz Army Air Field|Kwajalein|MH|Marshall Islands|8.7201|167.7320
KWE|Guiyang Longdongbao International Airport|Guiyang (Nanming)|CN|China|26.5418|106.8040
KWI|Kuwait International Airport|Kuwait City|KW|Kuwait|29.2245|47.9698
KWJ|Gwangju Airport|Gwangju|KR|South Korea|35.1232|126.8054
KWL|Guilin Liangjiang International Airport|Guilin (Lingui)|CN|China|25.2198|110.0396
KWM|Kowanyama Airport|Kowanyama|AU|Australia|-15.4854|141.7526
KWZ|Kolwezi Airport|Kolwezi|CD|Democratic Republic of the Congo|-10.7659|25.5057
KXB|Sangia Nibandera Airport|Kolaka|ID|Indonesia|-4.3382|121.5240
KXK|Komsomolsk-on-Amur Airport|Komsomolsk-on-Amur|RU|Russia|50.4090|136.9340
KYA|Konya Airport|Konya|TR|Turkey|37.9790|32.5619
KYD|Lanyu Airport|Orchid Island|TW|Taiwan|22.0270|121.5350
KYP|Kyaukpyu Airport|Kyaukpyu|MM|Myanmar|19.4264|93.5348
KYS|Kayes Dag Dag Airport|Kayes|ML|Mali|14.4825|-11.3993
KYZ|Kyzyl Airport|Kyzyl|RU|Russia|51.6694|94.4006
KZI|Kozani National Airport Filippos|Kozani|GR|Greece|40.2861|21.8408
KZN|Kazan International Airport|Kazan|RU|Russia|55.6062|49.2787
KZO|Korkyt Ata International Airport|Kyzylorda|KZ|Kazakhstan|44.7069|65.5925
KZR|Zafer Airport|Altıntaş|TR|Turkey|39.1111|30.1304
LAD|Quatro de Fevereiro International Airport|Luanda|AO|Angola|-8.8584|13.2312
LAE|Nadzab Tomodachi International Airport|Lae|PG|Papua New Guinea|-6.5680|146.7265
LAF|Purdue University Airport|West Lafayette|US|United States|40.4129|-86.9394
LAJ|Lages Airport|Lages|BR|Brazil|-27.7821|-50.2815
LAL|Lakeland Linder International Airport|Lakeland|US|United States|27.9893|-82.0207
LAN|Capital Region International Airport|Lansing|US|United States|42.7776|-84.5857
LAO|Laoag International Airport|Laoag City|PH|Philippines|18.1751|120.5310
LAP|Manuel Márquez de León International Airport|La Paz|MX|Mexico|24.0723|-110.3627
LAQ|Al Abraq International Airport|Al Albraq|LY|Libya|32.7890|21.9549
LAR|Laramie Regional Airport|Laramie|US|United States|41.3121|-105.6750
LAS|Harry Reid International Airport|Las Vegas|US|United States|36.0834|-115.1518
LAU|Manda Airport|Lamu|KE|Kenya|-2.2524|40.9129
LAW|Lawton Fort Sill Regional Airport|Lawton|US|United States|34.5677|-98.4166
LAX|Los Angeles International Airport|Los Angeles|US|United States|33.9425|-118.4080
LBA|Leeds Bradford Airport|Leeds, West Yorkshire|GB|United Kingdom|53.8659|-1.6606
LBB|Lubbock Preston Smith International Airport|Lubbock|US|United States|33.6636|-101.8230
LBC|Lübeck Blankensee Airport|Lübeck|DE|Germany|53.8054|10.7192
LBD|Khujand International Airport|Khujand|TJ|Tajikistan|40.2154|69.6947
LBE|Arnold Palmer Regional Airport|Latrobe|US|United States|40.2759|-79.4048
LBF|North Platte Regional Airport Lee Bird Field|North Platte|US|United States|41.1262|-100.6840
LBG|Paris-Le Bourget International Airport|Paris|FR|France|48.9623|2.4365
LBL|Liberal Mid-America Regional Airport|Liberal|US|United States|37.0442|-100.9600
LBS|Labasa Airport|Labasa|FJ|Fiji|-16.4667|179.3400
LBU|Labuan Airport|Labuan|MY|Malaysia|5.3017|115.2483
LBV|Libreville Leon M'ba International Airport|Libreville|GA|Gabon|0.4590|9.4121
LCA|Larnaca International Airport|Larnaca|CY|Cyprus|34.8751|33.6249
LCE|Golosón International Airport|La Ceiba|HN|Honduras|15.7425|-86.8530
LCG|A Coruña Airport|Culleredo|ES|Spain|43.3021|-8.3773
LCH|Lake Charles Regional Airport|Lake Charles|US|United States|30.1261|-93.2233
LCJ|Łódź Władysław Reymont Airport|Łódź|PL|Poland|51.7219|19.3981
LCK|Rickenbacker International Airport|Columbus|US|United States|39.8138|-82.9278
LCX|Liancheng Guanzhishan Airport|Longyan (Liancheng)|CN|China|25.6759|116.7459
LCY|London City Airport|London|GB|United Kingdom|51.5053|0.0553
LDB|Governor José Richa Airport|Londrina|BR|Brazil|-23.3344|-51.1284
LDE|Tarbes-Lourdes-Pyrénées Airport|Tarbes/Lourdes/Pyrénées|FR|France|43.1787|-0.0064
LDS|Yichun Lindu Airport|Yichun|CN|China|47.7521|129.0191
LDU|Lahad Datu Airport|Lahad Datu|MY|Malaysia|5.0324|118.3238
LDX|Saint-Laurent-du-Maroni Airport|Saint-Laurent-du-Maroni|GF|French Guiana|5.4819|-54.0350
LDY|City of Derry Airport|Derry, Derry and Strabane|GB|United Kingdom|55.0428|-7.1611
LEA|Learmonth Airport|Exmouth|AU|Australia|-22.2352|114.0900
LEB|Lebanon Municipal Airport|Lebanon|US|United States|43.6261|-72.3042
LED|Pulkovo Airport|St. Petersburg|RU|Russia|59.8003|30.2625
LEI|Almería Airport|Almería|ES|Spain|36.8439|-2.3701
LEJ|Leipzig/Halle Airport|Schkeuditz|DE|Germany|51.4207|12.2327
LEN|León Airport|La Virgen del Camino|ES|Spain|42.5907|-5.6534
LER|Leinster Airport|Leinster Airport|AU|Australia|-27.8433|120.7030
LET|Alfredo Vásquez Cobo International Airport|Leticia|CO|Colombia|-4.1911|-69.9420
LEU|Pirineus - la Seu d'Urgel Airport|La Seu d'Urgell Pyrenees and Andorra|ES|Spain|42.3386|1.4092
LEX|Blue Grass Airport|Lexington|US|United States|38.0351|-84.6067
LFM|Lamerd Airport|Lamerd|IR|Iran|27.3727|53.1888
LFQ|Linfen Yaodu Airport|Linfen (Yaodu)|CN|China|36.1326|111.6412
LFT|Lafayette Regional Airport|Lafayette|US|United States|30.2053|-91.9876
LFW|Lomé–Tokoin International Airport|Lomé|TG|Togo|6.1656|1.2545
LGA|LaGuardia Airport|New York|US|United States|40.7772|-73.8726
LGB|Long Beach International Airport|Long Beach|US|United States|33.8165|-118.1499
LGG|Liège Airport|Grâce-Hollogne|BE|Belgium|50.6386|5.4439
LGI|Deadman's Cay Airport|Deadman's Cay|BS|Bahamas|23.1790|-75.0936
LGK|Langkawi International Airport|Langkawi|MY|Malaysia|6.3297|99.7287
LGW|London Gatwick Airport|London|GB|United Kingdom|51.1487|-0.1857
LHE|Allama Iqbal International Airport|Lahore|PK|Pakistan|31.5216|74.4036
LHG|Lightning Ridge Airport|Lightning Ridge Airport|AU|Australia|-29.4529|147.9771
LHL|Lachin International Airport|Lachin|AZ|Azerbaijan|39.8838|46.3631
LHR|London Heathrow Airport|London|GB|United Kingdom|51.4707|-0.4599
LHS|Las Heras Airport|Las Heras|AR|Argentina|-46.5385|-68.9653
LHW|Lanzhou Zhongchuan International Airport|Lanzhou (Yongdeng)|CN|China|36.5152|103.6200
LIF|Lifou Airport|Lifou|NC|New Caledonia|-20.7746|167.2393
LIG|Limoges Airport|Limoges/Bellegarde|FR|France|45.8628|1.1794
LIH|Lihue Airport|Lihue, Kauai|US|United States|21.9744|-159.3371
LIL|Lille Airport|Lesquin|FR|France|50.5666|3.1024
LIM|Jorge Chávez International Airport|Lima|PE|Peru|-12.0219|-77.1143
LIN|Milano Linate Airport|Milan|IT|Italy|45.4451|9.2767
LIO|Limón International Airport|Limón|CR|Costa Rica|9.9580|-83.0220
LIR|Daniel Oduber Quirós International Airport|Liberia|CR|Costa Rica|10.5933|-85.5444
LIS|Lisbon Humberto Delgado Airport|Lisbon|PT|Portugal|38.7813|-9.1359
LIT|Bill & Hillary Clinton National Airport/Adams Field|Little Rock|US|United States|34.7292|-92.2236
        """.trimIndent(),
        """
LIW|Loikaw Airport|Loikaw|MM|Myanmar|19.6915|97.2148
LJG|Lijiang Sanyi International Airport|Lijiang|CN|China|26.6775|100.2449
LJU|Ljubljana Jože Pučnik Airport|Zgornji Brnik|SI|Slovenia|46.2237|14.4576
LKL|Lakselv Airport, Banak|Lakselv|NO|Norway|70.0688|24.9735
LKN|Leknes Airport|Leknes|NO|Norway|68.1525|13.6094
LKO|Chaudhary Charan Singh International Airport|Lucknow|IN|India|26.7606|80.8893
LLA|Luleå Airport|Luleå|SE|Sweden|65.5438|22.1220
LLF|Yongzhou Lingling Airport|Yongzhou|CN|China|26.3387|111.6100
LLV|Lüliang Dawu Airport|Lüliang|CN|China|37.6833|111.1428
LLW|Kamuzu International Airport|Lumbadzi|MW|Malawi|-13.7894|33.7810
LMM|Valle del Fuerte International Airport|Los Mochis|MX|Mexico|25.6855|-109.0812
LMN|Limbang Airport|Limbang|MY|Malaysia|4.8083|115.0100
LMP|Lampedusa Airport|Lampedusa|IT|Italy|35.4979|12.6181
LNJ|Lincang Boshang Airport|Lincang|CN|China|23.7381|100.0250
LNK|Lincoln Airport|Lincoln|US|United States|40.8449|-96.7618
LNL|Longnan Chengzhou Airport|Longnan (Cheng)|CN|China|33.7899|105.7900
LNO|Leonora Airport|Leonora|AU|Australia|-28.8781|121.3150
LNS|Lancaster Airport|Lancaster|US|United States|40.1217|-76.2961
LNY|Lanai Airport|Lanai City|US|United States|20.7857|-156.9513
LNZ|Linz-Hörsching Airport|Linz|AT|Austria|48.2354|14.1881
LOE|Loei Airport|Loei Airport|TH|Thailand|17.4391|101.7220
LOO|Laghouat - Molay Ahmed Medeghri Airport|Laghouat|DZ|Algeria|33.7644|2.9283
LOP|Lombok International Airport|Mataram (Pujut, Lombok Tengah)|ID|Indonesia|-8.7600|116.2782
LOS|Murtala Muhammed International Airport|Lagos|NG|Nigeria|6.5774|3.3212
LPA|Gran Canaria Airport|Gran Canaria Island|ES|Spain|27.9319|-15.3866
LPB|El Alto International Airport|La Paz / El Alto|BO|Bolivia|-16.5103|-68.1894
LPF|Liupanshui Yuezhao Airport|Liupanshui (Zhongshan)|CN|China|26.6094|104.9790
LPI|Linköping City Airport|Linköping|SE|Sweden|58.4049|15.6845
LPL|Liverpool John Lennon Airport|Liverpool|GB|United Kingdom|53.3349|-2.8496
LPP|Lappeenranta Airport|Lappeenranta|FI|Finland|61.0446|28.1447
LPQ|Luang Phabang International Airport|Luang Phabang|LA|Laos|19.9043|102.1672
LPT|Lampang Airport|Lampang Airport|TH|Thailand|18.2709|99.5042
LPX|Liepāja International Airport|Liepāja|LV|Latvia|56.5175|21.0969
LRD|Laredo International Airport|Laredo|US|United States|27.5438|-99.4616
LRE|Longreach Airport|Longreach|AU|Australia|-23.4320|144.2775
LRH|La Rochelle Île de Ré Airport|La Rochelle|FR|France|46.1792|-1.1953
LRL|Niamtougou International Airport|Niamtougou|TG|Togo|9.7667|1.0909
LRM|Casa De Campo International Airport|La Romana|DO|Dominican Republic|18.4522|-68.9111
LRR|Lar Airport|Lar|IR|Iran|27.6747|54.3833
LRU|Las Cruces International Airport|Las Cruces|US|United States|32.2894|-106.9220
LSC|La Florida Airport|La Serena-Coquimbo|CL|Chile|-29.9162|-71.1995
LSE|La Crosse Regional Airport|La Crosse|US|United States|43.8790|-91.2567
LSG|Leshan Airport|Leshan (Wutongqiao)|CN|China|29.4386|103.7492
LSH|Lashio Airport|Lashio|MM|Myanmar|22.9779|97.7522
LSI|Sumburgh Airport|Lerwick, Shetland|GB|United Kingdom|59.8789|-1.2956
LSP|Josefa Camejo International Airport|Paraguaná|VE|Venezuela|11.7808|-70.1515
LSR|Alas Leuser Airport|Kutacane|ID|Indonesia|3.3915|97.8637
LST|Launceston Airport|Launceston (Western Junction)|AU|Australia|-41.5449|147.2108
LSY|Lismore Airport|Lismore|AU|Australia|-28.8307|153.2584
LTD|Ghadames Airport|Ghadames|LY|Libya|30.1455|9.7021
LTH|Long Thanh International Airport (Under Construction)|Ho Chi Minh City (Long Thanh)|VN|Vietnam|10.7728|107.0406
LTI|Altai Airport|Altai|MN|Mongolia|46.3764|96.2211
LTM|Lethem Airport|Lethem|GY|Guyana|3.3728|-59.7894
LTN|London Luton Airport|Luton, Luton|GB|United Kingdom|51.8747|-0.3683
LTO|Loreto International Airport|Loreto|MX|Mexico|25.9895|-111.3484
LTU|Murod Kond Airport|Latur|IN|India|18.4115|76.4647
LTX|Cotopaxi International Airport|Latacunga|EC|Ecuador|-0.9068|-78.6158
LUA|Tenzing-Hillary Airport|Lukla|NP|Nepal|27.6868|86.7295
LUD|Luderitz Airport|Luderitz|NA|Namibia|-26.6874|15.2429
LUG|Lugano Airport|Agno|CH|Switzerland|46.0043|8.9106
LUK|Cincinnati Municipal Airport Lunken Field|Cincinnati|US|United States|39.1024|-84.4189
LUM|Dehong Mangshi International Airport|Dehong (Mangshi)|CN|China|24.4011|98.5317
LUN|Kenneth Kaunda International Airport|Lusaka|ZM|Zambia|-15.3308|28.4527
LUQ|Brigadier Mayor D Cesar Raul Ojeda Airport|San Luis|AR|Argentina|-33.2732|-66.3564
LUR|Cape Lisburne LRRS Airport|Cape Lisburne|US|United States|68.8751|-166.1100
LUV|Karel Sadsuitubun Airport|Langgur|ID|Indonesia|-5.7603|132.7594
LUX|Luxembourg-Findel International Airport|Luxembourg|LU|Luxembourg|49.6268|6.2121
LUZ|Lublin Airport|Lublin|PL|Poland|51.2402|22.7135
LVI|Harry Mwanga Nkumbula International Airport|Livingstone|ZM|Zambia|-17.8215|25.8196
LWB|Greenbrier Valley Airport|Lewisburg|US|United States|37.8579|-80.4004
LWN|Shirak International Airport|Gyumri|AM|Armenia|40.7504|43.8593
LWO|Lviv International Airport|Lviv|UA|Ukraine|49.8125|23.9561
LWS|Lewiston Nez Perce County Airport|Lewiston|US|United States|46.3745|-117.0150
LXA|Lhasa Gonggar International Airport|Shannan (Gonggar)|CN|China|29.2980|90.9120
LXR|Luxor International Airport|Luxor|EG|Egypt|25.6710|32.7064
LYA|Luoyang Beijiao Airport|Luoyang (Laocheng)|CN|China|34.7411|112.3880
LYC|Lycksele Airport|Lycksele|SE|Sweden|64.5483|18.7162
LYG|Lianyungang Huaguoshan International Airport|Lianyungang|CN|China|34.4141|119.1790
LYH|Lynchburg Regional Airport - Preston Glenn Field|Lynchburg|US|United States|37.3267|-79.2004
LYI|Linyi Qiyang Airport|Linyi (Hedong)|CN|China|35.0529|118.4118
LYP|Faisalabad International Airport|Faisalabad|PK|Pakistan|31.3649|72.9953
LYR|Svalbard Airport, Longyear|Longyearbyen|NO|Norway|78.2461|15.4656
LYS|Lyon Saint-Exupéry Airport|Colombier-Saugnieu, Rhône|FR|France|45.7260|5.0901
LZG|Langzhong Gucheng Airport|Nanchong (Langzhong)|CN|China|31.5019|106.0344
LZH|Liuzhou Bailian Airport / Bailian Air Base|Liuzhou (Liujiang)|CN|China|24.2075|109.3910
LZN|Matsu Nangan Airport|Matsu (Nangan)|TW|Taiwan|26.1597|119.9584
LZO|Luzhou Yunlong Airport|Luzhou (Yunlong)|CN|China|29.0304|105.4684
LZY|Nyingchi Mainling Airport|Nyingchi (Mainling)|CN|China|29.3033|94.3353
MAA|Chennai International Airport|Chennai|IN|India|12.9900|80.1693
MAB|João Correa da Rocha Airport|Marabá|BR|Brazil|-5.3686|-49.1380
MAD|Adolfo Suárez Madrid–Barajas Airport|Madrid|ES|Spain|40.4934|-3.5722
MAF|Midland International Air and Space Port|Midland|US|United States|31.9425|-102.2020
MAG|Madang Airport|Madang|PG|Papua New Guinea|-5.2071|145.7890
MAH|Menorca Airport|Mahón (Maó)|ES|Spain|39.8626|4.2187
MAJ|Marshall Islands International Airport|Majuro Atoll|MH|Marshall Islands|7.0651|171.2717
MAK|Malakal International Airport|Malakal|SS|South Sudan|9.5587|31.6519
MAM|General Servando Canales International Airport|Matamoros|MX|Mexico|25.7699|-97.5253
MAN|Manchester Airport|Manchester|GB|United Kingdom|53.3494|-2.2795
MAO|Eduardo Gomes International Airport|Manaus|BR|Brazil|-3.0386|-60.0497
MAQ|Mae Sot Airport|Mae Sot Airport|TH|Thailand|16.6999|98.5451
MAR|La Chinita International Airport|Maracaibo|VE|Venezuela|10.5575|-71.7293
MAS|Momote Airport|Manus Island|PG|Papua New Guinea|-2.0619|147.4240
MAU|Maupiti Airport|Maupiti Airport|PF|French Polynesia|-16.4265|-152.2440
MAZ|Eugenio Maria De Hostos Airport|Mayaguez|PR|Puerto Rico|18.2557|-67.1485
MBA|Moi International Airport|Mombasa|KE|Kenya|-4.0348|39.5942
MBD|George Dick Montshioa Airport|Mafeking|ZA|South Africa|-25.7984|25.5480
MBE|Monbetsu Airport|Monbetsu|JP|Japan|44.3039|143.4040
MBI|Songwe Airport|Mbeya|TZ|Tanzania|-8.9199|33.2740
MBJ|Sangster International Airport|Montego Bay|JM|Jamaica|18.5034|-77.9132
MBS|MBS International Airport|Freeland|US|United States|43.5332|-84.0831
MBT|Moises R. Espinosa Airport|Masbate|PH|Philippines|12.3697|123.6301
MBW|Melbourne Moorabbin Airport|Melbourne|AU|Australia|-37.9778|145.0998
MBX|Maribor Edvard Rusjan Airport|Maribor|SI|Slovenia|46.4799|15.6861
MCE|Merced Regional Macready Field|Merced|US|United States|37.2847|-120.5140
MCG|McGrath Airport|McGrath|US|United States|62.9529|-155.6060
MCI|Kansas City International Airport|Kansas City|US|United States|39.3017|-94.7139
MCK|McCook Ben Nelson Regional Airport|McCook|US|United States|40.2078|-100.5928
MCN|Middle Georgia Regional Airport|Macon|US|United States|32.6928|-83.6492
MCO|Orlando International Airport|Orlando|US|United States|28.4294|-81.3090
MCP|Macapá - Alberto Alcolumbre International Airport|Macapá|BR|Brazil|0.0507|-51.0722
MCT|Muscat International Airport|Muscat/Seeb|OM|Oman|23.6002|58.2853
MCW|Mason City Municipal Airport|Mason City|US|United States|43.1598|-93.3297
MCX|Makhachkala Uytash International Airport|Makhachkala|RU|Russia|42.8168|47.6523
MCY|Sunshine Coast Airport|Maroochydore|AU|Australia|-26.5933|153.0832
MCZ|Zumbi dos Palmares International Airport|Maceió|BR|Brazil|-9.5126|-35.7918
MDC|Sam Ratulangi International Airport|Manado|ID|Indonesia|1.5486|124.9262
MDE|Jose Maria Córdova International Airport|Medellín|CO|Colombia|6.1645|-75.4231
MDG|Mudanjiang Hailang International Airport|Mudanjiang|CN|China|44.5252|129.5686
MDI|Makurdi Airport|Makurdi|NG|Nigeria|7.7039|8.6139
MDK|Mbandaka Airport|Mbandaka|CD|Democratic Republic of the Congo|0.0226|18.2887
MDL|Mandalay International Airport|Mandalay|MM|Myanmar|21.7022|95.9779
MDQ|Ástor Piazzola International Airport|Mar del Plata|AR|Argentina|-37.9342|-57.5733
MDT|Harrisburg International Airport|Harrisburg|US|United States|40.1928|-76.7623
MDU|Mendi Airport|Mendi|PG|Papua New Guinea|-6.1477|143.6570
MDW|Chicago Midway International Airport|Chicago|US|United States|41.7860|-87.7524
MDZ|Governor Francisco Gabrielli International Airport|Mendoza|AR|Argentina|-32.8317|-68.7929
MEB|Melbourne Essendon Airport|Essendon Fields|AU|Australia|-37.7281|144.9020
MEC|Eloy Alfaro International Airport|Manta|EC|Ecuador|-0.9461|-80.6788
MED|Prince Mohammad Bin Abdulaziz Airport|Medina|SA|Saudi Arabia|24.5534|39.7051
MEE|Maré Airport|Maré|NC|New Caledonia|-21.4824|168.0385
MEG|Malanje Airport|Malanje|AO|Angola|-9.5251|16.3124
MEH|Mehamn Airport|Mehamn|NO|Norway|71.0297|27.8267
MEI|Key Field / Meridian Regional Airport|Meridian|US|United States|32.3326|-88.7519
MEL|Melbourne Airport|Melbourne|AU|Australia|-37.6707|144.8379
MEM|Frederick W. Smith International Airport|Memphis|US|United States|35.0438|-89.9763
MEQ|Cut Nyak Dhien Airport|Kuala Pesisir|ID|Indonesia|4.0410|96.2533
MEX|Mexico City Benito Juárez International Airport|Mexico City|MX|Mexico|19.4358|-99.0703
MFE|McAllen Miller International Airport|McAllen|US|United States|26.1761|-98.2380
MFK|Matsu Beigan Airport|Matsu (Beigan)|TW|Taiwan|26.2241|120.0027
MFM|Macau International Airport|Nossa Senhora do Carmo|MO|Macau|22.1496|113.5920
MFR|Rogue Valley International-Medford Airport|Medford|US|United States|42.3742|-122.8730
MFU|Mfuwe International Airport|Mfuwe|ZM|Zambia|-13.2589|31.9366
MGA|Augusto C. Sandino (Managua) International Airport|Managua|NI|Nicaragua|12.1415|-86.1682
MGB|Mount Gambier Airport|Mount Gambier|AU|Australia|-37.7444|140.7806
MGC|Michigan City Municipal Airport|Michigan City|US|United States|41.7033|-86.8212
MGF|Regional de Maringá - Sílvio Name Júnior Airport|Maringá|BR|Brazil|-23.4761|-52.0162
MGH|Margate Airport|Margate|ZA|South Africa|-30.8574|30.3430
MGM|Montgomery Regional (Dannelly Field) Airport|Montgomery|US|United States|32.3006|-86.3940
MGQ|Aden Adde International Airport|Mogadishu|SO|Somalia|2.0144|45.3047
MGW|Morgantown Municipal Airport Walter L. (Bill) Hart Field|Morgantown|US|United States|39.6433|-79.9176
MGZ|Myeik Airport|Mkeik|MM|Myanmar|12.4398|98.6215
MHD|Mashhad International Airport|Mashhad|IR|Iran|36.2348|59.6429
MHG|Mannheim-City Airport|Mannheim|DE|Germany|49.4731|8.5142
MHH|Leonard M. Thompson International Airport|Marsh Harbour|BS|Bahamas|26.5107|-77.0843
MHK|Manhattan Regional Airport|Manhattan|US|United States|39.1410|-96.6708
MHQ|Mariehamn Airport|Mariehamn|FI|Finland|60.1222|19.8982
MHT|Manchester-Boston Regional Airport|Manchester|US|United States|42.9326|-71.4357
MHU|Mount Hotham Airport|Mount Hotham|AU|Australia|-37.0475|147.3340
MIA|Miami International Airport|Miami|US|United States|25.7960|-80.2898
MID|Manuel Crescencio Rejón International Airport|Mérida|MX|Mexico|20.9305|-89.6455
MIG|Mianyang Nanjiao Airport|Mianyang (Fucheng)|CN|China|31.4281|104.7410
MII|Frank Miloye Milenkowichi–Marília State Airport|Marília|BR|Brazil|-22.1969|-49.9265
MIM|Merimbula Airport|Merimbula|AU|Australia|-36.9086|149.9010
MIR|Monastir Habib Bourguiba International Airport|Monastir|TN|Tunisia|35.7581|10.7547
MIU|Maiduguri International Airport|Maiduguri|NG|Nigeria|11.8542|13.0807
MJF|Mosjøen Airport, Kjærstad|Mosjøen|NO|Norway|65.7840|13.2149
MJI|Mitiga International Airport|Tripoli|LY|Libya|32.8918|13.2879
MJK|Shark Bay Airport|Denham|AU|Australia|-25.8973|113.5758
MJM|Mbuji Mayi Airport|Mbuji Mayi|CD|Democratic Republic of the Congo|-6.1212|23.5690
MJN|Amborovy Airport|Mahajanga|MG|Madagascar|-15.6668|46.3512
MJT|Mytilene International Airport|Mytilene|GR|Greece|39.0574|26.5986
MJZ|Mirny Airport|Mirny|RU|Russia|62.5347|114.0390
MKE|General Mitchell International Airport|Milwaukee|US|United States|42.9472|-87.8966
MKG|Muskegon County Airport|Muskegon|US|United States|43.1695|-86.2382
MKK|Molokai Airport|Kaunakakai|US|United States|21.1529|-157.0960
MKL|McKellar-Sipes Regional Airport|Jackson|US|United States|35.5999|-88.9156
MKM|Mukah Airport|Mukah|MY|Malaysia|2.8819|112.0433
MKP|Makemo Airport|Makemo|PF|French Polynesia|-16.5839|-143.6580
MKQ|Mopah International Airport|Merauke|ID|Indonesia|-8.5239|140.4197
MKR|Meekatharra Airport|Meekatharra Airport|AU|Australia|-26.6117|118.5480
MKU|Makokou Airport|Makokou|GA|Gabon|0.5792|12.8909
MKW|Rendani Airport|Manokwari|ID|Indonesia|-0.8918|134.0490
MKY|Mackay Airport|Mackay|AU|Australia|-21.1708|149.1826
MKZ|Malacca International Airport|Malacca|MY|Malaysia|2.2656|102.2528
MLA|Malta International Airport|Valletta|MT|Malta|35.8459|14.4915
MLB|Melbourne Orlando International Airport|Melbourne|US|United States|28.1020|-80.6411
MLE|Velana International Airport|Malé|MV|Maldives|4.1918|73.5291
MLG|Abdul Rachman Saleh Airport|Malang|ID|Indonesia|-7.9291|112.7142
MLI|Quad City International Airport|Moline|US|United States|41.4485|-90.5075
MLM|General Francisco J. Mujica International Airport|Morelia|MX|Mexico|19.8499|-101.0250
MLN|Melilla Airport|Melilla|ES|Spain|35.2798|-2.9563
MLU|Monroe Regional Airport|Monroe|US|United States|32.5109|-92.0377
MLW|Spriggs Payne Airport|Monrovia|LR|Liberia|6.2891|-10.7587
MLX|Malatya Erhaç Airport|Malatya|TR|Turkey|38.4353|38.0910
MMB|Memanbetsu Airport|Ōzora|JP|Japan|43.8806|144.1640
MMD|Minamidaito Airport|Minamidaito|JP|Japan|25.8465|131.2630
MME|Teesside International Airport|Darlington, Durham|GB|United Kingdom|54.5092|-1.4294
MMG|Mount Magnet Airport|Mount Magnet Airport|AU|Australia|-28.1161|117.8420
MMH|Mammoth Yosemite Airport|Mammoth Lakes|US|United States|37.6254|-118.8431
MMJ|Shinshu-Matsumoto Airport|Matsumoto|JP|Japan|36.1668|137.9230
MMK|Emperor Nicholas II Murmansk Airport|Murmansk|RU|Russia|68.7817|32.7508
MMO|Maio Airport|Vila do Maio|CV|Cape Verde|15.1559|-23.2137
MMX|Malmö Sturup Airport|Malmö|SE|Sweden|55.5356|13.3763
MMY|Miyako Airport|Miyakojima|JP|Japan|24.7828|125.2950
MNC|Nacala International Airport|Nacala|MZ|Mozambique|-14.4882|40.7122
MNG|Maningrida Airport|Maningrida|AU|Australia|-12.0561|134.2340
MNI|John A. Osborne Airport|Gerald's Park|MS|Montserrat|16.7918|-62.1932
MNJ|Mananjary Airport|Mananjary|MG|Madagascar|-21.2018|48.3583
MNL|Ninoy Aquino International Airport|Manila|PH|Philippines|14.5086|121.0200
MNX|Manicoré Airport|Manicoré|BR|Brazil|-5.8114|-61.2783
MOB|Mobile Regional Airport|Mobile|US|United States|30.6912|-88.2428
MOC|Mário Ribeiro Airport|Montes Claros|BR|Brazil|-16.7069|-43.8189
MOG|Mong Hsat Airport|Mong Hsat|MM|Myanmar|20.5168|99.2568
MOL|Molde Airport, Årø|Årø|NO|Norway|62.7447|7.2625
MOQ|Morondava Airport|Morondava|MG|Madagascar|-20.2847|44.3176
MOT|Minot International Airport|Minot|US|United States|48.2580|-101.2791
MOV|Moranbah Airport|Moranbah|AU|Australia|-22.0578|148.0770
MOZ|Moorea Temae Airport|Moorea-Maiao|PF|French Polynesia|-17.4898|-149.7618
MPA|Katima Mulilo Airport|Mpacha|NA|Namibia|-17.6343|24.1767
MPH|Godofredo P. Ramos Airport|Caticlan|PH|Philippines|11.9245|121.9540
MPL|Montpellier-Méditerranée Airport|Montpellier/Méditerranée|FR|France|43.5762|3.9630
MPM|Maputo Airport|Maputo|MZ|Mozambique|-25.9208|32.5726
MPN|Mount Pleasant Airport / RAF Mount Pleasant|Mount Pleasant|FK|Falkland Islands|-51.8226|-58.4458
MPY|Maripasoula Airport|Maripasoula|GF|French Guiana|3.6559|-54.0394
MQF|Magnitogorsk International Airport|Magnitogorsk|RU|Russia|53.3920|58.7552
MQJ|Moma Airport|Khonuu|RU|Russia|66.4509|143.2616
MQL|Mildura Airport|Mildura|AU|Australia|-34.2292|142.0860
MQM|Mardin Airport|Mardin|TR|Turkey|37.2233|40.6317
MQN|Mo i Rana Airport, Røssvoll|Mo i Rana|NO|Norway|66.3639|14.3014
MQP|Kruger Mpumalanga International Airport|Mbombela|ZA|South Africa|-25.3833|31.1053
MQS|Mustique Airport|Lovell|VC|Saint Vincent and the Grenadines|12.8879|-61.1802
MQT|Marquette Sawyer Regional Airport|Gwinn|US|United States|46.3515|-87.3959
MQX|Mekele Alula Aba Nega Airport|Mekele|ET|Ethiopia|13.4674|39.5335
MRE|Mara Serena Lodge Airstrip|Serena|KE|Kenya|-1.4046|35.0083
MRI|Merrill Field|Anchorage|US|United States|61.2128|-149.8440
MRS|Marseille Provence Airport|Marignane, Bouches-du-Rhône|FR|France|43.4381|5.2125
MRU|Sir Seewoosagur Ramgoolam International Airport|Plaine Magnien|MU|Mauritius|-20.4302|57.6836
MRV|Mineralnye Vody Airport|Mineralnyye Vody|RU|Russia|44.2251|43.0819
MRX|Mahshahr Airport|Mahshahr|IR|Iran|30.5562|49.1519
MRY|Monterey Regional Airport|Monterey|US|United States|36.5868|-121.8442
MRZ|Moree Airport|Moree|AU|Australia|-29.4989|149.8450
MSJ|Misawa Airport / Misawa Air Base|Misawa|JP|Japan|40.7032|141.3680
MSL|Northwest Alabama Regional Airport|Muscle Shoals|US|United States|34.7451|-87.6130
MSN|Dane County Regional Truax Field|Madison|US|United States|43.1399|-89.3375
MSO|Missoula Montana Airport|Missoula|US|United States|46.9158|-114.0911
MSP|Minneapolis–Saint Paul International Airport / Wold–Chamberlain Field|Minneapolis|US|United States|44.8801|-93.2217
MSQ|Minsk National Airport|Minsk|BY|Belarus|53.8881|28.0400
MSR|Muş Airport|Muş|TR|Turkey|38.7478|41.6612
MSS|Massena International Airport Richards Field|Massena|US|United States|44.9362|-74.8443
MST|Maastricht Aachen Airport|Maastricht|NL|Netherlands|50.9111|5.7694
MSU|Moshoeshoe I International Airport|Maseru(Mazenod)|LS|Lesotho|-29.4563|27.5545
MSY|Louis Armstrong New Orleans International Airport|New Orleans|US|United States|29.9934|-90.2647
MSZ|Welwitschia Mirabilis International Airport|Moçâmedes|AO|Angola|-15.2612|12.1468
MTJ|Montrose Regional Airport|Montrose|US|United States|38.5098|-107.8940
MTR|Los Garzones Airport|Montería|CO|Colombia|8.8237|-75.8258
MTT|Minatitlán/Coatzacoalcos International Airport|Cosoleacaque|MX|Mexico|18.1034|-94.5807
MTY|Monterrey International Airport|Monterrey|MX|Mexico|25.7785|-100.1070
MUA|Munda Airport|Munda|SB|Solomon Islands|-8.3280|157.2630
MUB|Maun International Airport|Maun|BW|Botswana|-19.9705|23.4314
MUC|Munich Airport|Munich|DE|Germany|48.3538|11.7861
MUE|Waimea Kohala Airport|Waimea (Kamuela)|US|United States|20.0013|-155.6680
MUH|Mersa Matruh International Airport|Marsa Matruh|EG|Egypt|31.3243|27.2223
MUN|José Tadeo Monagas International Airport|Maturín|VE|Venezuela|9.7490|-63.1533
MUR|Marudi Airport|Marudi|MY|Malaysia|4.1787|114.3303
MUX|Multan International Airport|Multan|PK|Pakistan|30.2032|71.4191
MVB|M'Vengue El Hadj Omar Bongo Ondimba International Airport|Franceville|GA|Gabon|-1.6562|13.4380
MVD|Carrasco General Cesáreo L. Berisso International Airport|Ciudad de la Costa|UY|Uruguay|-34.8356|-56.0265
MVF|Dix-Sept Rosado Airport|Mossoró|BR|Brazil|-5.2019|-37.3643
MVP|Fabio Alberto Leon Bentley Airport|Mitú|CO|Colombia|1.2537|-70.2339
MVQ|Mogilev Airport|Mogilev|BY|Belarus|53.9549|30.0951
MVR|Salak Airport|Maroua|CM|Cameroon|10.4514|14.2574
MVT|Mataiva Airport|Mataiva Airport|PF|French Polynesia|-14.8727|-148.7140
MWA|Veterans Airport of Southern Illinois|Marion|US|United States|37.7512|-89.0166
MWL|Mineral Wells Regional Airport|Mineral Wells|US|United States|32.7816|-98.0602
MWX|Muan International Airport|Muan (Piseo-ri)|KR|South Korea|34.9914|126.3828
MWZ|Mwanza International Airport|Mwanza|TZ|Tanzania|-2.4466|32.9360
MXL|General Rodolfo Sánchez Taboada International Airport|Mexicali|MX|Mexico|32.6306|-115.2428
MXP|Milan Malpensa International Airport|Milan|IT|Italy|45.6306|8.7281
MXV|Mörön Airport|Mörön|MN|Mongolia|49.6637|100.1000
MXX|Mora Airport|Mora|SE|Sweden|60.9579|14.5114
MYA|Moruya Airport|Moruya|AU|Australia|-35.8978|150.1440
MYD|Malindi International Airport|Malindi|KE|Kenya|-3.2293|40.1017
MYE|Miyakejima Airport|Miyakejima|JP|Japan|34.0736|139.5600
MYG|Mayaguana Airport|Abraham Bay Settlement|BS|Bahamas|22.3795|-73.0135
MYJ|Matsuyama Airport|Matsuyama|JP|Japan|33.8269|132.7001
MYL|McCall Municipal Airport|McCall|US|United States|44.8888|-116.1011
MYP|Mary International Airport|Mary|TM|Turkmenistan|37.6235|61.8957
MYQ|Mysore Airport|Mysore|IN|India|12.2298|76.6537
MYR|Myrtle Beach International Airport|Myrtle Beach|US|United States|33.6797|-78.9283
MYT|Myitkyina Airport|Myitkyina|MM|Myanmar|25.3836|97.3519
MYU|Mekoryuk Airport|Mekoryuk|US|United States|60.3723|-166.2698
MYW|Mtwara Airport|Mtwara|TZ|Tanzania|-10.3362|40.1820
MYY|Miri Airport|Miri|MY|Malaysia|4.3220|113.9870
MZG|Penghu Magong Airport|Huxi|TW|Taiwan|23.5687|119.6280
MZH|Amasya Merzifon Airport|Amasya|TR|Turkey|40.8294|35.5220
MZI|Mopti Airport|Sévaré|ML|Mali|14.5128|-4.0796
MZL|La Nubia Airport|Manizales|CO|Colombia|5.0296|-75.4647
MZO|Sierra Maestra International Airport|Manzanillo|CU|Cuba|20.2886|-77.0875
MZQ|Mkuze Airport|Mkuze|ZA|South Africa|-27.6261|32.0443
MZR|Mazar-i-Sharif International Airport|Mazar-i-Sharif|AF|Afghanistan|36.7041|67.2105
MZS|Moradabad Airport|Moradabad|IN|India|28.8175|78.9219
MZT|General Rafael Buelna International Airport|Mazatlàn|MX|Mexico|23.1628|-106.2645
MZV|Mulu Airport|Mulu|MY|Malaysia|4.0483|114.8050
MZW|Mecheria Airport|Mecheria|DZ|Algeria|33.5359|-0.2424
NAA|Narrabri Airport|Narrabri|AU|Australia|-30.3192|149.8270
NAG|Dr. Babasaheb Ambedkar International Airport|Nagpur|IN|India|21.0922|79.0472
NAH|Naha Airport|Tabukan Utara, Sangihe Islands|ID|Indonesia|3.6848|125.5272
NAJ|Nakhchivan International Airport|Nakhchivan|AZ|Azerbaijan|39.1888|45.4584
NAL|Nalchik Airport|Nalchik|RU|Russia|43.5129|43.6366
NAM|Namniwel Airport|Namniwel|ID|Indonesia|-3.1432|126.9765
NAN|Nadi International Airport|Nadi|FJ|Fiji|-17.7618|177.4378
NAP|Naples International Airport|Napoli|IT|Italy|40.8860|14.2908
NAQ|Qaanaaq Airport|Qaanaaq|GL|Greenland|77.4886|-69.3887
NAS|Lynden Pindling International Airport|Nassau|BS|Bahamas|25.0390|-77.4662
NAT|Rio Grande do Norte/São Gonçalo do Amarante–Governador Aluízio Alves International Airport|Natal|BR|Brazil|-5.7698|-35.3666
NAV|Nevşehir Kapadokya Airport|Nevşehir|TR|Turkey|38.7719|34.5345
NAW|Narathiwat Airport|Narathiwat Airport|TH|Thailand|6.5199|101.7430
NBC|Begishevo Airport|Nizhnekamsk|RU|Russia|55.5647|52.0925
NBE|Enfidha - Hammamet International Airport|Enfidha|TN|Tunisia|36.0758|10.4386
NBJ|Dr. Antonio Agostinho Neto International Airport|Luanda (Ícolo e Bengo)|AO|Angola|-9.0507|13.4991
NBO|Jomo Kenyatta International Airport|Nairobi|KE|Kenya|-1.3189|36.9282
NBS|Changbaishan Airport|Baishan|CN|China|42.0669|127.6022
NCA|North Caicos Airport|North Caicos|TC|Turks and Caicos Islands|21.9161|-71.9430
NCE|Nice-Côte d'Azur Airport|Nice, Alpes-Maritimes|FR|France|43.6584|7.2159
NCL|Newcastle International Airport|Newcastle upon Tyne, Tyne and Wear|GB|United Kingdom|55.0380|-1.6896
NCU|Nukus International Airport|Nukus|UZ|Uzbekistan|42.4884|59.6233
NCY|Annecy Meythet airport|Annecy|FR|France|45.9289|6.0987
NDB|Nouadhibou International Airport|Nouadhibou|MR|Mauritania|20.9324|-17.0302
NDC|Nanded Airport|Nanded|IN|India|19.1833|77.3167
NDG|Qiqihar Sanjiazi Airport|Qiqihar|CN|China|47.2300|123.9142
NDJ|N'Djamena International Airport|N'Djamena|TD|Chad|12.1337|15.0340
NDR|Nador Al Aaroui International Airport|Al Aaroui|MA|Morocco|34.9888|-3.0282
NDU|Rundu Airport|Rundu|NA|Namibia|-17.9565|19.7194
NEC|Necochea Airport|Necochea|AR|Argentina|-38.4907|-58.8163
NER|Chulman Airport|Neryungri|RU|Russia|56.9139|124.9140
NEV|Vance W. Amory International Airport|Charlestown|KN|Saint Kitts and Nevis|17.2057|-62.5899
NGB|Ningbo Lishe International Airport|Ningbo|CN|China|29.8267|121.4620
NGE|N'Gaoundéré Airport|N'Gaoundéré|CM|Cameroon|7.3570|13.5592
NGO|Chubu Centrair International Airport|Tokoname|JP|Japan|34.8584|136.8050
NGQ|Ngari Gunsa Airport|Shiquanhe|CN|China|32.0979|80.0540
NGS|Nagasaki Airport|Nagasaki|JP|Japan|32.9169|129.9140
NHV|Nuku Hiva Airport|Nuku Hiva|PF|French Polynesia|-8.7956|-140.2290
NIM|Diori Hamani International Airport|Niamey|NE|Niger|13.4815|2.1836
NJC|Nizhnevartovsk Airport|Nizhnevartovsk|RU|Russia|60.9493|76.4836
NJF|Al Najaf International Airport|Najaf|IQ|Iraq|31.9911|44.4050
NKC|Nouakchott–Oumtounsy International Airport|Nouakchott|MR|Mauritania|18.3100|-15.9697
NKG|Nanjing Lukou International Airport|Nanjing|CN|China|31.7350|118.8659
NKM|Nagoya Airport / JASDF Komaki Air Base|Nagoya|JP|Japan|35.2558|136.9241
NKT|Şırnak Şerafettin Elçi Airport|Şırnak|TR|Turkey|37.3647|42.0582
NLA|Simon Mwansa Kapwepwe International Airport|Ndola|ZM|Zambia|-12.9651|28.5156
NLD|Quetzalcóatl International Airport|Nuevo Laredo|MX|Mexico|27.4439|-99.5705
NLH|Ninglang Luguhu Airport|Ninglang|CN|China|27.5403|100.7593
NLI|Nikolayevsk-na-Amure Airport|Nikolayevsk-na-Amure Airport|RU|Russia|53.1550|140.6500
NLK|Norfolk Island International Airport|Burnt Pine|NF|Norfolk Island|-29.0418|167.9395
NLT|Xinyuan Nalati Airport|Xinyuan|CN|China|43.4318|83.3786
NLU|Felipe Ángeles International Airport|Mexico City|MX|Mexico|19.7438|-99.0151
NMA|Namangan International Airport|Namangan|UZ|Uzbekistan|40.9846|71.5578
NMF|Maafaru International Airport|Noonu Atoll|MV|Maldives|5.8174|73.4684
NMI|Navi Mumbai International Airport|Navi Mumbai|IN|India|18.9846|73.0653
NNG|Nanning Wuxu International Airport|Nanning (Jiangnan)|CN|China|22.5981|108.1819
NNM|Naryan Mar Airport|Naryan Mar|RU|Russia|67.6400|53.1219
NNT|Nan Airport|Nan Airport|TH|Thailand|18.8079|100.7830
NOB|Nosara Airport|Nicoya|CR|Costa Rica|9.9765|-85.6530
NOC|Ireland West Airport Knock|Charlestown|IE|Ireland|53.9104|-8.8170
NOJ|Noyabrsk Airport|Noyabrsk|RU|Russia|63.1833|75.2700
NOP|Sinop Airport|Sinop|TR|Turkey|42.0183|35.0718
NOS|Nosy Be International Airport|Nosy Be|MG|Madagascar|-13.3121|48.3148
NOU|La Tontouta International Airport|Nouméa (La Tontouta)|NC|New Caledonia|-22.0146|166.2130
NOV|Albano Machado Airport|Huambo|AO|Angola|-12.8089|15.7605
NOZ|Spichenkovo Airport|Novokuznetsk|RU|Russia|53.8114|86.8772
NPE|Hawke's Bay Airport|Napier|NZ|New Zealand|-39.4658|176.8700
NPL|New Plymouth Airport|New Plymouth|NZ|New Zealand|-39.0086|174.1790
NPO|Nanga Pinoh Airport|Nanga Pinoh-Borneo Island|ID|Indonesia|-0.3486|111.7462
NPT|Newport State Airport|Newport|US|United States|41.5322|-71.2810
NQN|Presidente Perón International Airport|Neuquén|AR|Argentina|-38.9490|-68.1557
NQY|Cornwall Airport Newquay|Newquay, Cornwall|GB|United Kingdom|50.4406|-4.9954
NQZ|Nursultan Nazarbayev International Airport|Astana|KZ|Kazakhstan|51.0270|71.4671
NRA|Narrandera Airport|Narrandera|AU|Australia|-34.7022|146.5120
NRK|Norrköping Airport|Norrköping|SE|Sweden|58.5863|16.2506
NRN|Weeze (Niederrhein) Airport|Weeze|DE|Germany|51.6014|6.1412
NRR|José Aponte de la Torre Airport|Ceiba|PR|Puerto Rico|18.2473|-65.6398
NRT|Narita International Airport|Tokyo|JP|Japan|35.7686|140.3887
NSH|Nowshahr Airport|Nowshahr|IR|Iran|36.6643|51.4627
NSI|Yaoundé Nsimalen International Airport|Yaoundé|CM|Cameroon|3.7226|11.5533
NSK|Alykel International Airport|Norilsk|RU|Russia|69.3080|87.3259
NSN|Nelson Airport|Nelson|NZ|New Zealand|-41.2967|173.2243
NST|Nakhon Si Thammarat Airport|Nakhon Si Thammarat|TH|Thailand|8.5396|99.9447
NTE|Nantes Atlantique Airport|Nantes|FR|France|47.1532|-1.6107
NTG|Nantong Xingdong International Airport|Nantong (Tongzhou)|CN|China|32.0736|120.9801
NTL|Newcastle Airport|Williamtown|AU|Australia|-32.7961|151.8350
        """.trimIndent(),
        """
NTN|Normanton Airport|Normanton|AU|Australia|-17.6841|141.0697
NTQ|Noto Satoyama Airport|Wajima|JP|Japan|37.2931|136.9620
NTX|Ranai Airport|Ranai-Natuna Besar Island|ID|Indonesia|3.9087|108.3880
NUE|Nuremberg Airport|Nuremberg|DE|Germany|49.4987|11.0781
NUI|Nuiqsut Airport|Nuiqsut|US|United States|70.2100|-151.0060
NUM|Neom Bay Airport|Sharma|SA|Saudi Arabia|27.9243|35.2936
NUX|Novy Urengoy Airport|Novy Urengoy|RU|Russia|66.0694|76.5203
NVA|Benito Salas Airport|Neiva|CO|Colombia|2.9501|-75.2940
NVI|Navoi International Airport|Navoi|UZ|Uzbekistan|40.1176|65.1727
NVT|Ministro Victor Konder International Airport|Navegantes|BR|Brazil|-26.8794|-48.6510
NWI|Norwich Airport|Norwich, Norfolk|GB|United Kingdom|52.6758|1.2828
NYA|Nyagan Airport|Nyagan|RU|Russia|62.1100|65.6150
NYI|Sunyani Airport|Sunyani|GH|Ghana|7.3618|-2.3288
NYK|Nanyuki Civil Airport|Gathiuru|KE|Kenya|-0.0624|37.0413
NYM|Nadym Airport|Nadym|RU|Russia|65.4809|72.6989
NYO|Stockholm Skavsta Airport|Nyköping|SE|Sweden|58.7897|16.9115
NYT|Nay Pyi Taw International Airport|Naypyitaw|MM|Myanmar|19.6235|96.2010
NZC|Maria Reiche Neuman Airport|Nazca|PE|Peru|-14.8540|-74.9615
NZH|Manzhouli Xijiao Airport|Manzhouli|CN|China|49.5667|117.3300
NZL|Zhalantun Genghis Khan Airport|Zhalantun|CN|China|47.8659|122.7687
OAJ|Albert J Ellis Airport|Richlands|US|United States|34.8292|-77.6121
OAK|Oakland San Francisco Bay Airport|Oakland|US|United States|37.7201|-122.2212
OAX|Xoxocotlán International Airport|Oaxaca|MX|Mexico|16.9988|-96.7261
OBO|Tokachi-Obihiro Airport|Obihiro|JP|Japan|42.7333|143.2170
OCC|Francisco de Orellana Airport|Coca|EC|Ecuador|-0.4572|-76.9899
OCE|Ocean City Municipal Airport|Ocean City|US|United States|38.3104|-75.1240
OCJ|Ian Fleming International Airport|Boscobel|JM|Jamaica|18.4041|-76.9698
OCS|Corisco International Airport|Corisco Island|GQ|Equatorial Guinea|0.9109|9.3303
ODB|Córdoba Airport|Córdoba|ES|Spain|37.8420|-4.8489
ODE|Odense Hans Christian Andersen Airport|Odense|DK|Denmark|55.4753|10.3272
ODS|Odesa International Airport|Odesa|UA|Ukraine|46.4272|30.6726
OEC|Oecusse Route of the Sandalwood International Airport|Oecussi-Ambeno|TL|Timor-Leste|-9.1984|124.3379
OER|Örnsköldsvik Airport|Örnsköldsvik|SE|Sweden|63.4083|18.9900
OGD|Ogden Hinckley Airport|Ogden|US|United States|41.1959|-112.0120
OGG|Kahului International Airport|Kahului|US|United States|20.8963|-156.4318
OGL|Eugene F. Correia International Airport|Ogle|GY|Guyana|6.8059|-58.1077
OGN|Yonaguni Airport|Yonaguni|JP|Japan|24.4673|122.9798
OGS|Ogdensburg International Airport|Ogdensburg|US|United States|44.6819|-75.4655
OGU|Ordu–Giresun Airport|Ordu|TR|Turkey|40.9669|38.0860
OGX|Ain Beida Airport|Ouargla|DZ|Algeria|31.9172|5.4128
OGZ|Vladikavkaz Beslan International Airport|Beslan|RU|Russia|43.2051|44.6066
OHD|Ohrid St. Paul the Apostle Airport|Ohrid|MK|North Macedonia|41.1800|20.7423
OHE|Mohe Gulian Airport|Mohe|CN|China|52.9169|122.4228
OHO|Okhotsk Airport|Okhotsk|RU|Russia|59.4101|143.0565
OHS|Suhar International Airport|Suhar|OM|Oman|24.3860|56.6254
OIM|Oshima Airport|Izu Oshima|JP|Japan|34.7820|139.3600
OIR|Okushiri Airport|Okushiri Island|JP|Japan|42.0717|139.4330
OIT|Oita Airport|Oita|JP|Japan|33.4794|131.7370
OKA|Naha International Airport|Naha|JP|Japan|26.1924|127.6398
OKC|OKC Will Rogers World Airport|Oklahoma City|US|United States|35.3934|-97.5982
OKD|Sapporo Okadama Airport|Sapporo|JP|Japan|43.1174|141.3813
OKE|Okinoerabu Airport|Wadomari|JP|Japan|27.4316|128.7056
OKI|Oki Global Geopark Airport|Okinoshima|JP|Japan|36.1784|133.3236
OKJ|Okayama Momotaro Airport|Okayama|JP|Japan|34.7569|133.8550
OKL|Oksibil Airport|Oksibil|ID|Indonesia|-4.9071|140.6277
OKY|Oakey Army Aviation Centre|Oakey Army Aviation Centre|AU|Australia|-27.4093|151.7367
OLA|Ørland Airport|Ørland|NO|Norway|63.6989|9.6040
OLB|Olbia Costa Smeralda Airport|Olbia (SS)|IT|Italy|40.8990|9.5185
OLF|L M Clayton Airport|Wolf Point|US|United States|48.0945|-105.5750
OLM|Olympia Regional Airport|Olympia|US|United States|46.9694|-122.9030
OLZ|Olyokminsk Airport|Olyokminsk|RU|Russia|60.4018|120.4761
OMA|Eppley Airfield|Omaha|US|United States|41.3032|-95.8941
OMD|Oranjemund Airport|Oranjemund|NA|Namibia|-28.5853|16.4464
OME|Nome Airport|Nome|US|United States|64.5122|-165.4450
OMH|Urmia Airport|Urmia|IR|Iran|37.6681|45.0687
OMN|Zomin Airport|Zomin|UZ|Uzbekistan|40.0140|68.4110
OMO|Mostar International Airport|Mostar|BA|Bosnia and Herzegovina|43.2825|17.8461
OMR|Oradea International Airport|Oradea|RO|Romania|47.0253|21.9025
OMS|Omsk Central Airport|Omsk|RU|Russia|54.9631|73.3124
OND|Ondangwa Airport|Ondangwa|NA|Namibia|-17.8782|15.9526
ONJ|Odate Noshiro Airport|Kitaakita|JP|Japan|40.1919|140.3710
ONQ|Zonguldak Çaycuma Airport|Zonguldak|TR|Turkey|41.5064|32.0886
ONT|Ontario International Airport|Ontario|US|United States|34.0560|-117.6010
ONX|Enrique Adolfo Jimenez Airport|Colón|PA|Panama|9.3566|-79.8674
OOL|Gold Coast Airport|Gold Coast|AU|Australia|-28.1660|153.5066
OOM|Cooma Snowy Mountains Airport|Cooma|AU|Australia|-36.3004|148.9724
OPF|Miami-Opa Locka Executive Airport|Miami|US|United States|25.9070|-80.2784
OPO|Francisco de Sá Carneiro Airport|Porto|PT|Portugal|41.2481|-8.6814
OPU|Balimo Airport|Balimo|PG|Papua New Guinea|-8.0500|142.9330
ORB|Örebro Airport|Örebro|SE|Sweden|59.2237|15.0380
ORD|Chicago O'Hare International Airport|Chicago|US|United States|41.9786|-87.9048
ORF|Norfolk International Airport|Norfolk|US|United States|36.8953|-76.2010
ORH|Worcester Regional Airport|Worcester|US|United States|42.2673|-71.8757
ORK|Cork International Airport|Cork|IE|Ireland|51.8413|-8.4911
ORN|Oran Es-Sénia (Ahmed Ben Bella) International Airport|Es-Sénia|DZ|Algeria|35.6206|-0.6225
ORT|Northway Airport|Northway|US|United States|62.9613|-141.9290
ORU|Juan Mendoza International Airport|Oruro|BO|Bolivia|-17.9562|-67.0758
ORY|Paris-Orly Airport|Paris|FR|France|48.7295|2.3590
OSD|Åre Östersund Airport|Östersund|SE|Sweden|63.1935|14.5042
OSI|Osijek Airport|Osijek(Klisa)|HR|Croatia|45.4624|18.8113
OSL|Oslo Airport|Oslo|NO|Norway|60.1939|11.1004
OSM|Mosul International Airport|Mosul|IQ|Iraq|36.3058|43.1474
OSR|Leoš Janáček Airport Ostrava|Mošnov|CZ|Czech Republic|49.6963|18.1111
OSS|Osh International Airport|Osh|KG|Kyrgyzstan|40.6090|72.7933
OST|Ostend-Bruges International Airport|Oostende|BE|Belgium|51.1998|2.8747
OSW|Orsk Airport|Orsk|RU|Russia|51.0725|58.5956
OTH|Southwest Oregon Regional Airport|North Bend|US|United States|43.4171|-124.2460
OTP|Bucharest Henri Coandă International Airport|Otopeni|RO|Romania|44.5718|26.1033
OTZ|Ralph Wien Memorial Airport|Kotzebue|US|United States|66.8847|-162.5990
OUA|Ouagadougou Thomas Sankara International Airport|Ouagadougou|BF|Burkina Faso|12.3532|-1.5124
OUD|Oujda Angads Airport|Ahl Angad|MA|Morocco|34.7896|-1.9260
OUL|Oulu Airport|Oulu / Oulunsalo|FI|Finland|64.9301|25.3546
OUZ|Tazadit Airport|Zouérate|MR|Mauritania|22.7573|-12.4822
OVB|Novosibirsk Tolmachevo Airport|Novosibirsk|RU|Russia|55.0198|82.6187
OVD|Asturias Airport|Ranón|ES|Spain|43.5636|-6.0346
OVS|Sovetskiy Airport|Sovetskiy|RU|Russia|61.3266|63.6019
OWB|Owensboro Daviess County Airport|Owensboro|US|United States|37.7401|-87.1668
OXB|Osvaldo Vieira International Airport|Bissau|GW|Guinea-Bissau|11.8943|-15.6536
OYE|Oyem Airport|Oyem|GA|Gabon|1.5431|11.5814
OZC|Labo Airport|Ozamiz|PH|Philippines|8.1785|123.8420
OZG|Zagora Airport|Zagora|MA|Morocco|30.2658|-5.8608
OZZ|Ouarzazate International Airport|Ouarzazate|MA|Morocco|30.9391|-6.9094
PAB|Bilaspur Airport|Bilaspur|IN|India|21.9884|82.1110
PAC|Marcos A. Gelabert International Airport|Albrook|PA|Panama|8.9733|-79.5556
PAD|Paderborn Lippstadt Airport|Büren|DE|Germany|51.6125|8.6175
PAE|Seattle Paine Field International Airport|Everett|US|United States|47.9063|-122.2820
PAG|Pagadian Airport|Pagadian|PH|Philippines|7.8256|123.4596
PAH|Barkley Regional Airport|Paducah|US|United States|37.0608|-88.7738
PAP|Toussaint Louverture International Airport|Port-au-Prince|HT|Haiti|18.5800|-72.2926
PAT|Jay Prakash Narayan Airport|Patna|IN|India|25.5913|85.0880
PAV|Paulo Afonso Airport|Paulo Afonso|BR|Brazil|-9.4009|-38.2506
PAZ|El Tajín National Airport|Poza Rica|MX|Mexico|20.6027|-97.4608
PBC|Hermanos Serdán International Airport|Puebla|MX|Mexico|19.1585|-98.3716
PBD|Porbandar Airport|Porbandar|IN|India|21.6495|69.6564
PBG|Plattsburgh International Airport|Plattsburgh|US|United States|44.6509|-73.4681
PBH|Paro International Airport|Paro|BT|Bhutan|27.4032|89.4246
PBM|Johan Adolf Pengel International Airport|Paramaribo|SR|Suriname|5.4528|-55.1878
PBO|Paraburdoo Airport|Paraburdoo|AU|Australia|-23.1711|117.7450
PBR|Puerto Barrios Airport|Puerto Barrios|GT|Guatemala|15.7309|-88.5838
PBU|Putao Airport|Putao|MM|Myanmar|27.3299|97.4263
PCL|Cap FAP David Abenzur Rengifo International Airport|Pucallpa|PE|Peru|-8.3781|-74.5745
PCP|Principe Airport|São Tomé & Príncipe|ST|São Tomé and Principe|1.6612|7.4111
PCR|German Olano Airport|Puerto Carreño|CO|Colombia|6.1847|-67.4932
PDA|Obando Cesar Gaviria Trujillo Airport|Puerto Inírida|CO|Colombia|3.8535|-67.9062
PDG|Minangkabau International Airport|Padang (Katapiang)|ID|Indonesia|-0.7860|100.2804
PDK|DeKalb Peachtree Airport|Atlanta|US|United States|33.8763|-84.3021
PDL|João Paulo II Airport|Ponta Delgada|PT|Portugal|37.7412|-25.6979
PDO|Pendopo Airport|Talang Gudang-Sumatra Island|ID|Indonesia|-3.2861|103.8800
PDP|Capitan Corbeta CA Curbelo International Airport|Punta del Este|UY|Uruguay|-34.8551|-55.0943
PDS|Piedras Negras International Airport|Piedras Negras|MX|Mexico|28.6279|-100.5352
PDT|Eastern Oregon Regional Airport at Pendleton|Pendleton|US|United States|45.6951|-118.8410
PDV|Plovdiv International Airport|Plovdiv|BG|Bulgaria|42.0678|24.8508
PDX|Portland International Airport|Portland|US|United States|45.5887|-122.5980
PED|Pardubice Airport|Pardubice|CZ|Czech Republic|50.0150|15.7398
PEE|Perm International Airport|Perm|RU|Russia|57.9145|56.0212
PEG|Perugia San Francesco d'Assisi – Umbria International Airport|Perugia (PG)|IT|Italy|43.0959|12.5132
PEI|Matecaña International Airport|Pereira|CO|Colombia|4.8127|-75.7395
PEK|Beijing Capital International Airport|Beijing|CN|China|40.0773|116.5967
PEM|Padre Aldamiz International Airport|Puerto Maldonado|PE|Peru|-12.6136|-69.2286
PEN|Penang International Airport|Penang|MY|Malaysia|5.2963|100.2762
PER|Perth International Airport|Perth|AU|Australia|-31.9403|115.9670
PES|Petrozavodsk Airport|Petrozavodsk|RU|Russia|61.8852|34.1547
PET|João Simões Lopes Neto International Airport|Pelotas|BR|Brazil|-31.7172|-52.3278
PEV|Pécs-Pogány International Airport|Pécs|HU|Hungary|45.9889|18.2420
PEW|Bacha Khan International Airport|Peshawar|PK|Pakistan|33.9939|71.5146
PEX|Pechora Airport|Pechora|RU|Russia|65.1211|57.1308
PEZ|Penza Airport|Penza|RU|Russia|53.1106|45.0211
PFB|Lauro Kurtz Airport|Passo Fundo|BR|Brazil|-28.2440|-52.3278
PFO|Paphos International Airport|Paphos|CY|Cyprus|34.7180|32.4857
PGA|Page Municipal Airport|Page|US|United States|36.9242|-111.4477
PGD|Punta Gorda Airport|Punta Gorda|US|United States|26.9202|-81.9905
PGF|Perpignan-Rivesaltes (Llabanère) Airport|Perpignan/Rivesaltes|FR|France|42.7404|2.8707
PGH|Pantnagar Airport|Pantnagar|IN|India|29.0334|79.4737
PGK|Depati Amir Airport|Pangkal Pinang|ID|Indonesia|-2.1622|106.1390
PGU|Persian Gulf International Airport|Khiyaroo|IR|Iran|27.3796|52.7377
PGV|Pitt-Greenville Airport|Greenville|US|United States|35.6355|-77.3843
PGZ|Ponta Grossa Airport - Comandante Antonio Amilton Beraldo|Ponta Grossa|BR|Brazil|-25.1845|-50.1438
PHB|Parnaíba - Prefeito Doutor João Silva Filho International Airport|Parnaíba|BR|Brazil|-2.8937|-41.7320
PHC|Port Harcourt International Airport|Port Harcourt|NG|Nigeria|5.0155|6.9496
PHE|Port Hedland International Airport|Port Hedland|AU|Australia|-20.3828|118.6298
PHF|Newport News Williamsburg International Airport|Newport News|US|United States|37.1319|-76.4930
PHG|Port Harcourt City Airport / Port Harcourt Air Force Base|Port Harcourt|NG|Nigeria|4.8461|7.0214
PHH|Pokhara International Airport|Pokhara|NP|Nepal|28.1838|84.0147
PHL|Philadelphia International Airport|Philadelphia|US|United States|39.8719|-75.2411
PHS|Phitsanulok Airport|Phitsanulok|TH|Thailand|16.7829|100.2790
PHW|Hendrik Van Eck Airport|Phalaborwa|ZA|South Africa|-23.9372|31.1554
PHX|Phoenix Sky Harbor International Airport|Phoenix|US|United States|33.4353|-112.0059
PHY|Phetchabun Airport|Phetchabun Airport|TH|Thailand|16.6760|101.1950
PIA|General Wayne A. Downing Peoria International Airport|Peoria|US|United States|40.6638|-89.6926
PIB|Hattiesburg Laurel Regional Airport|Moselle|US|United States|31.4671|-89.3371
PIE|St. Petersburg Clearwater International Airport|Pinellas Park|US|United States|27.9102|-82.6874
PIH|Pocatello Regional Airport|Pocatello|US|United States|42.9098|-112.5960
PIK|Glasgow Prestwick Airport|Prestwick, South Ayrshire|GB|United Kingdom|55.5015|-4.5772
PIO|Captain Renán Elías Olivera International Airport|Pisco|PE|Peru|-13.7449|-76.2203
PIR|Pierre Regional Airport|Pierre|US|United States|44.3827|-100.2860
PIS|Poitiers-Biard Airport|Poitiers/Biard|FR|France|46.5877|0.3067
PIT|Pittsburgh International Airport|Pittsburgh|US|United States|40.4915|-80.2329
PIU|PAF Captain Guillermo Concha Iberico International Airport|Piura|PE|Peru|-5.2058|-80.6164
PIX|Pico Airport|Pico Island|PT|Portugal|38.5543|-28.4413
PIZ|Point Lay LRRS Airport|Point Lay|US|United States|69.7329|-163.0050
PJM|Puerto Jimenez Airport|Puerto Jimenez|CR|Costa Rica|8.5333|-83.3000
PKB|Mid Ohio Valley Regional Airport|Parkersburg (Williamstown)|US|United States|39.3451|-81.4392
PKC|Yelizovo Airport|Petropavlovsk-Kamchatsky|RU|Russia|53.1687|158.4511
PKE|Parkes Airport|Parkes|AU|Australia|-33.1314|148.2390
PKR|Pokhara Domestic Airport|Pokhara|NP|Nepal|28.2006|83.9812
PKU|Sultan Syarif Kasim II International Airport / Roesmin Nurjadin AFB|Pekanbaru|ID|Indonesia|0.4586|101.4443
PKV|Princess Olga Pskov International Airport|Pskov|RU|Russia|57.7813|28.3938
PKX|Beijing Daxing International Airport|Beijing|CN|China|39.5013|116.4140
PKY|Tjilik Riwut Airport|Palangkaraya|ID|Indonesia|-2.2271|113.9434
PKZ|Pakse International Airport|Pakse|LA|Laos|15.1340|105.7799
PLJ|Placencia Airport|Placencia|BZ|Belize|16.5370|-88.3615
PLM|Sultan Mahmud Badaruddin II Airport|Palembang|ID|Indonesia|-2.8977|104.6981
PLN|Pellston Regional Airport of Emmet County Airport|Pellston|US|United States|45.5709|-84.7967
PLO|Port Lincoln Airport|Port Lincoln|AU|Australia|-34.6053|135.8800
PLQ|Palanga International Airport|Palanga|LT|Lithuania|55.9732|21.0939
PLS|Providenciales International Airport|Providenciales|TC|Turks and Caicos Islands|21.7737|-72.2683
PLW|Mutiara - SIS Al-Jufrie Airport|Palu|ID|Indonesia|-0.9165|119.9086
PLX|Semei International Airport|Semey|KZ|Kazakhstan|50.3513|80.2344
PLZ|Chief Dawid Stuurman International Airport|Gqeberha (Port Elizabeth)|ZA|South Africa|-33.9897|25.6174
PMC|El Tepual International Airport|Puerto Montt|CL|Chile|-41.4431|-73.0941
PMF|Parma Airport|Parma (PR)|IT|Italy|44.8264|10.2971
PMG|Ponta Porã Airport|Ponta Porã|BR|Brazil|-22.5496|-55.7026
PMI|Palma de Mallorca Airport|Palma de Mallorca|ES|Spain|39.5517|2.7388
PMO|Falcone–Borsellino Airport|Palermo|IT|Italy|38.1760|13.0910
PMQ|Perito Moreno Jalil Hamer Airport|Perito Moreno|AR|Argentina|-46.5379|-70.9787
PMR|Palmerston North Airport|Palmerston North|NZ|New Zealand|-40.3206|175.6170
PMV|Del Caribe Santiago Mariño International Airport|Isla Margarita|VE|Venezuela|10.9126|-63.9666
PMW|Brigadeiro Lysias Rodrigues Airport|Palmas|BR|Brazil|-10.2915|-48.3570
PMY|El Tehuelche Airport|Puerto Madryn|AR|Argentina|-42.7592|-65.1027
PNA|Pamplona Airport|Pamplona|ES|Spain|42.7700|-1.6463
PNH|Phnom Penh International Airport|Phnom Penh (Pou Senchey)|KH|Cambodia|11.5472|104.8447
PNI|Pohnpei International Airport|Pohnpei Island|FM|Micronesia|6.9851|158.2099
PNK|Supadio International Airport|Pontianak|ID|Indonesia|-0.1523|109.4045
PNL|Pantelleria Airport|Pantelleria (TP)|IT|Italy|36.8165|11.9689
PNP|Girua Airport|Popondetta|PG|Papua New Guinea|-8.8045|148.3090
PNQ|Pune International Airport|Pune|IN|India|18.5821|73.9197
PNR|Antonio Agostinho-Neto International Airport|Pointe Noire|CG|Republic of the Congo|-4.8160|11.8866
PNS|Pensacola International Airport|Pensacola|US|United States|30.4727|-87.1866
PNT|Lieutenant Julio Gallardo Airport|Puerto Natales|CL|Chile|-51.6707|-72.5291
PNY|Pondicherry Airport|Puducherry (Pondicherry)|IN|India|11.9680|79.8120
PNZ|Senador Nilo Coelho Airport|Petrolina|BR|Brazil|-9.3624|-40.5691
POA|Porto Alegre-Salgado Filho International Airport|Porto Alegre|BR|Brazil|-29.9940|-51.1675
POG|Port Gentil International Airport|Port Gentil|GA|Gabon|-0.7117|8.7544
POL|Pemba Airport|Pemba|MZ|Mozambique|-12.9933|40.5249
POM|Port Moresby Jacksons International Airport|Port Moresby|PG|Papua New Guinea|-9.4434|147.2200
POP|Gregorio Luperon International Airport|Puerto Plata|DO|Dominican Republic|19.7579|-70.5700
POR|Pori Airport|Pori|FI|Finland|61.4617|21.8000
POS|Piarco International Airport|Port of Spain|TT|Trinidad and Tobago|10.5953|-61.3376
POZ|Poznań-Ławica Airport|Poznań|PL|Poland|52.4216|16.8234
PPB|Presidente Prudente Airport|Presidente Prudente|BR|Brazil|-22.1751|-51.4246
PPG|Pago Pago International Airport|Pago Pago|AS|American Samoa|-14.3310|-170.7100
PPK|Petropavl International Airport|Petropavl|KZ|Kazakhstan|54.7756|69.1874
PPN|Guillermo León Valencia Airport|Popayán|CO|Colombia|2.4544|-76.6093
PPP|Proserpine Whitsunday Coast Airport|Proserpine|AU|Australia|-20.4944|148.5536
PPS|Puerto Princesa International Airport / PAF Antonio Bautista Air Base|Puerto Princesa|PH|Philippines|9.7420|118.7591
PPT|Fa'a'ā International Airport|Papeete|PF|French Polynesia|-17.5535|-149.6069
PQC|Phú Quốc International Airport|Phu Quoc Island|VN|Vietnam|10.1698|103.9935
PQI|Presque Isle International Airport|Presque Isle|US|United States|46.6890|-68.0448
PQQ|Port Macquarie Airport|Port Macquarie|AU|Australia|-31.4358|152.8630
PRA|General Urquiza Airport|Parana|AR|Argentina|-31.7948|-60.4804
PRC|Prescott Regional Airport - Ernest A. Love Field|Prescott|US|United States|34.6535|-112.4199
PRG|Václav Havel Airport Prague|Prague|CZ|Czech Republic|50.1009|14.2599
PRI|Praslin Island Airport|Praslin Island|SC|Seychelles|-4.3193|55.6916
PRM|Portimão Airport|Portimão|PT|Portugal|37.1493|-8.5840
PRN|Priština Adem Jashari International Airport|Prishtina|XK|Kosovo|42.5728|21.0358
PSA|Pisa International Airport|Pisa (PI)|IT|Italy|43.6839|10.3927
PSC|Tri Cities Airport|Pasco|US|United States|46.2647|-119.1190
PSD|Port Said International Airport|Port Said|EG|Egypt|31.2793|32.2406
PSE|Mercedita International Airport|Ponce|PR|Puerto Rico|18.0083|-66.5630
PSG|Petersburg James A Johnson Airport|Petersburg|US|United States|56.8017|-132.9450
PSM|Portsmouth International Airport at Pease|Portsmouth|US|United States|43.0779|-70.8233
PSO|Antonio Nariño Airport|Chachagüí|CO|Colombia|1.3967|-77.2909
PSP|Palm Springs International Airport|Palm Springs|US|United States|33.8297|-116.5070
PSR|Abruzzo Airport|Pescara|IT|Italy|42.4311|14.1830
PSS|Libertador Gral D Jose De San Martin Airport|Posadas|AR|Argentina|-27.3858|-55.9707
PSU|Pangsuma Airport|Putussibau-Borneo Island|ID|Indonesia|0.8346|112.9402
PSZ|Capitán Av. Salvador Ogaya G. airport|Puerto Suárez|BO|Bolivia|-18.9753|-57.8206
PTG|Polokwane International Airport|Polokwane|ZA|South Africa|-23.8453|29.4586
PTH|Port Heiden Airport|Port Heiden|US|United States|56.9579|-158.6302
PTJ|Portland Airport|Portland Airport|AU|Australia|-38.3181|141.4710
PTP|Maryse Condé International Airport|Pointe-à-Pitre|GP|Guadeloupe|16.2654|-61.5328
PTU|Platinum Airport|Platinum|US|United States|59.0177|-161.8279
PTY|Tocumen International Airport|Tocumen|PA|Panama|9.0714|-79.3835
PUB|Pueblo Memorial Airport|Pueblo|US|United States|38.2891|-104.4970
PUD|Puerto Deseado Airport|Puerto Deseado|AR|Argentina|-47.7353|-65.9041
PUF|Pau Pyrénées Airport|Pau/Pyrénées (Uzein)|FR|France|43.3800|-0.4186
PUG|Port Augusta Airport|Port Augusta Airport|AU|Australia|-32.5069|137.7170
PUJ|Punta Cana International Airport|Punta Cana|DO|Dominican Republic|18.5671|-68.3646
PUQ|President Carlos Ibáñez International Airport|Punta Arenas|CL|Chile|-53.0026|-70.8546
PUS|Gimhae International Airport|Busan|KR|South Korea|35.1795|128.9380
PUU|Tres De Mayo Airport|Puerto Asís|CO|Colombia|0.5052|-76.5008
PUW|Pullman-Moscow Regional Airport|Pullman|US|United States|46.7416|-117.1116
PUY|Pula Airport|Pula|HR|Croatia|44.8935|13.9222
PUZ|Puerto Cabezas Airport|Puerto Cabezas|NI|Nicaragua|14.0472|-83.3867
PVA|El Embrujo Airport|Providencia|CO|Colombia|13.3575|-81.3580
PVD|Rhode Island T. F. Green International Airport|Providence/Warwick|US|United States|41.7250|-71.4257
PVG|Shanghai Pudong International Airport|Shanghai|CN|China|31.1434|121.8050
PVH|Governador Jorge Teixeira de Oliveira International Airport|Porto Velho|BR|Brazil|-8.7085|-63.9023
PVK|Aktion National Airport|Preveza|GR|Greece|38.9255|20.7653
PVR|Puerto Vallarta International Airport|Puerto Vallarta|MX|Mexico|20.6799|-105.2544
PVU|Provo Municipal Airport|Provo|US|United States|40.2189|-111.7224
PWE|Pevek Airport|Apapelgino|RU|Russia|69.7833|170.5970
PWM|Portland International Jetport|Portland|US|United States|43.6462|-70.3093
PWQ|Pavlodar International Airport|Pavlodar|KZ|Kazakhstan|52.1950|77.0731
PXM|Puerto Escondido International Airport|Puerto Escondido|MX|Mexico|15.8768|-97.0891
PXO|Porto Santo Airport|Vila Baleira|PT|Portugal|33.0734|-16.3500
PXR|Surin Airport|Surin|TH|Thailand|14.8683|103.4980
PXU|Pleiku Airport|Pleiku|VN|Vietnam|14.0045|108.0170
PYJ|Polyarny Airport|Yakutia|RU|Russia|66.4004|112.0300
PYK|Payam International Airport|Karaj|IR|Iran|35.7761|50.8267
PZB|Pietermaritzburg Airport|Pietermaritzburg|ZA|South Africa|-29.6490|30.3987
PZH|Zhob Airport|Fort Sandeman|PK|Pakistan|31.3584|69.4636
PZI|Panzhihua Bao'anying Airport|Panzhihua (Renhe)|CN|China|26.5400|101.7985
PZO|General Manuel Carlos Piar International Airport|Guyana City|VE|Venezuela|8.2885|-62.7604
PZU|Port Sudan New International Airport|Port Sudan|SD|Sudan|19.4346|37.2341
QBC|Bella Coola Airport|Bella Coola|CA|Canada|52.3875|-126.5960
QOW|Sam Mbakwe International Cargo Airport|Owerri|NG|Nigeria|5.4271|7.2060
QRO|Querétaro Intercontinental Airport|Querétaro|MX|Mexico|20.6188|-100.1864
QRW|Warri Airport|Okpe|NG|Nigeria|5.5982|5.8187
QSF|Ain Arnat Airport|Sétif|DZ|Algeria|36.1785|5.3299
QSR|Salerno Costa d'Amalfi Airport|Salerno|IT|Italy|40.6204|14.9113
QSZ|Shache Airport|Shache|CN|China|38.2454|77.0561
QUO|Akwa Ibom International Airport|Uyo|NG|Nigeria|4.8725|8.0930
RAB|Tokua Airport|Kokopo|PG|Papua New Guinea|-4.3405|152.3800
RAE|Arar Domestic Airport|Arar|SA|Saudi Arabia|30.9066|41.1382
RAH|Rafha Domestic Airport|Rafha|SA|Saudi Arabia|29.6264|43.4906
RAI|Nelson Mandela International Airport|Praia|CV|Cape Verde|14.9411|-23.4847
RAK|Marrakesh Menara Airport|Marrakesh|MA|Morocco|31.6048|-8.0358
RAO|Leite Lopes Airport|Ribeirão Preto|BR|Brazil|-21.1343|-47.7741
RAP|Rapid City Regional Airport|Rapid City|US|United States|44.0453|-103.0570
RAR|Rarotonga International Airport|Avarua|CK|Cook Islands|-21.2027|-159.8060
RAS|Sardar-e-Jangal Airport|Rasht|IR|Iran|37.3233|49.6178
RBA|Rabat-Salé Airport|Rabat|MA|Morocco|34.0515|-6.7515
RBR|Rio Branco-Plácido de Castro International Airport|Rio Branco|BR|Brazil|-9.8690|-67.8940
RBY|Ruby Airport|Ruby|US|United States|64.7272|-155.4700
RCB|Richards Bay Airport|Richards Bay|ZA|South Africa|-28.7410|32.0921
RCH|Almirante Padilla Airport|Riohacha|CO|Colombia|11.5262|-72.9260
RDD|Redding Municipal Airport|Redding|US|United States|40.5090|-122.2930
RDM|Roberts Field|Redmond|US|United States|44.2541|-121.1500
RDO|Warsaw Radom Airport|Radom|PL|Poland|51.3894|21.2147
RDP|Kazi Nazrul Islam Airport|Durgapur|IN|India|23.6225|87.2430
RDU|Raleigh-Durham International Airport|Raleigh/Durham|US|United States|35.8787|-78.7873
RDZ|Rodez–Aveyron Airport|Rodez/Marcillac|FR|France|44.4079|2.4827
REC|Recife/Guararapes - Gilberto Freyre International Airport|Recife|BR|Brazil|-8.1275|-34.9230
REG|Reggio Calabria Airport|Reggio Calabria|IT|Italy|38.0712|15.6516
REL|Almirante Marco Andres Zar Airport|Rawson|AR|Argentina|-43.2105|-65.2703
REN|Orenburg Central Airport|Orenburg|RU|Russia|51.7927|55.4572
RER|Retalhuleu Airport|Retalhuleu|GT|Guatemala|14.5214|-91.6970
RES|Resistencia International Airport|Resistencia|AR|Argentina|-27.4499|-59.0561
REU|Reus Airport|Reus|ES|Spain|41.1475|1.1684
REW|Rewa Airport, Chorhata, REWA|Rewa|IN|India|24.5034|81.2203
REX|General Lucio Blanco International Airport|Reynosa|MX|Mexico|26.0089|-98.2285
RFD|Chicago Rockford International Airport|Chicago/Rockford|US|United States|42.1954|-89.0972
RFP|Raiatea Airport|Uturoa|PF|French Polynesia|-16.7229|-151.4660
RGA|Gobernador Ramón Trejo Noel International Airport|Rio Grande|AR|Argentina|-53.7777|-67.7494
RGI|Rangiroa Airport|Rangiroa Airport|PF|French Polynesia|-14.9543|-147.6610
RGL|Piloto Civil Norberto Fernández International Airport|Rio Gallegos|AR|Argentina|-51.6088|-69.3089
RGN|Yangon International Airport|Yangon|MM|Myanmar|16.9073|96.1332
RGO|Orang (Chongjin) Airport|Hoemun-ri|KP|North Korea|41.4285|129.6476
RHD|Termas de Río Hondo international Airport|Termas de Río Hondo|AR|Argentina|-27.4966|-64.9360
RHI|Rhinelander Oneida County Airport|Rhinelander|US|United States|45.6312|-89.4675
RHO|Rhodes International Airport "Diagoras"|Rhodes|GR|Greece|36.4054|28.0862
RIA|Santa Maria Airport|Santa Maria|BR|Brazil|-29.7114|-53.6882
RIB|Capitán Av. Selin Zeitun Lopez Airport|Riberalta|BO|Bolivia|-11.0094|-66.0755
RIC|Richmond International Airport|Richmond|US|United States|37.5052|-77.3197
RIS|Rishiri Airport|Rishiri|JP|Japan|45.2420|141.1860
RIW|Central Wyoming Regional Airport|Riverton|US|United States|43.0642|-108.4600
RIX|Riga International Airport|Riga|LV|Latvia|56.9208|23.9707
RIY|Riyan International Airport|Mukalla(Riyan)|YE|Yemen|14.6622|49.3753
RIZ|Rizhao Shanzihe Airport|Rizhao (Donggang)|CN|China|35.4050|119.3244
RJA|Rajahmundry Airport|Madhurapudi|IN|India|17.1058|81.8132
RJH|Shah Makhdum Airport|Rajshahi|BD|Bangladesh|24.4372|88.6165
RJK|Rijeka Airport|Rijeka(Omišalj)|HR|Croatia|45.2164|14.5709
RJL|Logroño-Agoncillo Airport|Logroño|ES|Spain|42.4610|-2.3222
RJN|Rafsanjan Airport|Rafsanjan|IR|Iran|30.2983|56.0490
RKD|Knox County Regional Airport|Rockland|US|United States|44.0601|-69.0992
RKE|Copenhagen Roskilde Airport|Roskilde|DK|Denmark|55.5856|12.1314
RKS|Southwest Wyoming Regional Airport|Rock Springs|US|United States|41.5942|-109.0650
RKT|Ras Al Khaimah International Airport|Ras Al Khaimah|AE|United Arab Emirates|25.6135|55.9388
RKV|Reykjavík Domestic Airport|Reykjavík|IS|Iceland|64.1287|-21.9376
RKZ|Xigaze Peace Airport / Shigatse Air Base|Xigazê (Samzhubzê)|CN|China|29.3509|89.2992
RLG|Rostock-Laage Airport|Laage|DE|Germany|53.9182|12.2783
RLK|Bayannur Tianjitai Airport|Bayannur|CN|China|40.9264|107.7409
RMA|Roma Airport|Roma|AU|Australia|-26.5450|148.7750
RMF|Marsa Alam International Airport|Marsa Alam|EG|Egypt|25.5555|34.5924
RMI|Federico Fellini International Airport|Rimini (RN)|IT|Italy|44.0200|12.6122
RML|Colombo Ratmalana International Airport|Colombo|LK|Sri Lanka|6.8216|79.8859
RMO|Chişinău International Airport|Chişinău|MD|Moldova|46.9277|28.9317
RMQ|Taichung International Airport / Ching Chuang Kang Air Base|Taichung (Qingshui)|TW|Taiwan|24.2647|120.6210
RMU|Region of Murcia International Airport|Corvera|ES|Spain|37.8029|-1.1249
RMZ|Tobolsk Remezov Airport|Tobolsk|RU|Russia|58.0597|68.3480
RNB|Ronneby Airport|Ronneby|SE|Sweden|56.2667|15.2650
RNJ|Yoron Airport|Yoron|JP|Japan|27.0438|128.4016
RNN|Bornholm Airport|Rønne|DK|Denmark|55.0633|14.7596
RNO|Reno Tahoe International Airport|Reno|US|United States|39.4991|-119.7680
RNS|Rennes-Saint-Jacques Airport|Saint-Jacques-de-la-Lande, Ille-et-Vilaine|FR|France|48.0695|-1.7348
ROA|Roanoke–Blacksburg Regional Airport|Roanoke|US|United States|37.3255|-79.9754
ROB|Roberts International Airport|Monrovia|LR|Liberia|6.2338|-10.3623
ROC|Frederick Douglass Greater Rochester International Airport|Rochester|US|United States|43.1189|-77.6724
ROI|Roi Et Airport|Roi Et|TH|Thailand|16.1168|103.7740
ROK|Rockhampton Airport|Rockhampton|AU|Australia|-23.3800|150.4754
ROO|Maestro Marinho Franco Airport|Rondonópolis|BR|Brazil|-16.5843|-54.7248
ROP|Rota International Airport|Rota Island|MP|Northern Mariana Islands|14.1733|145.2411
ROR|Roman Tmetuchl International Airport|Babelthuap Island|PW|Palau|7.3670|134.5441
ROS|Rosario Islas Malvinas International Airport|Rosario|AR|Argentina|-32.9036|-60.7850
ROT|Rotorua Regional Airport|Rotorua|NZ|New Zealand|-38.1092|176.3170
ROV|Platov International Airport|Rostov-on-Don|RU|Russia|47.4939|39.9247
ROW|Roswell Air Center Airport|Roswell|US|United States|33.3016|-104.5310
RPR|Swami Vivekananda Airport|Raipur|IN|India|21.1804|81.7388
RQA|Ruoqiang Loulan Airport|Ruoqiang Town|CN|China|38.9747|88.0083
        """.trimIndent(),
        """
RRG|Sir Charles Gaetan Duval Airport|Port Mathurin|MU|Mauritius|-19.7577|63.3610
RRS|Røros Airport|Røros|NO|Norway|62.5784|11.3423
RSA|Santa Rosa Airport|Santa Rosa|AR|Argentina|-36.5883|-64.2757
RSD|Rock Sound International Airport|Rock Sound|BS|Bahamas|24.8916|-76.1776
RSI|Red Sea International Airport|Hanak|SA|Saudi Arabia|25.6280|37.0889
RST|Rochester International Airport|Rochester|US|United States|43.9083|-92.5000
RSU|Yeosu Airport|Yeosu|KR|South Korea|34.8423|127.6170
RSW|Southwest Florida International Airport|Fort Myers|US|United States|26.5347|-81.7528
RTB|Juan Manuel Gálvez International Airport|Coxen Hole|HN|Honduras|16.3168|-86.5230
RTM|Rotterdam The Hague Airport|Rotterdam|NL|Netherlands|51.9569|4.4372
RUA|Arua Airport|Arua|UG|Uganda|3.0492|30.9117
RUH|King Khalid International Airport|Riyadh|SA|Saudi Arabia|24.9576|46.6988
RUN|Roland Garros Airport|Sainte-Marie|RE|Réunion|-20.8901|55.5189
RUR|Rurutu Airport|Rurutu Airport|PF|French Polynesia|-22.4336|-151.3607
RUT|Rutland - Southern Vermont Regional Airport|Rutland|US|United States|43.5294|-72.9496
RVK|Rørvik Airport, Ryum|Rørvik|NO|Norway|64.8383|11.1461
RVN|Rovaniemi Airport|Rovaniemi|FI|Finland|66.5633|25.8298
RVY|Pres. Gral. Óscar D. Gestido Binational Airport|Rivera/Santana do Livramento|UY|Uruguay|-30.9746|-55.4762
RXS|Roxas Airport|Roxas City|PH|Philippines|11.5977|122.7520
RYK|Shaikh Zaid Airport|Rahim Yar Khan|PK|Pakistan|28.3839|70.2796
RZE|Rzeszów-Jasionka Airport|Jasionka|PL|Poland|50.1098|22.0242
RZR|Ramsar Airport|Ramsar|IR|Iran|36.9070|50.6873
RZV|Rize–Artvin Airport|Rize|TR|Turkey|41.1798|40.8488
SAB|Juancho E. Yrausquin Airport|Zion's Hill|BQ|Caribbean Netherlands|17.6453|-63.2205
SAF|Santa Fe Municipal Airport|Santa Fe|US|United States|35.6171|-106.0890
SAG|Shirdi International Airport|Kakadi|IN|India|19.6892|74.3737
SAH|Sanaa International Airport|Sanaa|YE|Yemen|15.4763|44.2197
SAI|Siem Reap-Angkor International Airport|Siem Reap|KH|Cambodia|13.3697|104.2238
SAL|El Salvador International Airport Saint Óscar Arnulfo Romero y Galdámez|San Salvador (San Luis Talpa)|SV|El Salvador|13.4445|-89.0558
SAN|San Diego International Airport|San Diego|US|United States|32.7336|-117.1900
SAP|Ramón Villeda Morales International Airport|San Pedro Sula|HN|Honduras|15.4526|-87.9236
SAQ|San Andros Airport|Andros Island|BS|Bahamas|25.0538|-78.0490
SAT|San Antonio International Airport|San Antonio|US|United States|29.5337|-98.4698
SAV|Savannah Hilton Head International Airport|Savannah|US|United States|32.1266|-81.2000
SAW|Istanbul Sabiha Gökçen International Airport|Istanbul|TR|Turkey|40.8986|29.3092
SBA|Santa Barbara Municipal Airport|Santa Barbara|US|United States|34.4262|-119.8400
SBD|San Bernardino International Airport|San Bernardino|US|United States|34.0967|-117.2366
SBH|St. Jean Airport|Gustavia|BL|Saint Barthélemy|17.9044|-62.8433
SBN|South Bend International Airport|South Bend|US|United States|41.7083|-86.3169
SBP|San Luis County Regional Airport|San Luis Obispo|US|United States|35.2368|-120.6420
SBT|Sabetta International Airport|Sabetta|RU|Russia|71.2192|72.0522
SBW|Sibu Airport|Sibu|MY|Malaysia|2.2616|111.9850
SBY|Salisbury Ocean City Wicomico Regional Airport|Salisbury|US|United States|38.3405|-75.5103
SBZ|Sibiu International Airport|Sibiu|RO|Romania|45.7858|24.0867
SCC|Deadhorse Airport|Deadhorse|US|United States|70.1947|-148.4650
SCE|State College Regional Airport|State College|US|United States|40.8494|-77.8485
SCK|Stockton Metropolitan Airport|Stockton|US|United States|37.8933|-121.2381
SCL|Comodoro Arturo Merino Benítez International Airport|Santiago|CL|Chile|-33.3903|-70.7947
SCN|Saarbrücken Airport|Saarbrücken|DE|Germany|49.2145|7.1097
SCO|Aktau International Airport|Aktau|KZ|Kazakhstan|43.8601|51.0909
SCQ|Santiago-Rosalía de Castro Airport|Santiago de Compostela|ES|Spain|42.8963|-8.4151
SCR|Scandinavian Mountains Airport|Malung-Sälen|SE|Sweden|61.1651|12.8335
SCT|Socotra Airport|Mori|YE|Yemen|12.6321|53.9062
SCU|Antonio Maceo International Airport|Santiago|CU|Cuba|19.9747|-75.8355
SCV|Suceava Ștefan cel Mare International Airport|Suceava|RO|Romania|47.6875|26.3541
SCW|Syktyvkar Airport|Syktyvkar|RU|Russia|61.6470|50.8451
SDD|Lubango Mukanka International Airport|Lubango|AO|Angola|-14.9248|13.5767
SDE|Vicecomodoro Angel D. La Paz Aragonés Airport|Santiago del Estero|AR|Argentina|-27.7656|-64.3100
SDF|Louisville Muhammad Ali International Airport|Louisville|US|United States|38.1706|-85.7351
SDG|Sanandaj Airport|Sanandaj Airport|IR|Iran|35.2459|47.0092
SDJ|Sendai Airport|Natori|JP|Japan|38.1397|140.9170
SDK|Sandakan Airport|Sandakan|MY|Malaysia|5.9009|118.0590
SDL|Sundsvall-Härnösand Airport|Sundsvall/ Härnösand|SE|Sweden|62.5281|17.4439
SDP|Sand Point Airport|Sand Point|US|United States|55.3139|-160.5221
SDQ|Las Américas International Airport|Santo Domingo|DO|Dominican Republic|18.4297|-69.6689
SDR|Seve Ballesteros-Santander Airport|Santander|ES|Spain|43.4271|-3.8200
SDS|Sado Airport|Sado|JP|Japan|38.0602|138.4140
SDU|Santos Dumont Airport|Rio de Janeiro|BR|Brazil|-22.9104|-43.1628
SDW|Sindhudurg Airport|Chipi|IN|India|16.0026|73.5298
SDY|Sidney - Richland Regional Airport|Sidney|US|United States|47.7051|-104.1944
SEA|Seattle–Tacoma International Airport|Seattle|US|United States|47.4479|-122.3103
SEB|Sabha Airport|Sabha|LY|Libya|26.9925|14.4662
SEK|Srednekolymsk Airport|Srednekolymsk|RU|Russia|67.4805|153.7364
SEN|London Southend Airport|Southend-on-Sea, Essex|GB|United Kingdom|51.5706|0.6936
SEZ|Seychelles International Airport|Victoria|SC|Seychelles|-4.6743|55.5218
SFA|Sfax Thyna International Airport|Sfax|TN|Tunisia|34.7180|10.6910
SFB|Orlando Sanford International Airport|Orlando|US|United States|28.7743|-81.2346
SFG|Grand Case-l'Espérance Airport|Grand Case|MF|Saint Martin|18.1001|-63.0474
SFJ|Kangerlussuaq International Airport|Kangerlussuaq|GL|Greenland|67.0104|-50.7153
SFN|Sauce Viejo Airport|Santa Fe|AR|Argentina|-31.7117|-60.8117
SFO|San Francisco International Airport|San Francisco|US|United States|37.6198|-122.3748
SFS|Subic Bay International Airport / Naval Air Station Cubi Point|Olongapo|PH|Philippines|14.7948|120.2719
SFT|Skellefteå Airport|Skellefteå|SE|Sweden|64.6248|21.0769
SGC|Surgut International Airport|Surgut|RU|Russia|61.3405|73.4058
SGD|Sønderborg Airport|Sønderborg|DK|Denmark|54.9644|9.7917
SGF|Springfield Branson National Airport|Springfield|US|United States|37.2450|-93.3886
SGN|Tan Son Nhat International Airport|Ho Chi Minh City|VN|Vietnam|10.8188|106.6520
SGU|St George Regional Airport|St George|US|United States|37.0364|-113.5103
SHA|Shanghai Hongqiao International Airport|Shanghai|CN|China|31.1981|121.3343
SHB|Nakashibetsu Airport|Nakashibetsu|JP|Japan|43.5775|144.9600
SHD|Shenandoah Valley Regional Airport|Weyers Cave|US|United States|38.2638|-78.8964
SHE|Shenyang Taoxian International Airport|Shenyang|CN|China|41.6398|123.4837
SHI|Shimojishima Airport|Miyakojima|JP|Japan|24.8267|125.1450
SHJ|Sharjah International Airport|Sharjah|AE|United Arab Emirates|25.3286|55.5172
SHL|Shillong Airport|Shillong|IN|India|25.7036|91.9787
SHM|Nanki Shirahama Airport|Shirahama|JP|Japan|33.6622|135.3640
SHO|King Mswati III International Airport|Mpaka|SZ|Eswatini|-26.3586|31.7169
SHR|Sheridan County Airport|Sheridan|US|United States|44.7692|-106.9800
SHS|Jingzhou Shashi Airport|Jingzhou (Shashi)|CN|China|30.2928|112.4485
SHV|Shreveport Regional Airport|Shreveport|US|United States|32.4447|-93.8267
SHW|Sharurah Domestic Airport|Sharurah|SA|Saudi Arabia|17.4669|47.1214
SID|Amílcar Cabral International Airport|Espargos|CV|Cape Verde|16.7414|-22.9494
SIG|Fernando Luis Ribas Dominicci Airport|San Juan|PR|Puerto Rico|18.4568|-66.0981
SIN|Singapore Changi Airport|Singapore|SG|Singapore|1.3502|103.9940
SIP|Simferopol International Airport|Simferopol|UA|Ukraine|45.0522|33.9751
SIS|Sishen Airport|Sishen|ZA|South Africa|-27.6486|22.9993
SIT|Sitka Rocky Gutierrez Airport|Sitka|US|United States|57.0471|-135.3620
SJC|Mineta San Jose International Airport|San Jose|US|United States|37.3625|-121.9292
SJD|Los Cabos International Airport|San José del Cabo|MX|Mexico|23.1519|-109.7207
SJE|Jorge E. Gonzalez Torres Airport|San José Del Guaviare|CO|Colombia|2.5797|-72.6394
SJI|San Jose Airport|San Jose|PH|Philippines|12.3615|121.0470
SJJ|Sarajevo International Airport|Sarajevo|BA|Bosnia and Herzegovina|43.8246|18.3315
SJK|Professor Urbano Ernesto Stumpf Airport|São José Dos Campos|BR|Brazil|-23.2292|-45.8615
SJL|São Gabriel da Cachoeira Airport|São Gabriel da Cachoeira|BR|Brazil|-0.1484|-66.9855
SJO|Juan Santamaría International Airport|San José (Alajuela)|CR|Costa Rica|9.9939|-84.2088
SJP|Prof. Eribelto Manoel Reino State Airport|São José do Rio Preto|BR|Brazil|-20.8171|-49.4070
SJT|San Angelo Regional Mathis Field|San Angelo|US|United States|31.3577|-100.4960
SJU|Luis Munoz Marin International Airport|San Juan|PR|Puerto Rico|18.4394|-66.0018
SJW|Shijiazhuang Zhengding International Airport|Shijiazhuang|CN|China|38.2807|114.6970
SJZ|São Jorge Airport|Velas|PT|Portugal|38.6655|-28.1758
SKB|Robert L. Bradshaw International Airport|Basseterre|KN|Saint Kitts and Nevis|17.3108|-62.7191
SKD|Samarkand International Airport|Samarkand|UZ|Uzbekistan|39.7018|66.9815
SKG|Thessaloniki Macedonia International Airport|Thessaloniki|GR|Greece|40.5193|22.9700
SKN|Stokmarknes Airport, Skagen|Hadsel|NO|Norway|68.5788|15.0334
SKO|Sadiq Abubakar III International Airport|Sokoto|NG|Nigeria|12.9157|5.2075
SKP|Skopje International Airport|Ilinden|MK|North Macedonia|41.9581|21.6226
SKT|Sialkot International Airport|Sialkot|PK|Pakistan|32.5359|74.3646
SKX|Saransk International Airport|Saransk|RU|Russia|54.1251|45.2123
SKZ|Begum Nusrat Bhutto International Airport Sukkur|Sukkur|PK|Pakistan|27.7220|68.7917
SLA|Martín Miguel de Güemes International Airport|Salta|AR|Argentina|-24.8560|-65.4862
SLC|Salt Lake City International Airport|Salt Lake City|US|United States|40.7889|-111.9799
SLD|Sliač Airport|Sliač|SK|Slovakia|48.6378|19.1341
SLE|Salem-Willamette Valley Airport/McNary Field|Salem|US|United States|44.9095|-123.0030
SLK|Adirondack Regional Airport|Saranac Lake|US|United States|44.3869|-74.2046
SLL|Salalah International Airport|Salalah|OM|Oman|17.0387|54.0913
SLM|Salamanca Airport|Salamanca|ES|Spain|40.9521|-5.5020
SLN|Salina Municipal Airport|Salina|US|United States|38.7910|-97.6522
SLP|Ponciano Arriaga International Airport|San Luis Potosí|MX|Mexico|22.2620|-100.9357
SLU|George F. L. Charles Airport|Castries|LC|Saint Lucia|14.0202|-60.9929
SLW|Plan de Guadalupe International Airport|Saltillo|MX|Mexico|25.5379|-100.9283
SLY|Salekhard Airport|Salekhard|RU|Russia|66.5908|66.6110
SLZ|Marechal Cunha Machado International Airport|São Luís|BR|Brazil|-2.5864|-44.2350
SMA|Santa Maria Airport|Vila do Porto|PT|Portugal|36.9714|-25.1706
SMF|Sacramento International Airport|Sacramento|US|United States|38.6954|-121.5910
SMI|Samos Airport|Samos Island|GR|Greece|37.6900|26.9117
SML|Stella Maris Airport|Stella Maris|BS|Bahamas|23.5830|-75.2689
SMN|Lemhi County Airport|Salmon|US|United States|45.1222|-113.8820
SMR|Simón Bolívar International Airport|Santa Marta|CO|Colombia|11.1196|-74.2306
SMS|Sainte Marie Airport|Vohilava|MG|Madagascar|-17.0939|49.8158
SMW|Smara Airport|Smara|EH|Western Sahara (disputed territory)|26.7320|-11.6837
SMX|Santa Maria Public Airport Captain G Allan Hancock Field|Santa Maria|US|United States|34.8989|-120.4570
SNA|John Wayne Orange County International Airport|Santa Ana|US|United States|33.6751|-117.8693
SNB|Snake Bay Airport|Milikapiti|AU|Australia|-11.4177|130.6485
SNC|General Ulpiano Paez International Airport|Salinas/La Libertad|EC|Ecuador|-2.2101|-80.9851
SNE|Preguiça Airport|Preguiça|CV|Cape Verde|16.5889|-24.2841
SNN|Shannon Airport|Shannon|IE|Ireland|52.7020|-8.9248
SNO|Sakon Nakhon Airport|Sakon Nakhon Airport|TH|Thailand|17.1951|104.1190
SNP|St Paul Island Airport|St Paul Island|US|United States|57.1663|-170.2226
SNU|Abel Santamaria International Airport|Santa Clara|CU|Cuba|22.4922|-79.9431
SNV|Santa Elena de Uairén Airport|Santa Elena de Uairén|VE|Venezuela|4.5547|-61.1452
SNW|Thandwe Airport|Thandwe|MM|Myanmar|18.4607|94.3001
SOB|Hévíz–Balaton Airport|Sármellék|HU|Hungary|46.6864|17.1591
SOC|Adisoemarmo International Airport|Surakarta|ID|Indonesia|-7.5160|110.7575
SOF|Sofia Airport|Sofia|BG|Bulgaria|42.6964|23.4177
SOJ|Sørkjosen Airport|Sørkjosen|NO|Norway|69.7868|20.9594
SOM|San Tomé Airport|El Tigre|VE|Venezuela|8.9451|-64.1511
SON|Santo Pekoa International Airport|Luganville|VU|Vanuatu|-15.5050|167.2200
SOQ|Domine Eduard Osok Airport|Sorong|ID|Indonesia|-0.8940|131.2870
SOU|Southampton Airport|Southampton|GB|United Kingdom|50.9503|-1.3568
SOW|Show Low Regional Airport|Show Low|US|United States|34.2641|-110.0071
SPC|La Palma Airport|Sta Cruz de la Palma, La Palma Island|ES|Spain|28.6265|-17.7556
SPD|Saidpur Airport|Saidpur|BD|Bangladesh|25.7592|88.9089
SPI|Abraham Lincoln Capital Airport|Springfield|US|United States|39.8441|-89.6779
SPN|Saipan International Airport|I Fadang, Saipan|MP|Northern Mariana Islands|15.1194|145.7288
SPP|Menongue Airport|Menongue|AO|Angola|-14.6576|17.7198
SPR|John Greif II Airport|San Pedro|BZ|Belize|17.9139|-87.9711
SPS|Wichita Falls Municipal Airport / Sheppard Air Force Base|Wichita Falls|US|United States|33.9888|-98.4919
SPU|Split Saint Jerome Airport|Split|HR|Croatia|43.5389|16.2980
SPX|Sphinx International Airport|Al Jiza|EG|Egypt|30.1082|30.8957
SPY|San Pedro Airport|San Pedro Airport|CI|Côte d'Ivoire|4.7467|-6.6608
SQD|Shangrao Sanqingshan Airport|Shangrao (Hengfeng)|CN|China|28.3797|117.9643
SQG|Tebelian Airport|Sintang|ID|Indonesia|-0.0452|111.4580
SQJ|Sanming Shaxian Airport|Sanming (Sha)|CN|China|26.4263|117.8336
SQL|San Carlos Airport|San Carlos|US|United States|37.5131|-122.2508
SRE|Alcantarí International Airport|Sucre|BO|Bolivia|-19.2468|-65.1496
SRG|Jenderal Ahmad Yani Airport|Semarang|ID|Indonesia|-6.9707|110.3732
SRP|Stord Airport, Sørstokken|Leirvik|NO|Norway|59.7919|5.3408
SRQ|Sarasota Bradenton International Airport|Sarasota/Bradenton|US|United States|27.3946|-82.5544
SRT|Soroti Airport|Soroti|UG|Uganda|1.7277|33.6228
SRX|Sirt International Airport / Ghardabiya Airbase|Sirt|LY|Libya|31.0586|16.5971
SRY|Sari Dasht-e Naz International Airport|Sari|IR|Iran|36.6444|53.1888
SRZ|El Trompillo Airport|Santa Cruz|BO|Bolivia|-17.8116|-63.1715
SSA|Deputado Luiz Eduardo Magalhães International Airport|Salvador|BR|Brazil|-12.9086|-38.3225
SSG|Malabo International Airport|Malabo|GQ|Equatorial Guinea|3.7553|8.7087
SSH|Sharm El Sheikh International Airport|Sharm El Sheikh|EG|Egypt|27.9773|34.3947
SSJ|Sandnessjøen Airport, Stokka|Alstahaug|NO|Norway|65.9568|12.4689
SST|Santa Teresita Airport|Santa Teresita|AR|Argentina|-36.5423|-56.7218
SSY|Mbanza Congo Airport|Mbanza Congo|AO|Angola|-6.2699|14.2470
STC|Saint Cloud Regional Airport|Saint Cloud|US|United States|45.5466|-94.0599
STD|Mayor Buenaventura Vivas International Airport|Santo Domingo|VE|Venezuela|7.5654|-72.0351
STG|St George Airport|St George|US|United States|56.5773|-169.6638
STI|Cibao International Airport|Santiago|DO|Dominican Republic|19.4041|-70.6044
STL|St. Louis Lambert International Airport|St Louis|US|United States|38.7487|-90.3700
STM|Santarém - Maestro Wilson Fonseca International Airport|Santarém|BR|Brazil|-2.4224|-54.7931
STN|London Stansted Airport|London|GB|United Kingdom|51.8850|0.2350
STR|Stuttgart Airport|Stuttgart|DE|Germany|48.6899|9.2220
STS|Charles M. Schulz Sonoma County Airport|Santa Rosa|US|United States|38.5090|-122.8130
STT|Cyril E. King Airport|Charlotte Amalie|VI|U.S. Virgin Islands|18.3372|-64.9733
STV|Surat International Airport|Surat|IN|India|21.1155|72.7433
STW|Stavropol Shpakovskoye Airport|Stavropol|RU|Russia|45.1092|42.1128
STX|Henry E. Rohlsen Airport|Christiansted|VI|U.S. Virgin Islands|17.7014|-64.8026
SUB|Juanda International Airport|Surabaya|ID|Indonesia|-7.3798|112.7870
SUF|Lamezia Terme Sant'Eufemia International Airport|Lamezia Terme (CZ)|IT|Italy|38.9062|16.2460
SUG|Surigao Airport|Surigao City|PH|Philippines|9.7558|125.4809
SUI|Vladislav Ardzinba Sukhum International Airport|Sukhumi|GE|Georgia|42.8582|41.1281
SUJ|Satu Mare International Airport|Satu Mare|RO|Romania|47.7033|22.8857
SUN|Friedman Memorial Airport|Hailey|US|United States|43.5044|-114.2960
SUV|Nausori International Airport|Nausori|FJ|Fiji|-18.0442|178.5615
SUX|Sioux Gateway Airport / Brigadier General Bud Day Field|Sioux City|US|United States|42.3976|-96.3822
SVA|Savoonga Airport|Savoonga|US|United States|63.6864|-170.4930
SVB|Sambava Airport|Sambava|MG|Madagascar|-14.2786|50.1747
SVC|Grant County Airport|Silver City|US|United States|32.6367|-108.1547
SVD|Argyle International Airport|Kingstown|VC|Saint Vincent and the Grenadines|13.1597|-61.1488
SVG|Stavanger Airport, Sola|Stavanger|NO|Norway|58.8767|5.6378
SVI|Eduardo Falla Solano Airport|San Vicente Del Caguán|CO|Colombia|2.1522|-74.7663
SVJ|Svolvær Airport, Helle|Svolvær|NO|Norway|68.2433|14.6692
SVL|Savonlinna Airport|Savonlinna|FI|Finland|61.9431|28.9451
SVO|Sheremetyevo International Airport|Moscow|RU|Russia|55.9775|37.3867
SVQ|Seville Airport|Seville|ES|Spain|37.4180|-5.8931
SVX|Koltsovo Airport|Yekaterinburg|RU|Russia|56.7431|60.8027
SVZ|Juan Vicente Gómez International Airport|San Antonio del Tachira|VE|Venezuela|7.8408|-72.4399
SWA|Jieyang Chaoshan International Airport|Jieyang (Rongcheng)|CN|China|23.5520|116.5033
SWF|New York Stewart International Airport|Newburgh|US|United States|41.5042|-74.1089
SWO|Stillwater Regional Airport|Stillwater|US|United States|36.1621|-97.0856
SXB|Strasbourg Airport|Strasbourg|FR|France|48.5383|7.6282
SXM|Princess Juliana International Airport|Sint Maarten|SX|Sint Maarten|18.0410|-63.1089
SXR|Srinagar International Airport|Srinagar|IN|India|33.9871|74.7742
SYD|Sydney Kingsford Smith International Airport|Sydney|AU|Australia|-33.9461|151.1770
SYO|Shonai Airport|Shonai|JP|Japan|38.8122|139.7870
SYQ|Tobías Bolaños International Airport|San Jose|CR|Costa Rica|9.9571|-84.1398
SYR|Syracuse Hancock International Airport|Syracuse|US|United States|43.1112|-76.1063
SYS|Saskylakh Airport|Saskylakh|RU|Russia|71.9279|114.0800
SYX|Sanya Phoenix International Airport|Sanya (Tianya)|CN|China|18.3029|109.4120
SYY|Stornoway Airport|Stornoway, Western Isles|GB|United Kingdom|58.2156|-6.3311
SYZ|Shiraz Shahid Dastghaib International Airport|Shiraz|IR|Iran|29.5392|52.5898
SZA|Soyo Airport|Soyo|AO|Angola|-6.1411|12.3718
SZB|Sultan Abdul Aziz Shah International Airport|Subang|MY|Malaysia|3.1306|101.5490
SZF|Samsun-Çarşamba Airport|Samsun|TR|Turkey|41.2540|36.5675
SZG|Salzburg Airport|Salzburg|AT|Austria|47.7933|13.0043
SZH|Shuozhou Zirun Airport|Shuozhou|CN|China|39.2732|112.6916
SZK|Skukuza Airport|Skukuza|ZA|South Africa|-24.9609|31.5886
SZX|Shenzhen Bao'an International Airport|Shenzhen|CN|China|22.6395|113.8033
SZY|Olsztyn-Mazury Airport|Szymany|PL|Poland|53.4819|20.9377
SZZ|Solidarity Szczecin–Goleniów Airport|Szczecin(Glewice)|PL|Poland|53.5847|14.9022
TAB|A.N.R. Robinson International Airport|Scarborough|TT|Trinidad and Tobago|11.1496|-60.8313
TAC|Daniel Z. Romualdez Airport|Tacloban City|PH|Philippines|11.2278|125.0278
TAE|Daegu International Airport|Daegu|KR|South Korea|35.8944|128.6570
TAG|Bohol-Panglao International Airport|Panglao|PH|Philippines|9.5730|123.7701
TAH|Whitegrass Airport|Tanna Island|VU|Vanuatu|-19.4551|169.2240
TAI|Taiz International Airport|Taiz|YE|Yemen|13.6860|44.1391
TAK|Takamatsu Airport|Takamatsu|JP|Japan|34.2150|134.0155
TAM|General Francisco Javier Mina International Airport|Ciudad Madero|MX|Mexico|22.2926|-97.8671
TAO|Qingdao Jiaodong International Airport|Qingdao (Jiaozhou)|CN|China|36.3620|120.0882
TAP|Tapachula International Airport|Tapachula|MX|Mexico|14.7945|-92.3699
TAS|Tashkent International Airport|Tashkent|UZ|Uzbekistan|41.2579|69.2812
TAT|Poprad-Tatry Airport|Poprad|SK|Slovakia|49.0710|20.2414
TAY|Tartu Airport|Tartu|EE|Estonia|58.3074|26.6865
TAZ|Dashoguz International Airport|Daşoguz|TM|Turkmenistan|41.7599|59.8361
TBB|Dong Tac Airport|Tuy Hoa|VN|Vietnam|13.0496|109.3340
TBH|Tugdan Airport|Tablas Island|PH|Philippines|12.3110|122.0850
TBI|New Bight Airport|Cat Island|BS|Bahamas|24.3153|-75.4523
TBJ|Tabarka-Aïn Draham International Airport|Tabarka|TN|Tunisia|36.9800|8.8769
TBN|Waynesville-St. Robert Regional Airport-Forney Field|Fort Leonard Wood|US|United States|37.7416|-92.1407
TBP|Captain Pedro Canga Rodríguez International Airport|Tumbes|PE|Peru|-3.5521|-80.3811
TBS|Tbilisi International Airport|Tbilisi|GE|Georgia|41.6692|44.9547
TBT|Tabatinga International Airport|Tabatinga|BR|Brazil|-4.2557|-69.9358
TBU|Fua'amotu International Airport|Nuku'alofa|TO|Tonga|-21.2414|-175.1492
TBZ|Tabriz International Airport|Tabriz|IR|Iran|38.1339|46.2350
TCA|Tennant Creek Airport|Tennant Creek|AU|Australia|-19.6344|134.1830
TCB|Treasure Cay Airport|Treasure Cay|BS|Bahamas|26.7453|-77.3913
TCO|La Florida Airport|Tumaco|CO|Colombia|1.8144|-78.7492
TCP|Taba International Airport|Taba|EG|Egypt|29.5945|34.7758
TCQ|Coronel FAP Carlos Ciriani Santa Rosa International Airport|Tacna|PE|Peru|-18.0533|-70.2758
TCZ|Tengchong Tuofeng Airport|Baoshan (Tengchong)|CN|China|24.9381|98.4858
TDD|Teniente Av. Jorge Henrich Arauz Airport|Trinidad|BO|Bolivia|-14.8187|-64.9180
TDK|Taldykorgan Airport|Taldykorgan|KZ|Kazakhstan|45.1225|78.4428
TDX|Trat Airport|Laem Ngop|TH|Thailand|12.2746|102.3190
TEB|Teterboro Airport|Teterboro|US|United States|40.8501|-74.0608
TEE|Cheikh Larbi Tébessi Airport|Tébessi|DZ|Algeria|35.4316|8.1207
TEN|Tongren Fenghuang Airport|Tongren (Daxing)|CN|China|27.8833|109.3089
TEQ|Tekirdağ Çorlu Airport|Çorlu|TR|Turkey|41.1382|27.9191
TER|Lajes Airport|Praia da Vitória|PT|Portugal|38.7618|-27.0908
TET|Tete Airport|Tete|MZ|Mozambique|-16.1048|33.6402
TEX|Telluride Regional Airport|Telluride|US|United States|37.9538|-107.9080
TEZ|Tezpur Airport|Tezpur Airport|IN|India|26.7091|92.7847
TFF|Tefé Airport|Tefé|BR|Brazil|-3.3829|-64.7241
TFN|Tenerife Norte-Ciudad de La Laguna Airport|Tenerife|ES|Spain|28.4828|-16.3417
TFS|Tenerife Sur Airport|Tenerife|ES|Spain|28.0445|-16.5725
TFU|Chengdu Tianfu International Airport|Chengdu|CN|China|30.3125|104.4413
TGD|Podgorica Airport / Podgorica Golubovci Airbase|Podgorica|ME|Montenegro|42.3594|19.2519
TGG|Sultan Mahmud Airport|Kuala Terengganu|MY|Malaysia|5.3826|103.1030
TGJ|Tiga Airport|Tiga|NC|New Caledonia|-21.0964|167.8038
TGM|Târgu Mureş Transilvania International Airport|Recea|RO|Romania|46.4677|24.4125
TGO|Tongliao Airport|Tongliao|CN|China|43.5567|122.2000
TGR|Touggourt Sidi Madhi Airport|Touggourt|DZ|Algeria|33.0678|6.0887
TGT|Tanga Airport|Tanga|TZ|Tanzania|-5.0924|39.0712
TGU|Toncontín Airport|Tegucigalpa|HN|Honduras|14.0609|-87.2172
TGZ|Angel Albino Corzo International Airport|Tuxtla Gutiérrez|MX|Mexico|16.5616|-93.0257
THE|Senador Petrônio Portela Airport|Teresina|BR|Brazil|-5.0602|-42.8237
THG|Thangool Airport|Biloela|AU|Australia|-24.4949|150.5780
THL|Tachileik Airport|Tachileik|MM|Myanmar|20.4838|99.9354
THN|Trollhättan-Vänersborg Airport|Trollhättan|SE|Sweden|58.3181|12.3450
THQ|Tianshui Maijishan Airport|Tianshui (Maiji)|CN|China|34.5601|105.8603
THR|Mehrabad International Airport|Tehran|IR|Iran|35.6892|51.3144
THS|Sukhothai Airport|Sukhothai Airport|TH|Thailand|17.2380|99.8182
TIA|Tirana International Airport Mother Teresa|Rinas|AL|Albania|41.4147|19.7206
TIF|Taif International Airport|Taif|SA|Saudi Arabia|21.4847|40.5441
TIH|Tikehau Airport|Tuherahera|PF|French Polynesia|-15.1196|-148.2310
TIJ|General Abelardo L. Rodriguez International Airport|Tijuana|MX|Mexico|32.5410|-116.9700
TIM|Mozes Kilangin Airport|Timika|ID|Indonesia|-4.5298|136.8874
TIN|Tindouf Airport|Tindouf|DZ|Algeria|27.7004|-8.1671
TIQ|Francisco Manglona Borja / Tinian International Airport|Tinian Island|MP|Northern Mariana Islands|14.9992|145.6194
TIR|Tirupati International Airport|Tirupati|IN|India|13.6320|79.5399
TIU|Timaru Airport|Timaru Airport|NZ|New Zealand|-44.3028|171.2250
TIV|Tivat Airport|Tivat|ME|Montenegro|42.4047|18.7233
TIW|Tacoma Narrows Airport|Tacoma|US|United States|47.2674|-122.5773
TJA|Capitan Oriel Lea Plaza Airport|Tarija|BO|Bolivia|-21.5557|-64.7013
TJG|Warukin Airport|Tanta-Tabalong|ID|Indonesia|-2.2166|115.4360
TJH|Konotori Tajima Airport|Toyooka|JP|Japan|35.5128|134.7870
TJK|Tokat Airport|Tokat|TR|Turkey|40.3247|36.3906
TJM|Roshchino International Airport|Tyumen|RU|Russia|57.1790|65.3277
TJU|Kulob International Airport|Kulob|TJ|Tajikistan|37.9881|69.8050
TKD|Takoradi Airport|Sekondi-Takoradi|GH|Ghana|4.8961|-1.7748
TKF|Truckee Tahoe Airport|Truckee|US|United States|39.3186|-120.1406
TKG|Radin Inten II International Airport|Bandar Lampung|ID|Indonesia|-5.2468|105.1825
TKK|Chuuk International Airport|Weno Island|FM|Micronesia|7.4619|151.8430
TKN|Tokunoshima Airport|Amagi|JP|Japan|27.8364|128.8814
TKP|Takapoto Airport|Takapoto Airport|PF|French Polynesia|-14.7095|-145.2460
TKS|Tokushima Awaodori Airport / JMSDF Tokushima Air Base|Tokushima|JP|Japan|34.1326|134.6078
TKU|Turku Airport|Turku|FI|Finland|60.5141|22.2628
TKX|Takaroa Airport|Takaroa Airport|PF|French Polynesia|-14.4558|-145.0250
TLC|Adolfo López Mateos International Airport|Toluca|MX|Mexico|19.3369|-99.5658
TLE|Toliara Airport|Toliara|MG|Madagascar|-23.3834|43.7285
TLH|Tallahassee International Airport|Tallahassee|US|United States|30.4012|-84.3543
TLL|Lennart Meri Tallinn Airport|Tallinn|EE|Estonia|59.4132|24.8326
TLM|Zenata – Messali El Hadj Airport|Zenata|DZ|Algeria|35.0127|-1.4571
TLN|Toulon-Hyères Airport|Hyères, Var|FR|France|43.0973|6.1460
TLQ|Turpan Jiaohe Airport|Turpan|CN|China|43.0308|89.0987
TLS|Toulouse-Blagnac Airport|Toulouse/Blagnac|FR|France|43.6291|1.3638
TLV|Ben Gurion International Airport|Tel Aviv|IL|Israel|32.0114|34.8867
TME|Gustavo Vargas Airport|Tame|CO|Colombia|6.4511|-71.7603
TMH|Tanah Merah Airport|Tanah Merah|ID|Indonesia|-6.0967|140.3035
TMJ|Termez Airport|Termez|UZ|Uzbekistan|37.2873|67.3119
TML|Yakubu Tali International Airport|Tamale|GH|Ghana|9.5539|-0.8661
TMM|Toamasina Ambalamanasy Airport|Toamasina|MG|Madagascar|-18.1135|49.3923
TMP|Tampere-Pirkkala Airport|Tampere / Pirkkala|FI|Finland|61.4141|23.6044
TMR|Aguenar – Hadj Bey Akhamok Airport|Tamanrasset|DZ|Algeria|22.8110|5.4508
TMS|São Tomé International Airport|São Tomé|ST|São Tomé and Principe|0.3782|6.7122
TMT|Trombetas Airport|Oriximiná|BR|Brazil|-1.4896|-56.3968
TMW|Tamworth Airport|Tamworth|AU|Australia|-31.0779|150.8455
TMX|Timimoun Airport|Timimoun|DZ|Algeria|29.2371|0.2760
TNA|Jinan Yaoqiang International Airport|Jinan (Licheng)|CN|China|36.8572|117.2160
TND|Alberto Delgado Airport|Trinidad|CU|Cuba|21.7883|-79.9972
TNE|New Tanegashima Airport|Tanegashima|JP|Japan|30.6051|130.9910
TNG|Tangier Ibn Battuta Airport|Tangier|MA|Morocco|35.7317|-5.9215
TNH|Tonghua Sanyuanpu Airport|Tonghua|CN|China|42.0484|125.7340
TNJ|Raja Haji Fisabilillah International Airport|Tanjung Pinang-Bintan Island|ID|Indonesia|0.9240|104.5334
TNN|Tainan International Airport / Tainan Air Base|Tainan (Rende)|TW|Taiwan|22.9504|120.2060
TNR|Ivato International Airport|Antananarivo|MG|Madagascar|-18.7969|47.4788
TOD|Tioman Airport|Tioman Island|MY|Malaysia|2.8182|104.1600
TOE|Tozeur Nefta International Airport|Tozeur|TN|Tunisia|33.9397|8.1106
TOF|Tomsk Kamov Airport|Tomsk|RU|Russia|56.3803|85.2083
TOL|Eugene F. Kranz Toledo Express Airport|Toledo|US|United States|41.5868|-83.8078
TOM|Tombouktou Airport|Timbuktu|ML|Mali|16.7305|-3.0076
TOS|Tromsø Airport|Tromsø|NO|Norway|69.6833|18.9189
TOU|Touho Airport|Touho|NC|New Caledonia|-20.7901|165.2595
TOY|Toyama Kitokito Airport|Toyama|JP|Japan|36.6484|137.1874
TPA|Tampa International Airport|Tampa|US|United States|27.9755|-82.5332
TPE|Taiwan Taoyuan International Airport|Taipei|TW|Taiwan|25.0777|121.2330
TPJ|Taplejung Airport|Taplejung|NP|Nepal|27.3509|87.6953
TPP|Cadete FAP Guillermo Del Castillo Paredes Airport|Tarapoto|PE|Peru|-6.5087|-76.3732
TPQ|Amado Nervo National Airport|Tepic|MX|Mexico|21.4198|-104.8425
TPS|Vincenzo Florio Airport Trapani-Birgi|Trapani (TP)|IT|Italy|37.9114|12.4880
TQO|Felipe Carrillo Puerto International Airport Tulum|Tulum|MX|Mexico|20.1721|-87.6603
TRA|Tarama Airport|Tarama|JP|Japan|24.6538|124.6755
TRC|Francisco Sarabia Tinoco International Airport|Torreón|MX|Mexico|25.5623|-103.4046
TRD|Trondheim Airport, Værnes|Trondheim|NO|Norway|63.4578|10.9240
TRE|Tiree Airport|Balemartine, Argyll and Bute|GB|United Kingdom|56.4992|-6.8692
TRF|Sandefjord Airport, Torp|Sandefjord(Torp)|NO|Norway|59.1867|10.2586
TRG|Tauranga Airport|Tauranga|NZ|New Zealand|-37.6719|176.1960
TRI|Tri-Cities Regional TN/VA Airport|Blountville|US|United States|36.4752|-82.4074
TRK|Juwata International Airport / Suharnoko Harbani AFB|Tarakan|ID|Indonesia|3.3251|117.5642
TRN|Turin Airport|Caselle Torinese (TO)|IT|Italy|45.2008|7.6496
TRR|China Bay Airport|Trincomalee|LK|Sri Lanka|8.5392|81.1813
TRS|Trieste Airport|Ronchi dei Legionari/Trieste|IT|Italy|45.8279|13.4667
TRT|Toraja Airport|Toraja|ID|Indonesia|-3.1844|119.9191
TRU|Capitán FAP Carlos Martínez de Pinillos International Airport|Trujillo|PE|Peru|-8.0824|-79.1088
TRV|Thiruvananthapuram International Airport|Thiruvananthapuram|IN|India|8.4819|76.9200
TRW|Bonriki International Airport|South Tarawa|KI|Kiribati|1.3816|173.1470
TRZ|Tiruchirappalli International Airport|Tiruchirappalli|IN|India|10.7629|78.7177
        """.trimIndent(),
        """
TSA|Taipei Songshan International Airport|Taipei|TW|Taiwan|25.0672|121.5528
TSF|Treviso Airport|Treviso (TV)|IT|Italy|45.6484|12.1944
TSJ|Tsushima Airport|Tsushima|JP|Japan|34.2849|129.3310
TSM|Taos Regional Airport|Taos|US|United States|36.4525|-105.6775
TSN|Tianjin Binhai International Airport|Tianjin|CN|China|39.1244|117.3460
TSR|Timișoara Traian Vuia International Airport|Timişoara|RO|Romania|45.8099|21.3379
TST|Trang Airport|Trang|TH|Thailand|7.5087|99.6166
TSV|Townsville Airport / RAAF Base Townsville|Townsville|AU|Australia|-19.2529|146.7665
TTA|Tan Tan Airport|Tan Tan|MA|Morocco|28.4476|-11.1617
TTE|Sultan Babullah Airport|Ternate|ID|Indonesia|0.8310|127.3816
TTJ|Tottori Sand Dunes Conan Airport|Tottori|JP|Japan|35.5301|134.1650
TTN|Trenton Mercer Airport|Ewing Township|US|United States|40.2767|-74.8135
TTT|Taitung Airport|Taitung City|TW|Taiwan|22.7549|121.1018
TTU|Sania Ramel Airport|Tétouan|MA|Morocco|35.5943|-5.3200
TUA|Lieutenant Colonel Luis A. Mantilla International Airport|Tulcán|EC|Ecuador|0.8095|-77.7081
TUB|Tubuai Airport|Tubuai Airport|PF|French Polynesia|-23.3654|-149.5240
TUC|Teniente Benjamín Matienzo International Airport|San Miguel de Tucumán|AR|Argentina|-26.8374|-65.1042
TUF|Tours Val de Loire Airport|Tours, Indre-et-Loire|FR|France|47.4322|0.7276
TUG|Tuguegarao Airport|Tuguegarao City|PH|Philippines|17.6434|121.7332
TUI|Turaif Domestic Airport|Turaif|SA|Saudi Arabia|31.6922|38.7315
TUK|Turbat International Airport|Turbat|PK|Pakistan|25.9848|63.0289
TUL|Tulsa International Airport|Tulsa|US|United States|36.1971|-95.8862
TUN|Tunis Carthage International Airport|Tunis|TN|Tunisia|36.8510|10.2272
TUO|Taupo Airport|Taupo|NZ|New Zealand|-38.7397|176.0840
TUP|Tupelo Regional Airport|Tupelo|US|United States|34.2681|-88.7699
TUR|Tucuruí Airport|Tucuruí|BR|Brazil|-3.7860|-49.7203
TUS|Tucson International Airport|Tucson|US|United States|32.1150|-110.9381
TUU|Prince Sultan bin Abdulaziz International Airport|Tabuk|SA|Saudi Arabia|28.3711|36.6249
TVC|Cherry Capital Airport|Traverse City|US|United States|44.7414|-85.5822
TVF|Thief River Falls Regional Airport|Thief River Falls|US|United States|48.0657|-96.1850
TVY|Dawei Airport|Dawei|MM|Myanmar|14.1039|98.2036
TWF|Joslin Field Magic Valley Regional Airport|Twin Falls|US|United States|42.4818|-114.4880
TWT|Sanga Sanga Airport|Bongao|PH|Philippines|5.0482|119.7433
TWU|Tawau Airport|Tawau|MY|Malaysia|4.3134|118.1215
TXE|Rembele Airport|Takengon|ID|Indonesia|4.7211|96.8519
TXK|Texarkana Regional Airport (Webb Field)|Texarkana|US|United States|33.4537|-93.9910
TXN|Huangshan Tunxi International Airport|Huangshan|CN|China|29.7333|118.2560
TYF|Torsby Airport|Torsby|SE|Sweden|60.1576|12.9913
TYL|Captain Victor Montes Arias International Airport|Talara|PE|Peru|-4.5766|-81.2541
TYN|Taiyuan Wusu International Airport|Taiyuan|CN|China|37.7469|112.6280
TYR|Tyler Pounds Regional Airport|Tyler|US|United States|32.3541|-95.4024
TYS|McGhee Tyson Airport|Knoxville/Maryville|US|United States|35.8110|-83.9940
TZA|Sir Barry Bowen Municipal Airport|Belize City|BZ|Belize|17.5172|-88.1958
TZL|Tuzla International Airport|Dubrave Gornje|BA|Bosnia and Herzegovina|44.4599|18.7236
TZN|Congo Town Airport|Andros|BS|Bahamas|24.1587|-77.5898
TZX|Trabzon International Airport|Trabzon|TR|Turkey|40.9951|39.7897
UAI|Commander in Chief of FALINTIL, Kay Rala Xanana Gusmão, International Airport|Suai|TL|Timor-Leste|-9.3019|125.2863
UAQ|Domingo Faustino Sarmiento Airport|San Juan|AR|Argentina|-31.5715|-68.4182
UAR|Bouarfa Airport|Bouarfa|MA|Morocco|32.5143|-1.9831
UBA|Mário de Almeida Franco Airport|Uberaba|BR|Brazil|-19.7650|-47.9648
UBJ|Yamaguchi Ube Airport|Ube|JP|Japan|33.9300|131.2790
UBN|Ulaanbaatar Chinggis Khaan International Airport|Ulaanbaatar (Sergelen)|MN|Mongolia|47.6469|106.8198
UBP|Ubon Ratchathani Airport|Ubon Ratchathani|TH|Thailand|15.2513|104.8700
UCB|Ulanqab Jining Airport|Ulanqab|CN|China|41.1303|113.1073
UCT|Ukhta Airport|Ukhta|RU|Russia|63.5669|53.8047
UDI|Ten. Cel. Aviador César Bombonato Airport|Uberlândia|BR|Brazil|-18.8836|-48.2259
UDR|Maharana Pratap Airport|Udaipur|IN|India|24.6177|73.8961
UEL|Quelimane Airport|Quelimane|MZ|Mozambique|-17.8555|36.8691
UEO|Kumejima Airport|Kumejima|JP|Japan|26.3634|126.7138
UET|Quetta International Airport|Quetta|PK|Pakistan|30.2514|66.9378
UFA|Ufa International Airport|Ufa|RU|Russia|54.5575|55.8744
UGA|Bulgan Airport|Bulgan|MN|Mongolia|48.8550|103.4760
UGC|Urgench International Airport|Urgench|UZ|Uzbekistan|41.5827|60.6434
UGU|Bilorai Airport|Bilogai|ID|Indonesia|-3.7395|137.0312
UIB|El Caraño Airport|Quibdó|CO|Colombia|5.6908|-76.6412
UIH|Phu Cat Airport|Quy Nohn|VN|Vietnam|13.9550|109.0420
UIN|Quincy Regional Airport Baldwin Field|Quincy|US|United States|39.9427|-91.1946
UIO|Mariscal Sucre International Airport|Quito|EC|Ecuador|-0.1254|-78.3543
UKB|Kobe Airport|Osaka|JP|Japan|34.6328|135.2240
UKE|Utkela Airport|Bhawanipatna|IN|India|20.0978|83.1833
UKK|Oskemen International Airport|Ust-Kamenogorsk (Oskemen)|KZ|Kazakhstan|50.0350|82.4961
UKX|Ust-Kut Airport|Ust-Kut|RU|Russia|56.8567|105.7300
ULG|Ölgii Mongolei International Airport|Ölgii|MN|Mongolia|48.9933|89.9225
ULH|Al-Ula International Airport|Al-Ula|SA|Saudi Arabia|26.4836|38.1170
ULK|Lensk Airport|Lensk|RU|Russia|60.7236|114.8253
ULN|Buyant-Ukhaa International Airport|Ulaanbaatar|MN|Mongolia|47.8431|106.7670
ULO|Ulaangom Airport|Ulaangom|MN|Mongolia|50.0666|91.9383
ULP|Quilpie Airport|Quilpie Airport|AU|Australia|-26.6092|144.2537
ULU|Gulu Airport|Gulu|UG|Uganda|2.8056|32.2718
ULV|Ulyanovsk Baratayevka Airport|Ulyanovsk|RU|Russia|54.2702|48.2256
ULY|Ulyanovsk Vostochny Airport|Cherdakly|RU|Russia|54.4010|48.8027
UME|Umeå Airport|Umeå|SE|Sweden|63.7918|20.2828
UNI|Union Island International Airport|Union Island|VC|Saint Vincent and the Grenadines|12.6001|-61.4119
UNK|Unalakleet Airport|Unalakleet|US|United States|63.8884|-160.7990
UNN|Ranong Airport|Ranong|TH|Thailand|9.7776|98.5855
UPG|Sultan Hasanuddin International Airport|Makassar|ID|Indonesia|-5.0755|119.5537
UPN|Uruapan - Licenciado y General Ignacio Lopez Rayon International Airport|Uruapan|MX|Mexico|19.3967|-102.0390
URA|Manshuk Mametova International Airport|Uralsk|KZ|Kazakhstan|51.1520|51.5437
URC|Ürümqi Tianshan International Airport|Ürümqi|CN|China|43.9136|87.4794
URE|Kuressaare Airport|Kuressaare|EE|Estonia|58.2299|22.5095
URG|Rubem Berta Airport|Uruguaiana|BR|Brazil|-29.7822|-57.0382
URJ|Uray Airport|Uray|RU|Russia|60.1033|64.8267
URT|Surat Thani Airport|Surat Thani|TH|Thailand|9.1326|99.1356
URY|Gurayat Domestic Airport|Gurayat|SA|Saudi Arabia|31.4124|37.2789
USA|Concord-Padgett Regional Airport|Concord|US|United States|35.3878|-80.7091
USH|Ushuaia - Malvinas Argentinas International Airport|Ushuaia|AR|Argentina|-54.8433|-68.2958
USK|Usinsk Airport|Usinsk|RU|Russia|66.0047|57.3672
USM|Samui International Airport|Na Thon (Ko Samui Island)|TH|Thailand|9.5478|100.0620
USN|Ulsan Airport|Ulsan|KR|South Korea|35.5935|129.3520
USR|Ust-Nera Airport|Ust-Nera|RU|Russia|64.5500|143.1150
UST|Northeast Florida Regional Airport|St Augustine|US|United States|29.9592|-81.3398
USU|Francisco B. Reyes (Busuanga) Airport|Coron|PH|Philippines|12.1219|120.1008
UTH|Udon Thani International Airport|Udon Thani|TH|Thailand|17.3862|102.7886
UTN|Upington Airport|Upington|ZA|South Africa|-28.4002|21.2636
UTO|Indian Mountain LRRS Airport|Utopia Creek|US|United States|65.9928|-153.7040
UTP|U-Tapao–Rayong–Pattaya International Airport|Rayong|TH|Thailand|12.6799|101.0050
UTT|K. D. Matanzima Airport|Mthatha|ZA|South Africa|-31.5464|28.6734
UUA|Bugulma Airport|Bugulma|RU|Russia|54.6412|52.8002
UUD|Baikal International Airport|Ulan Ude|RU|Russia|51.8086|107.4397
UUS|Yuzhno-Sakhalinsk International Airport|Yuzhno-Sakhalinsk|RU|Russia|46.8855|142.7175
UVE|Ouvéa Airport|Ouvéa|NC|New Caledonia|-20.6409|166.5730
UVF|Hewanorra International Airport|Vieux Fort|LC|Saint Lucia|13.7332|-60.9526
UYL|Nyala Airport|Nyala|SD|Sudan|12.0535|24.9562
UYN|Yulin Yuyang Airport|Yulin|CN|China|38.3597|109.5909
UYU|Joya Andina International Airport|Quijarro|BO|Bolivia|-20.4413|-66.8576
VAA|Vaasa Airport|Vaasa|FI|Finland|63.0502|21.7625
VAI|Vanimo Airport|Vanimo|PG|Papua New Guinea|-2.6926|141.3028
VAM|Villa International Airport Maamigili|Maamigili|MV|Maldives|3.4718|72.8326
VAN|Van Ferit Melen Airport|Van|TR|Turkey|38.4682|43.3323
VAQ|Vanavara Airport|Vanavara|RU|Russia|60.3562|102.3096
VAR|Varna Airport|Varna|BG|Bulgaria|43.2321|27.8251
VAS|Sivas Nuri Demirağ Airport|Sivas|TR|Turkey|39.8138|36.9035
VAV|Vava'u International Airport|Vava'u Island|TO|Tonga|-18.5853|-173.9620
VAW|Vardø Airport, Svartnes|Vardø|NO|Norway|70.3554|31.0449
VBS|Brescia Gabriele d'Annunzio Airport|Montichiari (BS)|IT|Italy|45.4289|10.3306
VBY|Visby Airport|Visby|SE|Sweden|57.6628|18.3462
VCA|Can Tho International Airport|Can Tho|VN|Vietnam|10.0834|105.7094
VCE|Venice Marco Polo Airport|Venezia (VE)|IT|Italy|45.5053|12.3519
VCP|Viracopos International Airport|Campinas|BR|Brazil|-23.0074|-47.1345
VCS|Con Dao Airport|Con Dao|VN|Vietnam|8.7318|106.6330
VCT|Victoria Regional Airport|Victoria|US|United States|28.8526|-96.9185
VDC|Glauber de Andrade Rocha Airport|Vitória da Conquista|BR|Brazil|-14.9079|-40.9148
VDE|El Hierro Airport|El Hierro Island|ES|Spain|27.8148|-17.8871
VDH|Dong Hoi Airport|Dong Hoi|VN|Vietnam|17.5150|106.5906
VDM|Gobernador Castello Airport|Viedma / Carmen de Patagones|AR|Argentina|-40.8692|-63.0004
VDO|Van Don International Airport|Van Don|VN|Vietnam|21.1207|107.4154
VDS|Vadsø Airport|Vadsø|NO|Norway|70.0653|29.8447
VDZ|Valdez Pioneer Field|Valdez|US|United States|61.1327|-146.2466
VEL|Vernal Regional Airport|Vernal|US|United States|40.4362|-109.5117
VEO|Severo-Yeniseysk Airport|Severo-Yeniseysk|RU|Russia|60.3733|93.0117
VER|General Heriberto Jara International Airport|Veracruz|MX|Mexico|19.1396|-96.1886
VFA|Victoria Falls International Airport|Victoria Falls|ZW|Zimbabwe|-18.0974|25.8369
VGA|Vijayawada International Airport|Vijayawada|IN|India|16.5300|80.8049
VGO|Vigo Airport|Vigo|ES|Spain|42.2318|-8.6268
VHM|Vilhelmina South Lapland Airport|Vilhelmina|SE|Sweden|64.5791|16.8336
VIE|Vienna International Airport|Vienna|AT|Austria|48.1103|16.5697
VIG|Juan Pablo Pérez Alfonso Airport|El Vigía|VE|Venezuela|8.6241|-71.6727
VII|Vinh Airport|Vinh|VN|Vietnam|18.7376|105.6710
VIJ|Virgin Gorda Airport|Spanish Town|VG|British Virgin Islands|18.4466|-64.4279
VIL|Dakhla Airport|Dakhla|EH|Western Sahara (disputed territory)|23.7183|-15.9320
VIT|Vitoria Airport|Alava|ES|Spain|42.8828|-2.7245
VIX|Eurico de Aguiar Salles International Airport|Vitória|BR|Brazil|-20.2580|-40.2850
VKG|Rach Gia Airport|Rach Gia|VN|Vietnam|9.9580|105.1324
VKO|Vnukovo International Airport|Moscow|RU|Russia|55.5915|37.2615
VKT|Vorkuta Airport|Vorkuta|RU|Russia|67.4886|63.9931
VLC|Valencia Airport|Valencia|ES|Spain|39.4892|-0.4810
VLD|Valdosta Regional Airport|Valdosta|US|United States|30.7825|-83.2767
VLI|Bauerfield International Airport|Port Vila|VU|Vanuatu|-17.6993|168.3200
VLL|Valladolid Airport|Valladolid|ES|Spain|41.7061|-4.8519
VLN|Arturo Michelena International Airport|Valencia|VE|Venezuela|10.1497|-67.9284
VLV|Dr. Antonio Nicolás Briceño Airport|Valera|VE|Venezuela|9.3405|-70.5841
VMU|Baimuru Airport|Baimuru|PG|Papua New Guinea|-7.4970|144.8218
VNO|Vilnius International Airport|Vilnius|LT|Lithuania|54.6341|25.2858
VNS|Lal Bahadur Shastri International Airport|Varanasi|IN|India|25.4522|82.8625
VNX|Vilankulo Airport|Vilanculo|MZ|Mozambique|-22.0184|35.3133
VOG|Volgograd International Airport|Volgograd|RU|Russia|48.7813|44.3392
VOL|Nea Anchialos National Airport|Nea Anchialos|GR|Greece|39.2196|22.7943
VOZ|Voronezh International Airport|Voronezh|RU|Russia|51.8143|39.2309
VPE|Ngjiva Pereira Airport|Ngiva|AO|Angola|-17.0435|15.6838
VPN|Vopnafjörður Airport|Vopnafjörður|IS|Iceland|65.7206|-14.8506
VPS|Destin-Fort Walton Beach Airport|Valparaiso|US|United States|30.4813|-86.5158
VPY|Chimoio Airport|Chimoio|MZ|Mozambique|-19.1513|33.4290
VQS|Antonio Rivera Rodriguez Airport|Vieques|PR|Puerto Rico|18.1348|-65.4936
VRA|Juan Gualberto Gomez International Airport|Matanzas|CU|Cuba|23.0344|-81.4353
VRB|Vero Beach Regional Airport|Vero Beach|US|United States|27.6556|-80.4179
VRC|Virac Airport|Virac|PH|Philippines|13.5764|124.2060
VRL|Vila Real Airport|Vila Real|PT|Portugal|41.2743|-7.7205
VRN|Verona Villafranca Valerio Catullo Airport|Caselle (VR)|IT|Italy|45.3950|10.8873
VSA|Carlos Rovirosa Pérez International Airport|Villahermosa|MX|Mexico|17.9943|-92.8182
VSE|Aerodromo Goncalves Lobato (Viseu Airport)|Viseu|PT|Portugal|40.7255|-7.8890
VST|Stockholm Västerås Airport|Stockholm / Västerås|SE|Sweden|59.5894|16.6336
VTE|Wattay International Airport|Vientiane|LA|Laos|17.9851|102.5667
VTU|Hermanos Ameijeiras Airport|Las Tunas|CU|Cuba|20.9876|-76.9358
VTZ|Alluri Sitarama Raju International Airport (Vizag)|Visakhapatnam|IN|India|17.9715|83.5036
VUP|Alfonso López Pumarejo Airport|Valledupar|CO|Colombia|10.4350|-73.2495
VUS|Velikiy Ustyug Airport|Velikiy Ustyug|RU|Russia|60.7883|46.2600
VVC|Vanguardia Airport|Villavicencio|CO|Colombia|4.1679|-73.6138
VVI|Viru Viru International Airport|Santa Cruz|BO|Bolivia|-17.6448|-63.1354
VVO|Vladivostok International Airport|Artyom|RU|Russia|43.3963|132.1482
VVZ|Illizi Takhamalt Airport|Illizi|DZ|Algeria|26.7235|8.6227
VXC|Lichinga Airport|Lichinga|MZ|Mozambique|-13.2740|35.2663
VXE|Cesaria Evora International Airport|São Pedro|CV|Cape Verde|16.8334|-25.0553
VXO|Växjö Kronoberg Airport|Växjö|SE|Sweden|56.9291|14.7280
VYI|Vilyuisk Airport|Vilyuisk|RU|Russia|63.7567|121.6933
WAE|Wadi Al Dawasir Domestic Airport|Wadi Al Dawasir|SA|Saudi Arabia|20.5043|45.1996
WAG|Wanganui Airport|Wanganui|NZ|New Zealand|-39.9635|175.0244
WAW|Warsaw Chopin Airport|Warsaw|PL|Poland|52.1657|20.9671
WBM|Wapenamanda Airport|Wapenamanda|PG|Papua New Guinea|-5.6353|143.8922
WDH|Hosea Kutako International Airport|Windhoek|NA|Namibia|-22.4799|17.4709
WDS|Shiyan Wudangshan Airport|Shiyan (Maojian)|CN|China|32.5929|110.9063
WEF|Weifang Nanyuan Airport|Weifang (Kuiwen)|CN|China|36.6467|119.1190
WEH|Weihai Dashuibo Airport|Weihai|CN|China|37.1871|122.2290
WEI|Weipa Airport|Weipa|AU|Australia|-12.6775|141.9226
WGA|Wagga Wagga Airport|Forest Hill|AU|Australia|-35.1635|147.4683
WGE|Walgett Airport|Walgett Airport|AU|Australia|-30.0328|148.1260
WGN|Shaoyang Wugang Airport|Shaoyang (Wugang)|CN|China|26.8061|110.6410
WHA|Wuhu Xuanzhou Airport|Wuhu|CN|China|31.1045|118.6669
WHK|Whakatāne Airport|Whakatāne|NZ|New Zealand|-37.9222|176.9170
WIC|Wick John O'Groats Airport|Wick|GB|United Kingdom|58.4589|-3.0931
WIL|Nairobi Wilson Airport|Nairobi|KE|Kenya|-1.3217|36.8148
WIN|Winton Airport|Winton Airport|AU|Australia|-22.3636|143.0860
WJR|Wajir Airport|Wajir|KE|Kenya|1.7332|40.0916
WJU|Wonju Airport / Hoengseong Air Base (K-38/K-46)|Wonju|KR|South Korea|37.4371|127.9601
WKA|Wanaka Airport|Wanaka|NZ|New Zealand|-44.7221|169.2463
WKJ|Wakkanai Airport|Wakkanai|JP|Japan|45.4042|141.8010
WKK|Aleknagik / New Airport|Aleknagik|US|United States|59.2826|-158.6180
WLG|Wellington International Airport|Wellington|NZ|New Zealand|-41.3268|174.8069
WLS|Hihifo Airport|Wallis Island|WF|Wallis and Futuna|-13.2394|-176.1986
WMI|Warsaw Modlin Airport|Nowy Dwór Mazowiecki|PL|Poland|52.4511|20.6518
WMN|Maroantsetra Airport|Maroantsetra|MG|Madagascar|-15.4377|49.6891
WMT|Zunyi Maotai Airport|Zunyi|CN|China|27.9618|106.4354
WMX|Wamena Airport|Wamena|ID|Indonesia|-4.0973|138.9524
WNI|Matahora Airport|Wangi-wangi Island|ID|Indonesia|-5.2921|123.6362
WNP|Naga Airport|Naga|PH|Philippines|13.5849|123.2700
WNR|Windorah Airport|Windorah|AU|Australia|-25.4106|142.6684
WNS|Shaheed Benazirabad Airport|Nawabashah|PK|Pakistan|26.2194|68.3901
WNZ|Wenzhou Longwan International Airport|Wenzhou (Longwan)|CN|China|27.9106|120.8535
WOS|Wonsan Kalma Airport|Wonsan|KP|North Korea|39.1652|127.4879
WRE|Whangarei Airport|Whangarei|NZ|New Zealand|-35.7693|174.3637
WRG|Wrangell Airport|Wrangell|US|United States|56.4843|-132.3700
WRO|Copernicus Wrocław Airport|Wrocław|PL|Poland|51.1037|16.8821
WSI|Western Sydney International (Nancy-Bird Walton) Airport|Sydney|AU|Australia|-33.8835|150.7130
WST|Westerly State Airport|Westerly|US|United States|41.3496|-71.8034
WSZ|Westport Airport|Westport|NZ|New Zealand|-41.7371|171.5790
WTB|Toowoomba Wellcamp Airport|Toowoomba|AU|Australia|-27.5583|151.7933
WUA|Wuhai Airport|Wuhai|CN|China|39.7934|106.7993
WUH|Wuhan Tianhe International Airport|Wuhan (Huangpi)|CN|China|30.7748|114.2137
WUN|Wiluna Airport|Wiluna Airport|AU|Australia|-26.6327|120.2219
WUS|Nanping Wuyishan Airport|Wuyishan|CN|China|27.7019|118.0010
WUU|Wau Airport|Wau|SS|South Sudan|7.7258|27.9750
WUX|Sunan Shuofang International Airport|Wuxi|CN|China|31.4970|120.4304
WUZ|Wuzhou Xijiang Airport|Tangbu|CN|China|23.4032|111.0933
WVB|Walvis Bay International Airport|Walvis Bay(Rooikop)|NA|Namibia|-22.9793|14.6471
WWK|Wewak International Airport|Wewak|PG|Papua New Guinea|-3.5838|143.6690
WYA|Whyalla Airport|Whyalla|AU|Australia|-33.0589|137.5140
WYS|Yellowstone Airport|West Yellowstone|US|United States|44.6884|-111.1180
XAI|Xinyang Minggang Airport|Xinyang|CN|China|32.5408|114.0791
XAP|Serafin Enoss Bertaso Airport|Chapecó|BR|Brazil|-27.1342|-52.6566
XBJ|Birjand International Airport|Birjand|IR|Iran|32.8965|59.2813
XCH|Christmas Island International Airport|Flying Fish Cove|CX|Christmas Island|-10.4504|105.6911
XCR|Chalons Vatry airport|Chalons en Champagne|FR|France|48.7733|4.2061
XFN|Xiangyang Liuji Airport|Xiangyang (Xiangzhou)|CN|China|32.1522|112.2917
XIC|Xichang Qingshan Airport|Liangshan (Xichang)|CN|China|27.9891|102.1840
XIL|Xilinhot Airport|Xilinhot|CN|China|43.9156|115.9640
XIY|Xi'an Xianyang International Airport|Xi'an|CN|China|34.4422|108.7624
XKS|Kasabonika Airport|Kasabonika|CA|Canada|53.5247|-88.6428
XMH|Manihi Airport|Manihi Airport|PF|French Polynesia|-14.4354|-146.0684
XMN|Xiamen Gaoqi International Airport|Xiamen|CN|China|24.5439|118.1275
XMS|Coronel E Carvajal Airport|Macas|EC|Ecuador|-2.2992|-78.1208
XNA|Northwest Arkansas National Airport|Fayetteville/Springdale/Rogers|US|United States|36.2819|-94.3068
XNN|Xining Caojiabao International Airport|Haidong (Huzhu Tu Autonomous County)|CN|China|36.5277|102.0402
XPL|Palmerola International Airport|Palmerola|HN|Honduras|14.3824|-87.6212
XQP|Quepos Managua Airport|Quepos|CR|Costa Rica|9.4432|-84.1298
XQU|Qualicum Beach Airport|Qualicum Beach|CA|Canada|49.3375|-124.3931
XRY|Jerez Airport|Jerez de la Frontera|ES|Spain|36.7446|-6.0601
XSC|South Caicos Airport|South Caicos|TC|Turks and Caicos Islands|21.5157|-71.5285
XSP|Seletar Airport|Seletar|SG|Singapore|1.4156|103.8667
XTG|Thargomindah Airport|Thargomindah|AU|Australia|-27.9864|143.8121
XUZ|Xuzhou Guanyin International Airport|Xuzhou|CN|China|34.0591|117.5553
XWA|Williston Basin International Airport|Williston|US|United States|48.2609|-103.7512
YAA|Anahim Lake Airport|Anahim Lake|CA|Canada|52.4515|-125.3038
YAG|Fort Frances Municipal Airport|Fort Frances|CA|Canada|48.6557|-93.4435
YAK|Yakutat Airport|Yakutat|US|United States|59.5087|-139.6604
YAM|Sault Ste Marie Airport|Sault Ste Marie|CA|Canada|46.4832|-84.5085
YAP|Yap International Airport|Yap Island|FM|Micronesia|9.4989|138.0830
YAY|St. Anthony Airport|St. Anthony|CA|Canada|51.3919|-56.0832
YAZ|Tofino / Long Beach Airport|Tofino|CA|Canada|49.0798|-125.7756
YBC|Baie-Comeau Airport|Baie-Comeau|CA|Canada|49.1325|-68.2044
YBG|Saguenay-Bagotville Airport|Saguenay|CA|Canada|48.3301|-70.9920
YBK|Baker Lake Airport|Baker Lake|CA|Canada|64.2989|-96.0778
YBL|Campbell River Airport|Campbell River|CA|Canada|49.9508|-125.2710
YBP|Yibin Wuliangye Airport|Yibin (Cuiping)|CN|China|28.8584|104.5262
YBR|Brandon Municipal Airport|Brandon|CA|Canada|49.9100|-99.9519
YBX|Lourdes-de-Blanc-Sablon Airport|Blanc-Sablon|CA|Canada|51.4436|-57.1853
YBY|Bonnyville Airport|Bonnyville|CA|Canada|54.3042|-110.7440
YCB|Cambridge Bay Airport|Cambridge Bay|CA|Canada|69.1081|-105.1380
YCD|Nanaimo Airport|Nanaimo|CA|Canada|49.0550|-123.8699
YCG|Castlegar/West Kootenay Regional Airport|Castlegar|CA|Canada|49.2964|-117.6320
YCM|Niagara District Airport|Niagara-on-the-Lake|CA|Canada|43.1916|-79.1717
YCU|Yuncheng Yanhu International Airport|Yuncheng (Yanhu)|CN|China|35.1178|111.0340
YDA|Dawson City Airport|Dawson City|CA|Canada|64.0431|-139.1280
YDF|Deer Lake Airport|Deer Lake|CA|Canada|49.2082|-57.3961
YDN|Dauphin Barker Airport|Dauphin|CA|Canada|51.1008|-100.0520
YEG|Edmonton International Airport|Edmonton|CA|Canada|53.3097|-113.5800
YEI|Bursa Yenişehir Airport|Yenişehir|TR|Turkey|40.2552|29.5626
YEV|Inuvik Mike Zubko Airport|Inuvik|CA|Canada|68.3042|-133.4830
YFB|Iqaluit Airport|Iqaluit|CA|Canada|63.7564|-68.5558
YFC|Fredericton International Airport|Fredericton|CA|Canada|45.8687|-66.5299
YFS|Fort Simpson Airport|Fort Simpson|CA|Canada|61.7602|-121.2370
YGJ|Yonago Kitaro Airport / JASDF Miho Air Base|Yonago|JP|Japan|35.4922|133.2360
YGL|La Grande Rivière Airport|La Grande Rivière|CA|Canada|53.6253|-77.7042
YGP|Michel-Pouliot Gaspé Airport|Gaspé|CA|Canada|48.7749|-64.4819
YGR|Îles-de-la-Madeleine Airport|Les Îles-de-la-Madeleine|CA|Canada|47.4252|-61.7786
YGV|Havre-Saint-Pierre Airport|Havre-Saint-Pierre|CA|Canada|50.2819|-63.6114
YGW|Kuujjuarapik Airport|Kuujjuarapik|CA|Canada|55.2819|-77.7653
YHM|John C. Munro Hamilton International Airport|Hamilton|CA|Canada|43.1713|-79.9294
YHU|Montréal / Saint-Hubert Metropolitan Airport|Montréal|CA|Canada|45.5175|-73.4169
YHY|Hay River / Merlyn Carter Airport|Hay River|CA|Canada|60.8397|-115.7830
YHZ|Halifax / Stanfield International Airport|Halifax|CA|Canada|44.8808|-63.5086
YIA|Yogyakarta International Airport|Yogyakarta|ID|Indonesia|-7.9053|110.0573
YIC|Yichun Mingyueshan Airport|Yichun|CN|China|27.8025|114.3062
YIE|Arxan Yi'ershi Airport|Arxan|CN|China|47.3106|119.9117
YIF|St Augustin Airport|St-Augustin|CA|Canada|51.2117|-58.6583
YIH|Yichang Sanxia Airport|Yichang (Xiaoting)|CN|China|30.5541|111.4826
YIN|Ili Yining International Airport|Ili (Yining / Ghulja)|CN|China|43.9558|81.3303
YIV|Island Lake Airport|Island Lake|CA|Canada|53.8572|-94.6536
YIW|Yiwu Airport|Yiwu/Jinhua|CN|China|29.3421|120.0312
YKA|Kamloops John Moose Fulton Field Regional Airport|Kamloops|CA|Canada|50.7030|-120.4486
YKF|Region of Waterloo International Airport|Breslau|CA|Canada|43.4608|-80.3786
YKH|Yingkou Lanqi Airport|Yingkou (Laobian)|CN|China|40.5425|122.3586
YKL|Schefferville Airport|Schefferville|CA|Canada|54.8053|-66.8053
YKM|Yakima Air Terminal McAllister Field|Yakima|US|United States|46.5682|-120.5440
YKO|Hakkari Yüksekova Airport|Hakkari|TR|Turkey|37.5497|44.2381
YKS|Platon Oyunsky Yakutsk International Airport|Yakutsk|RU|Russia|62.0933|129.7710
YLK|Barrie-Lake Simcoe Regional Airport|Barrie|CA|Canada|44.4851|-79.5547
YLL|Lloydminster Airport|Lloydminster|CA|Canada|53.3092|-110.0730
YLW|Kelowna International Airport|Kelowna|CA|Canada|49.9561|-119.3780
YLX|Yulin Fumian Airport|Yulin|CN|China|22.4330|110.1200
YMM|Fort McMurray International Airport|Fort McMurray|CA|Canada|56.6533|-111.2220
YMO|Moosonee Airport|Moosonee|CA|Canada|51.2911|-80.6078
YMS|Moises Benzaquen Rengifo Airport|Yurimaguas|PE|Peru|-5.8938|-76.1182
YMT|Chapais Airport|Chibougamau|CA|Canada|49.7719|-74.5281
YMX|Montreal Mirabel International Airport|Montréal|CA|Canada|45.6795|-74.0387
YNA|Natashquan Airport|Natashquan|CA|Canada|50.1901|-61.7890
YNB|Prince Abdulmohsen Bin Abdulaziz International Airport|Yanbu|SA|Saudi Arabia|24.1442|38.0634
YND|Ottawa / Gatineau Airport|Gatineau|CA|Canada|45.5217|-75.5636
YNJ|Yanji Chaoyangchuan Airport|Yanji|CN|China|42.8828|129.4510
YNL|Points North Landing Airport|Points North Landing|CA|Canada|58.2767|-104.0820
YNT|Yantai Penglai International Airport|Yantai|CN|China|37.6597|120.9781
YNY|Yangyang International Airport|Gonghang-ro|KR|South Korea|38.0605|128.6698
YNZ|Yancheng Nanyang International Airport|Yancheng (Tinghu)|CN|China|33.4283|120.2054
YOJ|High Level Airport|High Level|CA|Canada|58.6214|-117.1650
YOL|Yola Airport|Yola|NG|Nigeria|9.2576|12.4304
YOW|Ottawa Macdonald-Cartier International Airport|Ottawa|CA|Canada|45.3225|-75.6692
YPA|Prince Albert Glass Field|Prince Albert|CA|Canada|53.2142|-105.6730
YPE|Peace River Airport|Peace River|CA|Canada|56.2269|-117.4470
YPL|Pickle Lake Airport|Pickle Lake|CA|Canada|51.4464|-90.2142
YPN|Port-Menier Airport|Port-Menier|CA|Canada|49.8364|-64.2886
YPQ|Peterborough Regional Airport|Peterborough|CA|Canada|44.2323|-78.3621
YPR|Prince Rupert Airport|Prince Rupert|CA|Canada|54.2861|-130.4450
YPW|Powell River Airport|Powell River|CA|Canada|49.8342|-124.5000
YPX|Puvirnituq Airport|Puvirnituq|CA|Canada|60.0506|-77.2869
YPY|Fort Chipewyan Airport|Fort Chipewyan|CA|Canada|58.7672|-111.1170
YPZ|Burns Lake Airport|Burns Lake|CA|Canada|54.3764|-125.9510
YQA|Muskoka Airport|Gravenhurst|CA|Canada|44.9754|-79.3065
YQB|Quebec Jean Lesage International Airport|Quebec|CA|Canada|46.7911|-71.3933
YQD|The Pas Airport|The Pas|CA|Canada|53.9714|-101.0910
YQG|Windsor International Airport|Windsor|CA|Canada|42.2756|-82.9556
YQH|Watson Lake Airport|Watson Lake|CA|Canada|60.1168|-128.8220
YQK|Kenora Airport|Kenora|CA|Canada|49.7883|-94.3631
YQL|Lethbridge County Airport|Lethbridge|CA|Canada|49.6303|-112.8000
YQM|Greater Moncton Roméo LeBlanc International Airport|Moncton|CA|Canada|46.1132|-64.6772
YQN|Nakina Airport|Nakina|CA|Canada|50.1828|-86.6964
YQQ|Comox Valley International Airport / CFB Comox|Comox|CA|Canada|49.7108|-124.8870
YQR|Regina International Airport|Regina|CA|Canada|50.4319|-104.6609
YQT|Thunder Bay International Airport|Thunder Bay|CA|Canada|48.3719|-89.3239
YQU|Grande Prairie Airport|Grande Prairie|CA|Canada|55.1797|-118.8850
YQX|Gander International Airport|Gander|CA|Canada|48.9363|-54.5677
YQY|Sydney / J.A. Douglas McCurdy Airport|Sydney|CA|Canada|46.1611|-60.0498
YQZ|Quesnel Airport|Quesnel|CA|Canada|53.0261|-122.5100
YRB|Resolute Bay Airport|Resolute Bay|CA|Canada|74.7169|-94.9694
YRJ|Roberval Airport|Roberval|CA|Canada|48.5197|-72.2657
YRL|Red Lake Airport|Red Lake|CA|Canada|51.0669|-93.7931
YRT|Rankin Inlet Airport|Rankin Inlet|CA|Canada|62.8114|-92.1158
YSB|Sudbury Airport|Sudbury|CA|Canada|46.6250|-80.7989
YSF|Stony Rapids Airport|Stony Rapids|CA|Canada|59.2503|-105.8410
YSJ|Saint John Airport|Saint John|CA|Canada|45.3161|-65.8903
YSM|Fort Smith Airport|Fort Smith|CA|Canada|60.0203|-111.9620
YSQ|Songyuan Chaganhu Airport|Qian Gorlos Mongol Autonomous County|CN|China|44.9311|124.5521
YTH|Thompson Airport|Thompson|CA|Canada|55.8011|-97.8642
YTS|Timmins/Victor M. Power|Timmins|CA|Canada|48.5697|-81.3767
YTY|Yangzhou Taizhou Airport|Yangzhou|CN|China|32.5634|119.7198
YTZ|Billy Bishop Toronto City Airport|Toronto|CA|Canada|43.6279|-79.3955
YUL|Montreal / Pierre Elliott Trudeau International Airport|Montreal|CA|Canada|45.4678|-73.7423
YUM|Yuma International Airport / Marine Corps Air Station Yuma|Yuma|US|United States|32.6509|-114.6094
YUS|Yushu Batang Airport|Yushu (Batang)|CN|China|32.8364|97.0364
YUX|Hall Beach Airport|Sanirajak|CA|Canada|68.7761|-81.2425
YUY|Rouyn Noranda Airport|Rouyn-Noranda|CA|Canada|48.2061|-78.8356
YVB|Bonaventure Airport|Bonaventure|CA|Canada|48.0711|-65.4603
YVC|La Ronge Airport|La Ronge|CA|Canada|55.1514|-105.2620
YVO|Val-d'Or Airport|Val-d'Or|CA|Canada|48.0533|-77.7828
YVP|Kuujjuaq Airport|Kuujjuaq|CA|Canada|58.0961|-68.4269
YVQ|Norman Wells Airport|Norman Wells|CA|Canada|65.2816|-126.7980
YVR|Vancouver International Airport|Vancouver|CA|Canada|49.1939|-123.1840
YVV|Wiarton Airport|Wiarton|CA|Canada|44.7458|-81.1072
YWG|Winnipeg / James Armstrong Richardson International Airport|Winnipeg|CA|Canada|49.9100|-97.2399
YWK|Wabush Airport|Wabush|CA|Canada|52.9219|-66.8644
YWL|Williams Lake Airport|Williams Lake|CA|Canada|52.1831|-122.0540
YXC|Cranbrook/Canadian Rockies International Airport|Cranbrook|CA|Canada|49.6108|-115.7820
YXE|Saskatoon John G. Diefenbaker International Airport|Saskatoon|CA|Canada|52.1707|-106.7008
        """.trimIndent(),
        """
YXH|Medicine Hat Regional Airport|Medicine Hat|CA|Canada|50.0189|-110.7210
YXJ|Fort St John / North Peace Regional Airport|Fort Saint John|CA|Canada|56.2381|-120.7400
YXL|Sioux Lookout Airport|Sioux Lookout|CA|Canada|50.1139|-91.9053
YXS|Prince George (International) Airport|Prince George|CA|Canada|53.8843|-122.6666
YXT|Northwest Regional Airport Terrace-Kitimat|Terrace|CA|Canada|54.4685|-128.5760
YXU|London International Airport|London|CA|Canada|43.0328|-81.1490
YXX|Abbotsford International Airport|Abbotsford|CA|Canada|49.0253|-122.3610
YXY|Whitehorse / Erik Nielsen International Airport|Whitehorse|CA|Canada|60.7085|-135.0657
YYA|Yueyang Sanhe Airport|Yueyang (Yueyanglou)|CN|China|29.3117|113.2816
YYB|North Bay Jack Garland Airport|North Bay|CA|Canada|46.3636|-79.4228
YYC|Calgary International Airport|Calgary|CA|Canada|51.1188|-114.0099
YYD|Smithers Airport|Smithers|CA|Canada|54.8247|-127.1830
YYE|Fort Nelson Airport|Fort Nelson|CA|Canada|58.8364|-122.5970
YYF|Penticton Regional Airport|Penticton|CA|Canada|49.4631|-119.6020
YYG|Charlottetown Airport|Charlottetown|CA|Canada|46.2889|-63.1252
YYJ|Victoria International Airport|Victoria|CA|Canada|48.6472|-123.4278
YYL|Lynn Lake Airport|Lynn Lake|CA|Canada|56.8639|-101.0760
YYQ|Churchill Airport|Churchill|CA|Canada|58.7392|-94.0650
YYR|Goose Bay Airport|Goose Bay|CA|Canada|53.3192|-60.4258
YYT|St. John's International Airport|St. John's|CA|Canada|47.6186|-52.7519
YYY|Mont Joli Airport|Mont-Joli|CA|Canada|48.6086|-68.2081
YYZ|Toronto Pearson International Airport|Toronto|CA|Canada|43.6759|-79.6294
YZF|Yellowknife International Airport|Yellowknife|CA|Canada|62.4628|-114.4400
YZP|Sandspit Airport|Sandspit|CA|Canada|53.2543|-131.8140
YZS|Coral Harbour Airport|Coral Harbour|CA|Canada|64.1933|-83.3594
YZT|Port Hardy Airport|Port Hardy|CA|Canada|50.6806|-127.3670
YZU|Whitecourt Airport|Whitecourt|CA|Canada|54.1439|-115.7870
YZV|Sept-Îles Airport|Sept-Îles|CA|Canada|50.2233|-66.2656
YZY|Zhangye Ganzhou Airport|Zhangye (Ganzhou)|CN|China|38.8019|100.6750
ZAD|Zadar Airport|Zadar|HR|Croatia|44.0970|15.3536
ZAG|Zagreb Franjo Tuđman International Airport|Velika Gorica|HR|Croatia|45.7429|16.0688
ZAH|Zahedan International Airport|Zahedan|IR|Iran|29.4757|60.9062
ZAL|Pichoy Airport|Valdivia|CL|Chile|-39.6500|-73.0861
ZAM|Zamboanga International Airport|Zamboanga|PH|Philippines|6.9224|122.0600
ZAT|Zhaotong Zhaoyang Airport|Zhaotong|CN|China|27.2058|103.6915
ZAZ|Zaragoza Airport|Zaragoza|ES|Spain|41.6662|-1.0415
ZBF|Bathurst Airport|South Tetagouche|CA|Canada|47.6297|-65.7389
ZBR|Chabahar Konarak International Airport|Konarak|IR|Iran|25.4432|60.3822
ZCL|General Leobardo C. Ruiz International Airport|Zacatecas|MX|Mexico|22.8949|-102.6872
ZCO|La Araucanía International Airport|Temuco|CL|Chile|-38.9259|-72.6515
ZEL|Bella Bella (Campbell Island) Airport|Bella Bella|CA|Canada|52.1850|-128.1570
ZHA|Zhanjiang Wuchuan International Airport|Zhanjiang|CN|China|21.4817|110.5903
ZHY|Zhongwei Shapotou Airport|Zhongwei (Shapotou)|CN|China|37.5731|105.1545
ZIA|Zhukovsky International Airport|Moscow|RU|Russia|55.5533|38.1500
ZIG|Ziguinchor Airport|Ziguinchor|SN|Senegal|12.5556|-16.2833
ZIH|Ixtapa-Zihuatanejo International Airport|Ixtapa|MX|Mexico|17.6018|-101.4606
ZIX|Zhigansk Airport|Zhigansk|RU|Russia|66.7965|123.3610
ZKP|Zyryanka Airport|Zyryanka|RU|Russia|65.7485|150.8889
ZLO|Playa de Oro International Airport|Manzanillo|MX|Mexico|19.1448|-104.5590
ZMT|Masset Airport|Masset|CA|Canada|54.0275|-132.1250
ZND|Zinder Airport|Zinder|NE|Niger|13.7790|8.9838
ZNE|Newman Airport|Newman|AU|Australia|-23.4178|119.8030
ZNZ|Abeid Amani Karume International Airport|Zanzibar|TZ|Tanzania|-6.2220|39.2249
ZOS|Cañal Bajo Carlos Hott Siebert Airport|Osorno|CL|Chile|-40.6112|-73.0610
ZQN|Queenstown Airport|Queenstown|NZ|New Zealand|-45.0192|168.7464
ZQZ|Zhangjiakou Ningyuan Airport|Zhangjiakou|CN|China|40.7387|114.9334
ZRH|Zürich Airport|Zurich|CH|Switzerland|47.4581|8.5481
ZSA|San Salvador International Airport|San Salvador|BS|Bahamas|24.0630|-74.5232
ZSE|Saint-Pierre Pierrefonds Airport|Saint-Pierre|RE|Réunion|-21.3194|55.4225
ZSJ|Sandy Lake Airport|Sandy Lake|CA|Canada|53.0642|-93.3444
ZTH|Zakynthos International Airport "Dionysios Solomos"|Zakynthos|GR|Greece|37.7509|20.8843
ZUH|Zhuhai Jinwan Airport|Zhuhai (Jinwan)|CN|China|22.0064|113.3760
ZYI|Zunyi Xinzhou Airport|Zunyi|CN|China|27.8107|107.2472
ZYL|Osmany International Airport|Sylhet|BD|Bangladesh|24.9640|91.8647
        """.trimIndent(),
    )
}
