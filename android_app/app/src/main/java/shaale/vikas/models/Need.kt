package shaale.vikas.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Need(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var costEstimate: Double = 0.0,
    var pledgedAmount: Double = 0.0,
    var imageUrl: String = "",
    var createdAt: Long = System.currentTimeMillis()
) : Parcelable
