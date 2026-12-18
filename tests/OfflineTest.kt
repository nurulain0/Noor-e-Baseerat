import com.noorebaseerat.zainab.OfflineAssistant
fun main() {
    val doc = "University Notice\nSubmit by 20 December 2026.\nThe project carries 30 marks.\nThe viva is on 22 December."
    check(OfflineAssistant.answer("What is the deadline?", doc).contains("20 December"))
    check(OfflineAssistant.answer("How many marks?", doc).contains("30 marks"))
    check(OfflineAssistant.answer("When is the viva?", doc).contains("22 December"))
    check(OfflineAssistant.answer("What is the fee?", doc).contains("could not find"))
    check(OfflineAssistant.answer("summarize", doc).contains("University Notice"))
    check(OfflineAssistant.answer("anything", "").contains("Import"))
    check(OfflineAssistant.answer("فیس کیا ہے", "فیس 500 روپے ہے۔").contains("500"))
    check(OfflineAssistant.answer("What is the fee?", "The project fee is PKR 500. The project begins Monday.").contains("PKR 500"))
    check(!OfflineAssistant.answer("What is the project fee?", "The project fee is PKR 500. The project begins Monday.").contains("Monday"))
    check(OfflineAssistant.answer("  ", doc).contains("Enter a question"))
    check(OfflineAssistant.answer("Who is the instructor?", doc).contains("could not find"))
    check(OfflineAssistant.answer("What is the venue?", "The venue is Room 12.").contains("Room 12"))
    check(OfflineAssistant.answer("What is the contact?", "Contact: help@example.org").contains("help@example.org"))
    check(OfflineAssistant.answer("خلاصہ", "یہ ایک نوٹس ہے۔ فیس 500 روپے ہے۔").contains("نوٹس"))
    println("PASS: 14 offline retrieval assertions")
}
