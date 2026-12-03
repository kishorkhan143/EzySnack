package com.example.data

import com.example.domain.AppThemeMode
import com.example.domain.CmsBanner
import com.example.domain.NutritionInfo
import com.example.domain.Product
import com.example.domain.ProductCategory
import com.example.domain.ProductVariant

/**
 * Authoritative Ramanathapuram local market product catalog and CMS hero banners.
 * All monetary figures are strictly integer paise (1 INR = 100 paise).
 * Batch freshness dates align with the current local calendar (2026-12-02).
 */
object RamanathapuramCatalogSeed {

    const val TODAY_ISO = "2026-12-02"
    const val STORE_FSSAI = "12423018000452"
    const val STORE_GSTIN = "33AABCS4821R1Z9"

    val banners: List<CmsBanner> = listOf(
        CmsBanner(
            id = "banner_natural_dairy",
            kickerEn = "NATURAL FARMS • TRADITIONAL METHODS",
            kickerTa = "இயற்கை பண்ணைகள் • பாரம்பரிய முறைகள்",
            headlineEn = "Pure & Natural,\ncrafted in\nRamanathapuram",
            headlineTa = "சுத்தமான இயற்கை,\nஇராமநாதபுரத்தின்\nபாரம்பரிய சுவை",
            taglineEn = "Taste the tradition",
            taglineTa = "பாரம்பரிய சுவையை உணருங்கள்",
            ctaEn = "Shop Now",
            ctaTa = "இப்போது வாங்கு",
            targetCategory = ProductCategory.FRESH_DAIRY,
            imageKey = "hero_matka_curd",
            themeHint = AppThemeMode.NATURAL_GREEN
        ),
        CmsBanner(
            id = "banner_luxe_mithai",
            kickerEn = "NATURAL FARMS • TRADITIONAL METHODS",
            kickerTa = "இயற்கை பண்ணைகள் • பாரம்பரிய முறைகள்",
            headlineEn = "Luxury Handcrafted\nMithai, crafted in\nRamanathapuram",
            headlineTa = "கைவினை பாரம்பரிய\nஇனிப்புகள்,\nஇராமநாதபுரம்",
            taglineEn = "Taste the exquisite tradition",
            taglineTa = "அருமையான பாரம்பரிய சுவை",
            ctaEn = "Shop Now",
            ctaTa = "இப்போது வாங்கு",
            targetCategory = ProductCategory.LUXE_SWEETS,
            imageKey = "hero_luxe_mithai",
            themeHint = AppThemeMode.LUXE_GOLD
        ),
        CmsBanner(
            id = "banner_silver_snacks",
            kickerEn = "CURATED SELECTION • EXPRESS DELIVERY",
            kickerTa = "தேர்ந்தெடுக்கப்பட்டவை • விரைவு டெலிவரி",
            headlineEn = "Pure & Natural,\ncrafted in\nRamanathapuram",
            headlineTa = "சுத்தமான சுவை,\nஇராமநாதபுரம்\nசிறப்பு தேர்வு",
            taglineEn = "Taste the Tradition",
            taglineTa = "பாரம்பரியத்தை சுவைக்க",
            ctaEn = "Shop Now",
            ctaTa = "இப்போது வாங்கு",
            targetCategory = ProductCategory.IMPORT_SNACKS,
            imageKey = "hero_matka_curd",
            themeHint = AppThemeMode.SILVER_MONOCHROME
        ),
        CmsBanner(
            id = "banner_festive_combos",
            kickerEn = "FESTIVE GIFTING • SAME-DAY BATCH",
            kickerTa = "பண்டிகை பரிசுகள் • இன்றைய தொகுப்பு",
            headlineEn = "Heritage Ghee &\nPalkova Gift Boxes",
            headlineTa = "பாரம்பரிய நெய் &\nபால்கோவா பரிசு பெட்டி",
            taglineEn = "Save 15% with code RAMNAD15",
            taglineTa = "RAMNAD15 குறியீட்டில் 15% சேமிப்பு",
            ctaEn = "Explore Gifts",
            ctaTa = "பரிசுகள் காண்க",
            targetCategory = ProductCategory.GIFTS_COMBOS,
            imageKey = "hero_luxe_mithai",
            themeHint = null
        )
    )

