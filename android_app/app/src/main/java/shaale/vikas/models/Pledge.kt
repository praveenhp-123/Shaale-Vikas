package shaale.vikas.models

data class Pledge(
    var id: String = "",
    var needId: String = "",
    var userId: String = "",
    var userName: String = "",
    var amount: Double = 0.0,
    var timestamp: Long = System.currentTimeMillis()
)
