package com.example.data.model

object SeedData {
  val products: List<ProductEntity> = listOf(
    ProductEntity(
      nameEn = "Festive Cotton-Silk Embroidered Kurta",
      nameMr = "सणासुदीचा कॉटन-सिल्क भरतकाम कुर्ता",
      categoryKey = ProductCategory.CLOTHING.key,
      basePrice = 640,
      defaultMargin = 210,
      stockQty = 18,
      isFeatured = true,
      descriptionEn = "Soft breathable teal cotton-silk kurta detailed with golden zari floral embroidery on the collar, placket, and cuffs. Ideal for weddings, Diwali, and family functions. Comfortable all-day wear.",
      descriptionMr = "मऊ व हवेशीर टील रंगाचा कॉटन-सिल्क कुर्ता. कॉलर आणि बाह्यांवर सोनेरी जरीचे आकर्षक भरतकाम. दिवाळी, लग्नसमारंभ आणि सणांसाठी उत्कृष्ट निवड. दिवसभर घालण्यास आरामदायी.",
      highlightsEn = "Pure Cotton-Silk Blend|Sizes M, L, XL, XXL|Hand-Finished Zari Work|Easy Gentle Wash",
      highlightsMr = "शुद्ध कॉटन-सिल्क कापड|M, L, XL, XXL साईझ उपलब्ध|सुंदर जरी भरतकाम|सोपी धुलाई",
      imageUri = "drawable:img_clothing_kurti",
      sku = "JH-CL-101",
      rating = 4.8f,
    ),
    ProductEntity(
      nameEn = "Rose-Gold Watch & Brass Bangle Set",
      nameMr = "रोझ-गोल्ड घड्याळ व ब्रास बांगड्यांचा सेट",
      categoryKey = ProductCategory.ACCESSORIES.key,
      basePrice = 520,
      defaultMargin = 180,
      stockQty = 14,
      isFeatured = true,
      descriptionEn = "Minimalist mesh-strap rose-gold quartz wristwatch paired with two hammered handcrafted brass cuff bangles. Comes neatly packed in a gift-ready box.",
      descriptionMr = "आकर्षक रोझ-गोल्ड मेश स्ट्रॅप घड्याळ आणि त्यासोबत हाताने घडवलेल्या दोन ब्रास बांगड्या. गिफ्ट बॉक्समध्ये उपलब्ध — भेट देण्यासाठी व स्वतःसाठी उत्तम.",
      highlightsEn = "Japanese Quartz Movement|Adjustable Mesh Strap|2 Handcrafted Brass Cuffs|Gift Box Included",
      highlightsMr = "अचूक क्वार्ट्झ मशीन|अॅडजस्टेबल मेश बेल्ट|२ हस्तनिर्मित ब्रास बांगड्या|गिफ्ट बॉक्ससह",
      imageUri = "drawable:img_accessories_watch",
      sku = "JH-AC-204",
      rating = 4.7f,
    ),
    ProductEntity(
      nameEn = "Hammered Pure Copper Bottle & Diya Set",
      nameMr = "हॅमर्ड शुद्ध तांब्याची बाटली व पितळी दिवा",
      categoryKey = ProductCategory.HOME.key,
      basePrice = 790,
      defaultMargin = 260,
      stockQty = 10,
      isFeatured = true,
      descriptionEn = "1-litre leakproof hammered pure copper water bottle crafted for daily Ayurvedic wellness, bundled with a traditional carved brass diya lamp for your home mandir.",
      descriptionMr = "आयुर्वेदिक आरोग्यासाठी १ लिटरची शुद्ध तांब्याची लिकप्रूफ बाटली आणि देवघरासाठी सुंदर नक्षीदार पितळी समई-दिवा सेट. घरासाठी व सणावारांच्या भेटीसाठी सर्वोत्तम.",
      highlightsEn = "1 Litre Pure Copper|Leakproof Silicone Seal|Carved Brass Diya Included|Anti-Tarnish Polish",
      highlightsMr = "१ लिटर शुद्ध तांबे|लिकप्रूफ झाकण|नक्षीदार पितळी दिवा सोबत|टिकाऊ फिनिश",
      imageUri = "drawable:img_home_copper",
      sku = "JH-HM-308",
      rating = 4.9f,
    ),
    ProductEntity(
      nameEn = "Organic Spice & Herbal Care Hamper",
      nameMr = "सेंद्रिय मसाले व हर्बल केअर हॅम्पर",
      categoryKey = ProductCategory.ESSENTIALS.key,
      basePrice = 420,
      defaultMargin = 130,
      stockQty = 25,
      isFeatured = true,
      descriptionEn = "Everyday wellness hamper with two airtight amber glass masala jars, two handmade sandalwood & lavender soaps, and a reusable woven cotton pouch.",
      descriptionMr = "रोजच्या वापरासाठी उत्तम हॅम्पर: दोन हवाबंद अंबर काचेच्या मसाल्याच्या बरण्या, दोन नैसर्गिक चंदन-लॅव्हेंडर साबण आणि पुन्हा वापरता येणारी कॉटन पिशवी.",
      highlightsEn = "2 Airtight Glass Jars|2 Handmade Herbal Soaps|Reusable Cotton Pouch|No Harsh Chemicals",
      highlightsMr = "२ हवाबंद काचेच्या बरण्या|२ नैसर्गिक हर्बल साबण|पुनर्वापरयोग्य कॉटन बॅग|रसायनमुक्त",
      imageUri = "drawable:img_essentials_kit",
      sku = "JH-ES-402",
      rating = 4.6f,
    ),
    ProductEntity(
      nameEn = "Paithani-Border Daily Cotton Kurti",
      nameMr = "पैठणी काठ डेली कॉटन कुर्ती",
      categoryKey = ProductCategory.CLOTHING.key,
      basePrice = 480,
      defaultMargin = 170,
      stockQty = 4,
      isFeatured = false,
      descriptionEn = "Lightweight breathable cotton kurti finished with subtle traditional weaving at the borders. Ideal for office wear, college, and festive mornings.",
      descriptionMr = "ऑफिस, कॉलेज आणि घरगुती कार्यक्रमांसाठी हलकी व आरामदायी कॉटन कुर्ती. काठावर पारंपरिक विणकाम केलेले सुंदर डिझाईन.",
      highlightsEn = "100% Breathable Cotton|Color-Fast Dye|Side Pocket Included|Tailored Regular Fit",
      highlightsMr = "१००% शुद्ध कॉटन|रंग न जाणारे कापड|साईड पॉकेट उपलब्ध|उत्तम फिटिंग",
      imageUri = "drawable:img_clothing_kurti",
      sku = "JH-CL-109",
      rating = 4.5f,
    ),
    ProductEntity(
      nameEn = "Minimalist Brass Cuff Duo (Free Size)",
      nameMr = "आकर्षक ब्रास बँगल जोडी (फ्री साईझ)",
      categoryKey = ProductCategory.ACCESSORIES.key,
      basePrice = 240,
      defaultMargin = 110,
      stockQty = 20,
      isFeatured = false,
      descriptionEn = "Open-ended adjustable brushed brass bangles with hammered artisan finish. Lightweight, skin-friendly, and matches both sarees and western outfits.",
      descriptionMr = "हाताने ठोककाम केलेल्या हलक्या आणि स्टायलिश ब्रास बांगड्यांची जोडी. साडी आणि वेस्टर्न दोन्ही कपड्यांवर खुलून दिसते.",
      highlightsEn = "Adjustable Free Size|Skin-Friendly Finish|Set of 2 Bangles|Tarnish-Resistant Coat",
      highlightsMr = "अॅडजस्टेबल फ्री साईझ|त्वचेसाठी सुरक्षित|२ बांगड्यांचा सेट|दीर्घकाळ चमक",
      imageUri = "drawable:img_accessories_watch",
      sku = "JH-AC-215",
      rating = 4.6f,
    ),
    ProductEntity(
      nameEn = "Traditional Brass Puja Diya (Heavy)",
      nameMr = "पारंपरिक जड पितळी पूजा दिवा",
      categoryKey = ProductCategory.HOME.key,
      basePrice = 290,
      defaultMargin = 110,
      stockQty = 3,
      isFeatured = false,
      descriptionEn = "Solid die-cast brass table diya with intricately carved floral crest backplate. Designed for steady oil holding and effortless cleaning.",
      descriptionMr = "देवघरासाठी भरभक्कम जड पितळेचा दिवा. आकर्षक नक्षीदार डिझाईन, जास्त तेल बसणारी खोल वाटी आणि स्वच्छ करण्यास सोपा.",
      highlightsEn = "Solid Heavy Brass|Deep Oil Basin|Easy-Polish Surface|Handmade in Maharashtra",
      highlightsMr = "भक्कम जड पितळ|खोल तेल वाटी|स्वच्छ करण्यास सोपा|महाराष्ट्रातील हस्तकला",
      imageUri = "drawable:img_home_copper",
      sku = "JH-HM-319",
      rating = 4.8f,
    ),
    ProductEntity(
      nameEn = "Natural Sandalwood Bath Bar Pack (4x)",
      nameMr = "नैसर्गिक चंदन हर्बल साबण (४ पॅक)",
      categoryKey = ProductCategory.ESSENTIALS.key,
      basePrice = 195,
      defaultMargin = 85,
      stockQty = 0,
      markedOutOfStock = true,
      isFeatured = false,
      descriptionEn = "Cold-processed handmade sandalwood and lavender bath soap bars enriched with coconut oil and shea butter. Gentle for everyday family use.",
      descriptionMr = "खोबरेल तेल आणि शिया बटरयुक्त नैसर्गिक चंदन व लॅव्हेंडर साबण. सर्व कुटुंबाच्या दैनंदिन वापरासाठी मऊ व सुरक्षित.",
      highlightsEn = "Pack of 4 Bars (100g each)|Cold-Processed Formula|Paraben & Sulfate Free|Mild Natural Fragrance",
      highlightsMr = "४ साबणांचा पॅक (प्रत्येकी १०० ग्रॅम)|पॅराबेन-मुक्त|सौम्य नैसर्गिक सुगंध|त्वचेला मऊपणा",
      imageUri = "drawable:img_essentials_kit",
      sku = "JH-ES-414",
      rating = 4.7f,
    ),
  )

