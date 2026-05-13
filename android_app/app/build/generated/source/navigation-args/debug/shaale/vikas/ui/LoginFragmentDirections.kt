package shaale.vikas.ui

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import shaale.vikas.R

public class LoginFragmentDirections private constructor() {
  public companion object {
    public fun actionLoginFragmentToDashboardFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_loginFragment_to_dashboardFragment)

    public fun actionLoginFragmentToSignupFragment(): NavDirections =
        ActionOnlyNavDirections(R.id.action_loginFragment_to_signupFragment)
  }
}