    val products: List<Product> = listOf(
        // --- FRESH DAIRY ---
        Product(
            id = "prod_cow_ghee",
            category = ProductCategory.FRESH_DAIRY,
            nameEn = "Pure Cow Ghee",
            nameTa = "சுத்தமான பசு நெய்",
            subtitleEn = "Slow-churned Bilona A2 aroma",
            subtitleTa = "பாரம்பரிய பிலோனா மணம் கொண்ட நெய்",
            descriptionEn = "Hand-churned from free-grazing Ramanathapuram farm cow milk in small iron kadhai batches. Rich granular texture with deep golden aroma and zero preservatives.",
            descriptionTa = "இராமநாதபுரம் பண்ணை பசு பாலில் இருந்து சிறிய தொகுப்புகளாக காய்ச்சப்பட்ட மணமணக்கும் சுத்தமான நெய். எந்த ரசாயனமும் சேர்க்கப்படவில்லை.",
            imageKey = "cow_ghee",
            discountPercent = 0,
            variants = listOf(
                ProductVariant("ghee_250ml", "250 ml", 24000L, 24000L, 40),
                ProductVariant("ghee_500ml", "500 ml", 46500L, 46500L, 28),
                ProductVariant("ghee_1l", "1 Litre", 89000L, 92000L, 14)
            ),
            packedDateIso = "2026-12-01",
            expiryDateIso = "2027-05-31",
            shelfLifeEn = "6 months from packing",
            shelfLifeTa = "பேக் செய்த நாளிலிருந்து 6 மாதங்கள்",
            batchNumber = "RMN-GH-261201",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "04059020",
            gstPercent = 12,
            nutrition = NutritionInfo(898, "0.2 g", "0.0 g", "99.5 g", "0.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.NATURAL_GREEN,
            lowestPriceDeal = true,
            ratingAvg = 4.9,
            reviewCount = 148
        ),
        Product(
            id = "prod_matka_curd",
            category = ProductCategory.FRESH_DAIRY,
            nameEn = "Earthen Matka Curd",
            nameTa = "மண்பானை தயிர்",
            subtitleEn = "Set overnight in terracotta clay pots",
            subtitleTa = "இரவு முழுவதும் மண்பானையில் உறைந்த கெட்டி தயிர்",
            descriptionEn = "Thick, naturally sweet malai curd fermented gently in breathable Ramanathapuram terracotta pots that absorb excess whey for velvety spoonable richness.",
            descriptionTa = "இராமநாதபுரம் மண்பானையில் இயற்கையாக உறைந்த கெட்டி, இனிப்பு சுவை கொண்ட ஆடை தயிர். தினசரி காலை புதிதாக தயாரிக்கப்படுகிறது.",
            imageKey = "matka_curd",
            discountPercent = 0,
            variants = listOf(
                ProductVariant("curd_400g", "400 g Pot", 8500L, 8500L, 35),
                ProductVariant("curd_800g", "800 g Family Pot", 16000L, 17500L, 18)
            ),
            packedDateIso = "2026-12-02",
            expiryDateIso = "2026-12-05",
            shelfLifeEn = "Best within 3 days refrigerated",
            shelfLifeTa = "குளிர்பதனத்தில் 3 நாட்களுக்குள் சிறந்தது",
            batchNumber = "RMN-MC-261202",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "04039010",
            gstPercent = 5,
            nutrition = NutritionInfo(98, "4.2 g", "5.1 g", "6.4 g", "4.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.NATURAL_GREEN,
            lowestPriceDeal = true,
            ratingAvg = 4.9,
            reviewCount = 214
        ),
        Product(
            id = "prod_farm_milk",
            category = ProductCategory.FRESH_DAIRY,
            nameEn = "Farm Fresh Cow Milk",
            nameTa = "பண்ணை புதிய பசும்பால்",
            subtitleEn = "Unadulterated morning glass bottle",
            subtitleTa = "கலப்படமில்லாத காலை கண்ணாடி பாட்டில் பால்",
            descriptionEn = "Chilled within 2 hours of milking from local Ramanathapuram dairies and sealed in sanitized glass bottles. Zero milk powder or preservatives.",
            descriptionTa = "உள்ளூர் பண்ணைகளில் இருந்து கறந்த 2 மணி நேரத்தில் குளிரூட்டப்பட்டு சுத்தமான கண்ணாடி பாட்டிலில் வழங்கப்படும் பசும்பால்.",
            imageKey = "matka_curd",
            discountPercent = 10,
            variants = listOf(
                ProductVariant("milk_500ml", "500 ml Bottle", 4000L, 4500L, 50),
                ProductVariant("milk_1l", "1 Litre Bottle", 7600L, 8500L, 45)
            ),
            packedDateIso = "2026-12-02",
            expiryDateIso = "2026-12-04",
            shelfLifeEn = "Best within 48 hours",
            shelfLifeTa = "48 மணி நேரத்திற்குள் சிறந்தது",
            batchNumber = "RMN-ML-261202",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "04011000",
            gstPercent = 0,
            nutrition = NutritionInfo(65, "3.4 g", "4.8 g", "3.8 g", "4.8 g"),
            sameDayEligible = true,
            lowestPriceDeal = true,
            ratingAvg = 4.8,
            reviewCount = 96
        ),

        // --- TRADITIONAL SWEETS (MITHAI) ---
        Product(
            id = "prod_palkova",
            category = ProductCategory.LUXE_SWEETS,
            nameEn = "Premium Palkova",
            nameTa = "சிறப்பு பால்கோவா",
            subtitleEn = "Slow-simmered wood-fire milk fudge",
            subtitleTa = "மெதுவாக காய்ச்சப்பட்ட பாரம்பரிய பால்கோவா",
            descriptionEn = "Crafted from 4 litres of full-cream cow milk reduced gently with unrefined cane sugar and a touch of green cardamom for a melt-in-mouth heirloom sweet.",
            descriptionTa = "சுத்தமான பசும்பாலை மெதுவாக சுண்டக்காய்ச்சி, நாட்டு சர்க்கரை மற்றும் ஏலக்காய் சேர்த்து தயாரிக்கப்படும் சிறப்பு பால்கோவா.",
            imageKey = "luxe_mithai",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("palkova_250g", "250 g Tin", 17000L, 20000L, 32),
                ProductVariant("palkova_500g", "500 g Tin", 32300L, 38000L, 20),
                ProductVariant("palkova_1kg", "1 kg Festive Box", 62900L, 74000L, 10)
            ),
            packedDateIso = "2026-12-02",
            expiryDateIso = "2026-12-12",
            shelfLifeEn = "10 days fresh at room temperature",
            shelfLifeTa = "10 நாட்கள் சுவை மாறாமல் இருக்கும்",
            batchNumber = "RMN-PK-261202",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "21069099",
            gstPercent = 5,
            nutrition = NutritionInfo(392, "10.5 g", "54.0 g", "14.8 g", "36.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.NATURAL_GREEN,
            lowestPriceDeal = true,
            ratingAvg = 4.9,
            reviewCount = 189
        ),
        Product(
            id = "prod_ghee_ladoo",
            category = ProductCategory.LUXE_SWEETS,
            nameEn = "Ghee Ladoo",
            nameTa = "நெய் லட்டு",
            subtitleEn = "Saffron roasted besan & pure cow ghee",
            subtitleTa = "குங்குமப்பூ மற்றும் சுத்தமான நெய் லட்டு",
            descriptionEn = "Golden boondi pearls soaked in Kashmiri saffron syrup, folded with roasted cashews, raisins, and generous spoonfuls of our house pure cow ghee.",
            descriptionTa = "காஷ்மீர் குங்குமப்பூ பாகில் ஊறிய தங்க பூந்தி, முந்திரி, திராட்சை மற்றும் சுத்தமான பசு நெய் சேர்த்த பாரம்பரிய லட்டு.",
            imageKey = "luxe_mithai",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("ladoo_250g", "250 g Box", 18700L, 22000L, 25),
                ProductVariant("ladoo_500g", "500 g Royal Box", 35700L, 42000L, 15),
                ProductVariant("ladoo_1kg", "1 kg Celebration Box", 68000L, 80000L, 8)
            ),
            packedDateIso = "2026-12-01",
            expiryDateIso = "2026-12-16",
            shelfLifeEn = "15 days in airtight gift box",
            shelfLifeTa = "காற்றுப்புகாத பெட்டியில் 15 நாட்கள்",
            batchNumber = "RMN-GL-261201",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "21069099",
            gstPercent = 5,
            nutrition = NutritionInfo(445, "7.2 g", "56.0 g", "21.4 g", "32.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.LUXE_GOLD,
            ratingAvg = 4.8,
            reviewCount = 112
        ),
        Product(
            id = "prod_kaju_katli",
            category = ProductCategory.LUXE_SWEETS,
            nameEn = "Assorted Kaju Katli",
            nameTa = "காஜு கத்லி",
            subtitleEn = "Goan W180 cashews with silver leaf",
            subtitleTa = "முதல் தர முந்திரி மற்றும் வெள்ளி இதழ் காஜு கத்லி",
            descriptionEn = "Silky diamond-cut cashew fudge stone-ground from whole W180 cashews with delicate rose-water aroma and food-grade edible silver varq.",
            descriptionTa = "முழு W180 முந்திரியை நுணுக்கமாக அரைத்து பன்னீர் மணம் மற்றும் உண்ணக்கூடிய வெள்ளி இதழுடன் தயாரிக்கப்பட்ட காஜு கத்லி.",
            imageKey = "luxe_mithai",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("kaju_250g", "250 g Box", 29750L, 35000L, 22),
                ProductVariant("kaju_500g", "500 g Velvet Box", 57800L, 68000L, 14)
            ),
            packedDateIso = "2026-12-01",
            expiryDateIso = "2026-12-21",
            shelfLifeEn = "20 days fresh sealed",
            shelfLifeTa = "20 நாட்கள் புத்துணர்ச்சியுடன்",
            batchNumber = "RMN-KK-261201",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "21069099",
            gstPercent = 5,
            nutrition = NutritionInfo(470, "11.0 g", "48.0 g", "26.0 g", "28.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.LUXE_GOLD,
            ratingAvg = 4.9,
            reviewCount = 164
        ),

        // --- GIFTS & COMBOS ---
        Product(
            id = "prod_badam_rose_milk",
            category = ProductCategory.GIFTS_COMBOS,
            nameEn = "Badam & Rose Milk",
            nameTa = "பாதாம் & ரோஸ் மில்க்",
            subtitleEn = "Chilled Ramanathapuram signature duo",
            subtitleTa = "குளிர்ந்த பாதாம் மற்றும் பன்னீர் ரோஸ் மில்க்",
            descriptionEn = "Velvety stone-ground California almond saffron milk paired with fragrant Damask rose petal chilled farm milk. Served chilled in glass bottles.",
            descriptionTa = "குங்குமப்பூ பாதாம் பால் மற்றும் மணமணக்கும் பன்னீர் ரோஸ் மில்க் ஜோடி. சுத்தமான கண்ணாடி பாட்டிலில் குளிரூட்டி வழங்கப்படுகிறது.",
            imageKey = "matka_curd",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("brm_2x250", "Pack of 2 (500 ml)", 13600L, 16000L, 30),
                ProductVariant("brm_4x250", "Family Pack of 4 (1 L)", 25500L, 30000L, 18)
            ),
            packedDateIso = "2026-12-02",
            expiryDateIso = "2026-12-04",
            shelfLifeEn = "Serve chilled within 48 hours",
            shelfLifeTa = "48 மணி நேரத்திற்குள் குளிர்ச்சியாக அருந்தவும்",
            batchNumber = "RMN-BR-261202",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "22029930",
            gstPercent = 12,
            nutrition = NutritionInfo(142, "4.8 g", "18.2 g", "5.5 g", "13.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.NATURAL_GREEN,
            lowestPriceDeal = true,
            ratingAvg = 4.8,
            reviewCount = 132
        ),
        Product(
            id = "prod_honey_dry_fruit",
            category = ProductCategory.GIFTS_COMBOS,
            nameEn = "Pure Honey Dry Fruit Mix",
            nameTa = "தேன் உலர் பழ கலவை",
            subtitleEn = "Wild forest honey with figs, almonds & pistachios",
            subtitleTa = "காட்டுத்தேன், அத்திப்பழம், பாதாம் & பிஸ்தா",
            descriptionEn = "Raw multifloral Western Ghats honey steeped generously with crunchy roasted almonds, Kashmiri walnuts, golden raisins, and sweet figs.",
            descriptionTa = "மேற்கு தொடர்ச்சி மலை காட்டுத்தேனில் ஊறிய பாதாம், முந்திரி, அத்திப்பழம் மற்றும் உலர் திராட்சை சத்தான கலவை.",
            imageKey = "cow_ghee",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("hdf_250g", "250 g Glass Jar", 33150L, 39000L, 26),
                ProductVariant("hdf_500g", "500 g Luxury Jar", 62900L, 74000L, 12)
            ),
            packedDateIso = "2026-11-28",
            expiryDateIso = "2027-08-28",
            shelfLifeEn = "9 months natural preservation",
            shelfLifeTa = "9 மாதங்கள் இயற்கையாக பாதுகாக்கப்படும்",
            batchNumber = "RMN-HD-261128",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "04090000",
            gstPercent = 5,
            nutrition = NutritionInfo(380, "6.4 g", "64.0 g", "11.2 g", "49.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.LUXE_GOLD,
            ratingAvg = 4.9,
            reviewCount = 87
        ),

        // --- IMPORT & PREMIUM SNACKS ---
        Product(
            id = "prod_potato_chips",
            category = ProductCategory.IMPORT_SNACKS,
            nameEn = "Potato Chips",
            nameTa = "உருளைக்கிழங்கு சிப்ஸ்",
            subtitleEn = "Kettle-cooked sea salt wavy crisps",
            subtitleTa = "கடல் உப்பு மொறுமொறு உருளைக்கிழங்கு சிப்ஸ்",
            descriptionEn = "Imported European-style kettle-cooked wavy potato crisps seasoned lightly with Atlantic sea salt for an ultra-clean crunch.",
            descriptionTa = "இறக்குமதி செய்யப்பட்ட தரமான மொறுமொறு உருளைக்கிழங்கு சிப்ஸ், லேசான கடல் உப்பு சுவையுடன்.",
            imageKey = "import_snacks",
            discountPercent = 10,
            variants = listOf(
                ProductVariant("chips_150g", "150 g Pack", 13500L, 15000L, 45),
                ProductVariant("chips_300g", "300 g Party Pack", 25200L, 28000L, 20)
            ),
            packedDateIso = "2026-11-15",
            expiryDateIso = "2027-05-15",
            shelfLifeEn = "6 months nitrogen flushed",
            shelfLifeTa = "6 மாதங்கள் புத்துணர்ச்சி சீல்",
            batchNumber = "RMN-PC-261115",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "20052000",
            gstPercent = 12,
            nutrition = NutritionInfo(536, "6.8 g", "53.0 g", "34.0 g", "1.2 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.SILVER_MONOCHROME,
            lowestPriceDeal = true,
            ratingAvg = 4.7,
            reviewCount = 74
        ),
        Product(
            id = "prod_mixed_nuts",
            category = ProductCategory.IMPORT_SNACKS,
            nameEn = "Mixed Nuts",
            nameTa = "கலவை நட்ஸ்",
            subtitleEn = "Dry-roasted almonds, cashews & pistachios",
            subtitleTa = "வறுத்த பாதாம், முந்திரி & பிஸ்தா",
            descriptionEn = "Oil-free slow-roasted gourmet medley of California almonds, jumbo W240 cashews, Iranian pistachios, and hazelnuts with cracked black pepper.",
            descriptionTa = "எண்ணெய் இல்லாமல் மெதுவாக வறுத்த பாதாம், முந்திரி மற்றும் பிஸ்தா பிரீமியம் கலவை.",
            imageKey = "import_snacks",
            discountPercent = 12,
            variants = listOf(
                ProductVariant("nuts_200g", "200 g Pouch", 28160L, 32000L, 38),
                ProductVariant("nuts_500g", "500 g Tin", 66000L, 75000L, 16)
            ),
            packedDateIso = "2026-11-20",
            expiryDateIso = "2027-05-20",
            shelfLifeEn = "6 months sealed",
            shelfLifeTa = "6 மாதங்கள் சீல் செய்யப்பட்டது",
            batchNumber = "RMN-MN-261120",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "20081990",
            gstPercent = 12,
            nutrition = NutritionInfo(607, "20.0 g", "21.0 g", "54.0 g", "4.2 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.SILVER_MONOCHROME,
            ratingAvg = 4.8,
            reviewCount = 91
        ),
        Product(
            id = "prod_butter_biscuits",
            category = ProductCategory.IMPORT_SNACKS,
            nameEn = "Biscuits",
            nameTa = "வெண்ணெய் பிஸ்கட்",
            subtitleEn = "Danish-style crisp cultured butter cookies",
            subtitleTa = "மொறுமொறுப்பான வெண்ணெய் பிஸ்கட்கள்",
            descriptionEn = "Delicate melt-in-the-mouth golden butter biscuits baked with cultured cream butter and real Madagascar vanilla bean.",
            descriptionTa = "சுத்தமான வெண்ணெய் மற்றும் வெண்ணிலா மணத்துடன் சுடப்பட்ட தங்க நிற பிஸ்கட்கள்.",
            imageKey = "import_snacks",
            discountPercent = 15,
            variants = listOf(
                ProductVariant("bisc_200g", "200 g Tin", 17000L, 20000L, 40),
                ProductVariant("bisc_450g", "450 g Gift Tin", 35700L, 42000L, 18)
            ),
            packedDateIso = "2026-11-18",
            expiryDateIso = "2027-05-18",
            shelfLifeEn = "6 months in airtight tin",
            shelfLifeTa = "6 மாதங்கள் காற்றுப்புகாத டின்னில்",
            batchNumber = "RMN-BB-261118",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "19053100",
            gstPercent = 18,
            nutrition = NutritionInfo(502, "6.1 g", "64.0 g", "25.0 g", "24.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.SILVER_MONOCHROME,
            lowestPriceDeal = true,
            ratingAvg = 4.7,
            reviewCount = 63
        ),
        Product(
            id = "prod_dark_chocolates",
            category = ProductCategory.IMPORT_SNACKS,
            nameEn = "Chocolates",
            nameTa = "சாக்லேட்",
            subtitleEn = "70% Belgian single-origin dark cocoa",
            subtitleTa = "70% பெல்ஜியன் டார்க் சாக்லேட்",
            descriptionEn = "Silky imported 70% dark chocolate bars tempered for a crisp snap with subtle roasted hazelnut notes. Delivered in chilled insulated pouches.",
            descriptionTa = "70% சுத்தமான கோக்கோ கொண்ட இறக்குமதி டார்க் சாக்லேட். குளிரூட்டப்பட்ட பையில் பாதுகாப்பாக டெலிவரி செய்யப்படும்.",
            imageKey = "import_snacks",
            discountPercent = 10,
            variants = listOf(
                ProductVariant("choc_100g", "100 g Bar", 22500L, 25000L, 34),
                ProductVariant("choc_250g", "250 g Assorted", 52200L, 58000L, 15)
            ),
            packedDateIso = "2026-11-10",
            expiryDateIso = "2027-06-10",
            shelfLifeEn = "7 months cool storage",
            shelfLifeTa = "7 மாதங்கள் குளிர்ந்த இடத்தில்",
            batchNumber = "RMN-DC-261110",
            fssaiLicense = STORE_FSSAI,
            hsnCode = "18063200",
            gstPercent = 18,
            nutrition = NutritionInfo(584, "7.8 g", "46.0 g", "42.0 g", "29.0 g"),
            sameDayEligible = true,
            featuredInTheme = AppThemeMode.SILVER_MONOCHROME,
            ratingAvg = 4.9,
            reviewCount = 109
        )
    )

    fun findById(productId: String): Product? = products.firstOrNull { it.id == productId }
}
