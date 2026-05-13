package shaale.vikas.models

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "alumni" // "admin" or "alumni"
)
