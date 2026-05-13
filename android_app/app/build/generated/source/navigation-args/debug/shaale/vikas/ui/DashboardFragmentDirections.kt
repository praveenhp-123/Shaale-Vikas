package shaale.vikas.ui

import android.os.Bundle
import android.os.Parcelable
import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import java.io.Serializable
import java.lang.UnsupportedOperationException
import kotlin.Int
import kotlin.Suppress
import shaale.vikas.R
import shaale.vikas.models.Need

public class DashboardFragmentDirections private constructor() {
  private data class ActionDashboardFragmentToNeedDetailFragment(
    public val need: Need,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_dashboardFragment_to_needDetailFragment

    public override val arguments: Bundle
      @Suppress("CAST_NEVER_SUCCEEDS")
      get() {
        val result = Bundle()
        if (Parcelable::class.java.isAssignableFrom(Need::class.java)) {
          result.putParcelable("need", this.need as Parcelable)
        } else if (Serializable::class.java.isAssignableFrom(Need::class.java)) {
          result.putSerializable("need", this.need as Serializable)
        } else {
          throw UnsupportedOperationException(Need::class.java.name +
              " must implement Parcelable or Serializable or must be an Enum.")
        }
        return result
      }
  }

  public companion object {
    public fun actionDashboardFragmentToAddEditNeedFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_dashboardFragment_to_addEditNeedFragment)

    public fun actionDashboardFragmentToNeedDetailFragment(need: Need): NavDirections =
        ActionDashboardFragmentToNeedDetailFragment(need)

    public fun actionDashboardFragmentToLoginFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_dashboardFragment_to_loginFragment)
  }
}
