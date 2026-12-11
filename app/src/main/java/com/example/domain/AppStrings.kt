package com.example.domain

import com.example.data.prefs.AppLanguage

data class LocalizedText(
    val en: String,
    val hi: String
)

fun AppLanguage.t(en: String, hi: String): String = if (this == AppLanguage.HI) hi else en

object AppStrings {
    fun appTitle(lang: AppLanguage) = lang.t("Apna Packers & Movers", "अपना पैकर्स एंड मूवर्स")
    fun tagline(lang: AppLanguage) = lang.t(
        "Trusted Home, Office & Vehicle Shifting Across India",
        "पूरे भारत में सुरक्षित घर, ऑफिस और वाहन शिफ्टिंग"
    )
    fun customerRole(lang: AppLanguage) = lang.t("Customer", "ग्राहक")
    fun adminRole(lang: AppLanguage) = lang.t("Owner Admin", "मालिक (एडमिन)")
    fun driverRole(lang: AppLanguage) = lang.t("Driver & Staff", "ड्राइवर और स्टाफ")

    fun home(lang: AppLanguage) = lang.t("Home", "होम")
    fun bookMove(lang: AppLanguage) = lang.t("Book Move", "बुक करें")
    fun myBookings(lang: AppLanguage) = lang.t("Bookings", "बुकिंग")
    fun support(lang: AppLanguage) = lang.t("Support", "सहायता")

    fun dashboard(lang: AppLanguage) = lang.t("Dashboard", "डैशबोर्ड")
    fun orders(lang: AppLanguage) = lang.t("Orders", "ऑर्डर")
    fun fleet(lang: AppLanguage) = lang.t("Drivers", "ड्राइवर")
    fun finance(lang: AppLanguage) = lang.t("Finance", "वित्त")
    fun manage(lang: AppLanguage) = lang.t("Manage", "प्रबंधन")

    fun assignedJobs(lang: AppLanguage) = lang.t("Active Jobs", "सक्रिय कार्य")
    fun jobHistory(lang: AppLanguage) = lang.t("History", "इतिहास")
    fun profile(lang: AppLanguage) = lang.t("Profile", "प्रोफ़ाइल")

    fun loginTitle(lang: AppLanguage) = lang.t("Mobile Number Login", "मोबाइल नंबर से लॉगिन करें")
    fun sendOtp(lang: AppLanguage) = lang.t("Send 6-Digit OTP", "6-अंकीय OTP भेजें")
    fun verifyAndContinue(lang: AppLanguage) = lang.t("Verify OTP & Continue", "OTP सत्यापित करें")
    fun logout(lang: AppLanguage) = lang.t("Logout", "लॉगआउट")
}
