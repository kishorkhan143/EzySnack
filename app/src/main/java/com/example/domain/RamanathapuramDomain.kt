package com.example.domain

/**
 * Ramanathapuram district pincode serviceability, batch expiry protection,
 * and same-day perishable delivery slots.
 */
data class ServiceabilityResult(
    val serviceable: Boolean,
    val areaNameEn: String,
    val areaNameTa: String,
    val estimatedMinutes: Int,
    val sameDayDairyAvailable: Boolean,
    val messageEn: String,
    val messageTa: String
)

data class DeliverySlotOption(
    val id: String,
    val labelEn: String,
    val labelTa: String,
    val tagEn: String,
    val tagTa: String,
    val sameDay: Boolean
)

object RamanathapuramServiceability {

    private val serviceablePincodes: Map<String, Pair<String, String>> = mapOf(
        "623501" to ("Ramanathapuram Town" to "இராமநாதபுரம் நகர்"),
        "623503" to ("Kenikarai & Bharathi Nagar" to "கேணிக்கரை & பாரதி நகர்"),
        "623504" to ("Collectorate & Pattinamkathan" to "ஆட்சியர் அலுவலகம் & பட்டினம்காத்தான்"),
        "623513" to ("Devipattinam" to "தேவிப்பட்டினம்"),
        "623517" to ("Kilakarai" to "கீழக்கரை"),
        "623518" to ("Mandapam" to "மண்டபம்"),
        "623526" to ("Rameswaram" to "இராமேஸ்வரம்"),
        "623529" to ("Thangachimadam" to "தங்கச்சிமடம்"),
        "623536" to ("Uchipuli" to "உச்சிப்புளி"),
        "623707" to ("Paramakudi" to "பரமக்குடி"),
        "623701" to ("Mudukulathur" to "முதுகுளத்தூர்"),
        "623603" to ("Kamuthi" to "கமுதி")
    )

    val quickAreas: List<Triple<String, String, String>> = listOf(
        Triple("623501", "Ramanathapuram Town", "இராமநாதபுரம் நகர்"),
        Triple("623503", "Kenikarai", "கேணிக்கரை"),
        Triple("623504", "Pattinamkathan", "பட்டினம்காத்தான்"),
        Triple("623517", "Kilakarai", "கீழக்கரை"),
        Triple("623707", "Paramakudi", "பரமக்குடி"),
        Triple("623526", "Rameswaram", "இராமேஸ்வரம்")
    )

    fun checkPincode(rawPincode: String): ServiceabilityResult {
        val pincode = rawPincode.trim()
        if (!Regex("^[0-9]{6}$").matches(pincode)) {
            return ServiceabilityResult(
                serviceable = false,
                areaNameEn = "",
                areaNameTa = "",
                estimatedMinutes = 0,
                sameDayDairyAvailable = false,
                messageEn = "Enter a valid 6-digit Indian pincode.",
                messageTa = "சரியான 6 இலக்க அஞ்சல் குறியீட்டை உள்ளிடவும்."
            )
        }
        val exact = serviceablePincodes[pincode]
        if (exact != null) {
            val isCoreTown = pincode in setOf("623501", "623503", "623504")
            return ServiceabilityResult(
                serviceable = true,
                areaNameEn = exact.first,
                areaNameTa = exact.second,
                estimatedMinutes = if (isCoreTown) 35 else 65,
                sameDayDairyAvailable = true,
                messageEn = "Delivering fresh to ${exact.first} in ~${if (isCoreTown) 35 else 65} mins",
                messageTa = "${exact.second} பகுதிக்கு ~${if (isCoreTown) 35 else 65} நிமிடங்களில் டெலிவரி"
            )
        }
        if (pincode.startsWith("623")) {
            return ServiceabilityResult(
                serviceable = true,
                areaNameEn = "Ramanathapuram District ($pincode)",
                areaNameTa = "இராமநாதபுரம் மாவட்டம் ($pincode)",
                estimatedMinutes = 90,
                sameDayDairyAvailable = true,
                messageEn = "Serviceable across Ramanathapuram district ($pincode)",
                messageTa = "இராமநாதபுரம் மாவட்டத்தில் டெலிவரி உள்ளது ($pincode)"
            )
        }
        return ServiceabilityResult(
            serviceable = false,
            areaNameEn = "",
            areaNameTa = "",
            estimatedMinutes = 0,
            sameDayDairyAvailable = false,
            messageEn = "Currently delivering only in Ramanathapuram district (623xxx).",
            messageTa = "தற்போது இராமநாதபுரம் மாவட்டத்திற்கு (623xxx) மட்டுமே டெலிவரி."
        )
    }

    val deliverySlots: List<DeliverySlotOption> = listOf(
        DeliverySlotOption(
            id = "slot_express",
            labelEn = "Express Same-Day (45–60 mins)",
            labelTa = "விரைவு டெலிவரி (45–60 நிமிடம்)",
            tagEn = "Fresh Dairy Priority",
            tagTa = "பால் பொருள் முன்னுரிமை",
            sameDay = true
        ),
        DeliverySlotOption(
            id = "slot_evening",
            labelEn = "Today, 5:00 PM – 8:00 PM",
            labelTa = "இன்று, மாலை 5:00 – 8:00",
            tagEn = "Same-Day Slot",
            tagTa = "இன்றைய நேரம்",
            sameDay = true
        ),
        DeliverySlotOption(
            id = "slot_morning",
            labelEn = "Tomorrow, 7:00 AM – 10:00 AM",
            labelTa = "நாளை, காலை 7:00 – 10:00",
            tagEn = "Farm Morning Batch",
            tagTa = "காலை புதிய தொகுப்பு",
            sameDay = false
        ),
        DeliverySlotOption(
            id = "slot_midday",
            labelEn = "Tomorrow, 12:00 PM – 3:00 PM",
            labelTa = "நாளை, மதியம் 12:00 – 3:00",
            tagEn = "Scheduled",
            tagTa = "திட்டமிட்ட நேரம்",
            sameDay = false
        )
    )
}

/**
 * Prevents expired perishable dairy or mithai stock from ever being added or checked out.
 * Dates are ISO-8601 "YYYY-MM-DD" strings for deterministic, timezone-safe lexical comparison.
 */
object FreshnessGuard {
    fun isExpired(expiryDateIso: String, todayIso: String): Boolean {
        if (expiryDateIso.length != 10 || todayIso.length != 10) return false
        return expiryDateIso < todayIso
    }

    fun isPurchasable(stockQty: Int, expiryDateIso: String, todayIso: String): Boolean {
        return stockQty > 0 && !isExpired(expiryDateIso, todayIso)
    }
}