  fun sampleOrders(productsBySku: Map<String, ProductEntity>): List<Pair<OrderEntity, List<OrderItemEntity>>> {
    val now = System.currentTimeMillis()
    val hour = 3_600_000L
    val kurta = productsBySku["JH-CL-101"]
    val watch = productsBySku["JH-AC-204"]
    val copper = productsBySku["JH-HM-308"]

    val list = mutableListOf<Pair<OrderEntity, List<OrderItemEntity>>>()
    if (kurta != null && watch != null) {
      val item1 = OrderItemEntity(
        orderId = 0,
        productId = kurta.id,
        productNameEn = kurta.nameEn,
        productNameMr = kurta.nameMr,
        imageUri = kurta.imageUri,
        quantity = 1,
        basePrice = kurta.basePrice,
        sellingPrice = 890,
      )
      val item2 = OrderItemEntity(
        orderId = 0,
        productId = watch.id,
        productNameEn = watch.nameEn,
        productNameMr = watch.nameMr,
        imageUri = watch.imageUri,
        quantity = 1,
        basePrice = watch.basePrice,
        sellingPrice = 720,
      )
      val total = item1.lineTotal + item2.lineTotal
      val base = (item1.basePrice * item1.quantity) + (item2.basePrice * item2.quantity)
      list.add(
        OrderEntity(
          orderCode = "JH-2041",
          customerName = "Snehal Kulkarni",
          customerPhone = "9822045123",
          deliveryAddress = "Flat 302, Sai Residency, Kothrud, Pune 411038",
          statusKey = OrderStatus.PENDING.key,
          totalAmount = total,
          totalBaseCost = base,
          totalProfit = total - base,
          createdAt = now - (3 * hour),
          updatedAt = now - (3 * hour),
        ) to listOf(item1, item2)
      )
    }
    if (copper != null) {
      val item = OrderItemEntity(
        orderId = 0,
        productId = copper.id,
        productNameEn = copper.nameEn,
        productNameMr = copper.nameMr,
        imageUri = copper.imageUri,
        quantity = 2,
        basePrice = copper.basePrice,
        sellingPrice = 1099,
      )
      val total = item.lineTotal
      val base = item.basePrice * item.quantity
      list.add(
        OrderEntity(
          orderCode = "JH-2038",
          customerName = "Rohan Deshmukh",
          customerPhone = "9765123490",
          deliveryAddress = "Near Shivaji Chowk, College Road, Nashik 422005",
          statusKey = OrderStatus.DELIVERED.key,
          totalAmount = total,
          totalBaseCost = base,
          totalProfit = total - base,
          createdAt = now - (28 * hour),
          updatedAt = now - (6 * hour),
        ) to listOf(item)
      )
    }
    return list
  }
}
