package shaale.vikas.ui

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import shaale.vikas.R

public class SignupFragmentDirections private constructor() {
  public companion object {
    public fun actionSignupFragmentToDashboardFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_signupFragment_to_dashboardFragment)
  }
}
